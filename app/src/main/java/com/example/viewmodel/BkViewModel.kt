package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.BkAiRepository
import com.example.data.BkKnowledge
import com.example.domain.AnalysisEngine
import com.example.firebase.BkFirestoreRepository
import com.example.model.DashboardTab
import com.example.model.JournalEntry
import com.example.model.MatrixNodeKey
import com.example.model.StudentFormValues
import com.example.model.StudentProfile
import com.example.model.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

sealed interface AssistantUiState {
    data object Idle : AssistantUiState
    data object Loading : AssistantUiState
    data class Success(val reply: String) : AssistantUiState
    data class Error(val message: String) : AssistantUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class BkViewModel(
    private val repository: BkFirestoreRepository,
    private val aiRepository: BkAiRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _profileSyncError = MutableStateFlow<String?>(null)
    val profileSyncError: StateFlow<String?> = _profileSyncError.asStateFlow()

    val studentsState: StateFlow<UiState<List<StudentProfile>>> =
        repository.observeStudents(currentUserId)
            .map<List<StudentProfile>, UiState<List<StudentProfile>>> { list ->
                UiState.Success(list)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                emit(UiState.Error(rootError.localizedMessage ?: "Gagal memuat arsip siswa."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    private val _activeStudentId = MutableStateFlow<String?>(null)
    private val _userClearedSelection = MutableStateFlow(false)

    private val _formValues = MutableStateFlow(StudentFormValues())
    val formValues: StateFlow<StudentFormValues> = _formValues.asStateFlow()

    private val _formError = MutableStateFlow<String?>(null)
    val formError: StateFlow<String?> = _formError.asStateFlow()

    private val _isSavingStudent = MutableStateFlow(false)
    val isSavingStudent: StateFlow<Boolean> = _isSavingStudent.asStateFlow()

    private val _autoLivePreview = MutableStateFlow(true)
    val autoLivePreview: StateFlow<Boolean> = _autoLivePreview.asStateFlow()

    private val _activeTab = MutableStateFlow(DashboardTab.SEMUA)
    val activeTab: StateFlow<DashboardTab> = _activeTab.asStateFlow()

    private val _selectedMatrixNode = MutableStateFlow(MatrixNodeKey.INTI)
    val selectedMatrixNode: StateFlow<MatrixNodeKey> = _selectedMatrixNode.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filterClass = MutableStateFlow("ALL")
    val filterClass: StateFlow<String> = _filterClass.asStateFlow()

    private val _filterType = MutableStateFlow("ALL")
    val filterType: StateFlow<String> = _filterType.asStateFlow()

    private var sampleIndex = 0

    private val _assistantState = MutableStateFlow<AssistantUiState>(AssistantUiState.Idle)
    val assistantState: StateFlow<AssistantUiState> = _assistantState.asStateFlow()

    private val _assistantSpeechEvent = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val assistantSpeechEvent: SharedFlow<String> = _assistantSpeechEvent.asSharedFlow()

    private val _snackbarEvent = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvent: SharedFlow<String> = _snackbarEvent.asSharedFlow()

    val savedStudents: StateFlow<List<StudentProfile>> = studentsState
        .map { state -> (state as? UiState.Success)?.data ?: emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeSavedStudent: StateFlow<StudentProfile?> = combine(
        savedStudents,
        _activeStudentId,
        _userClearedSelection
    ) { list, explicitId, cleared ->
        when {
            explicitId != null -> list.firstOrNull { it.id == explicitId }
            cleared -> null
            else -> list.firstOrNull()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val livePreviewStudent: StateFlow<StudentProfile?> = combine(
        _autoLivePreview,
        _formValues
    ) { enabled, form ->
        if (!enabled) return@combine null
        val tgl = form.tgl.toIntOrNull() ?: return@combine null
        val bln = form.bln.toIntOrNull() ?: return@combine null
        val thn = form.thn.toIntOrNull() ?: return@combine null
        if (!AnalysisEngine.isTanggalValid(tgl, bln, thn)) return@combine null

        val analysis = AnalysisEngine.hitungAnalisisLengkapSD(
            tgl = tgl,
            bln = bln,
            thn = thn,
            jamLahirStr = form.jamLahir.ifBlank { "12:00" }
        )
        val usia = AnalysisEngine.hitungUsiaTahun(tgl, bln, thn)
        StudentProfile(
            id = "",
            ownerId = currentUserId,
            nama = form.nama.trim().ifBlank { "Pratinjau Siswa" },
            kelas = form.kelas.ifBlank { "Kelas 1 SD" },
            gender = form.gender.ifBlank { "Perempuan" },
            tgl = tgl,
            bln = bln,
            thn = thn,
            usia = usia,
            jamLahir = analysis.jamDigunakan,
            jamDefault = analysis.jamDefault,
            observasiAwal = form.observasiAwal.trim(),
            kodeProfil = analysis.kodeProfil,
            hd = analysis.hd,
            matrix = analysis.matrix
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val isShowingLivePreview: StateFlow<Boolean> = combine(
        activeSavedStudent,
        livePreviewStudent
    ) { saved, preview ->
        saved == null && preview != null
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    val activeStudent: StateFlow<StudentProfile?> = combine(
        activeSavedStudent,
        livePreviewStudent
    ) { saved, preview ->
        saved ?: preview
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val journalsState: StateFlow<UiState<List<JournalEntry>>> =
        activeSavedStudent
            .flatMapLatest { student ->
                val studentId = student?.id
                if (studentId.isNullOrBlank()) {
                    flowOf(UiState.Success(emptyList()))
                } else {
                    repository.observeJournals(currentUserId, studentId)
                        .map<List<JournalEntry>, UiState<List<JournalEntry>>> { UiState.Success(it) }
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            val rootError = firestoreError ?: error
                            emit(
                                UiState.Error(
                                    rootError.localizedMessage ?: "Gagal memuat jurnal konseling."
                                )
                            )
                        }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Success(emptyList())
            )

    init {
        viewModelScope.launch {
            val user = Firebase.auth.currentUser
            if (user != null && user.uid == currentUserId) {
                repository.ensureCounselorProfile(user)
                    .onFailure { err ->
                        _profileSyncError.value = err.localizedMessage
                            ?: "Gagal menyinkronkan profil Guru BK."
                    }
            }
        }
    }

    fun retryProfileSync() {
        viewModelScope.launch {
            _profileSyncError.value = null
            val user = Firebase.auth.currentUser
            if (user != null && user.uid == currentUserId) {
                repository.ensureCounselorProfile(user)
                    .onFailure { err ->
                        _profileSyncError.value = err.localizedMessage
                            ?: "Gagal menyinkronkan profil Guru BK."
                    }
            }
        }
    }

    fun updateFormField(transform: (StudentFormValues) -> StudentFormValues) {
        _formError.value = null
        val updated = transform(_formValues.value)
        _formValues.value = updated
        if (_autoLivePreview.value && updated.editId.isBlank()) {
            _activeStudentId.value = null
            _userClearedSelection.value = true
        }
    }

    fun toggleAutoLivePreview() {
        _autoLivePreview.value = !_autoLivePreview.value
    }

    fun resetFormForNewStudent() {
        _formError.value = null
        _formValues.value = StudentFormValues()
        _activeStudentId.value = null
        _userClearedSelection.value = true
        _selectedMatrixNode.value = MatrixNodeKey.INTI
    }

    fun loadSampleStudent() {
        val currentCount = savedStudents.value.size
        val seed = BkKnowledge.CONTOH_SISWA_LIST[
            (currentCount + sampleIndex) % BkKnowledge.CONTOH_SISWA_LIST.size
        ]
        sampleIndex += 1
        _formError.value = null
        _autoLivePreview.value = true
        _activeStudentId.value = null
        _userClearedSelection.value = true
        _selectedMatrixNode.value = MatrixNodeKey.INTI
        _formValues.value = StudentFormValues(
            editId = "",
            nama = seed.nama,
            kelas = seed.kelas,
            gender = seed.gender,
            tgl = seed.tgl,
            bln = seed.bln,
            thn = seed.thn,
            jamLahir = seed.jamLahir,
            observasiAwal = seed.observasiAwal
        )
    }

    fun submitStudentForm(onSuccessNavigateDashboard: () -> Unit) {
        val form = _formValues.value
        val nama = form.nama.trim()
        val kelas = form.kelas.trim()
        val gender = form.gender.ifBlank { "Perempuan" }
        val tgl = form.tgl.toIntOrNull()
        val bln = form.bln.toIntOrNull()
        val thn = form.thn.toIntOrNull()
        val jamLahir = form.jamLahir.ifBlank { "12:00" }
        val observasiAwal = form.observasiAwal.trim()

        if (nama.isEmpty()) {
            _formError.value = "Mohon isi nama lengkap siswa terlebih dahulu."
            return
        }
        if (kelas !in BkKnowledge.KELAS_SD_OPTIONS) {
            _formError.value = "Mohon pilih kelas SD siswa (Kelas 1–6 SD)."
            return
        }
        if (tgl == null || bln == null || thn == null || !AnalysisEngine.isTanggalValid(tgl, bln, thn)) {
            _formError.value = "Kombinasi tanggal, bulan, dan tahun lahir tidak valid."
            return
        }

        val analysis = AnalysisEngine.hitungAnalisisLengkapSD(tgl, bln, thn, jamLahir)
        val usia = AnalysisEngine.hitungUsiaTahun(tgl, bln, thn)
        val isEdit = form.editId.isNotBlank()

        val student = StudentProfile(
            id = form.editId,
            ownerId = currentUserId,
            nama = nama,
            kelas = kelas,
            gender = gender,
            tgl = tgl,
            bln = bln,
            thn = thn,
            usia = usia,
            jamLahir = analysis.jamDigunakan,
            jamDefault = analysis.jamDefault,
            observasiAwal = observasiAwal,
            kodeProfil = analysis.kodeProfil,
            hd = analysis.hd,
            matrix = analysis.matrix
        )

        viewModelScope.launch {
            _isSavingStudent.value = true
            _formError.value = null
            repository.saveStudent(student, isEdit = isEdit)
                .onSuccess { savedId ->
                    _activeStudentId.value = savedId
                    _userClearedSelection.value = false
                    _selectedMatrixNode.value = MatrixNodeKey.INTI
                    _formValues.value = StudentFormValues()
                    _snackbarEvent.tryEmit(
                        if (isEdit) "Profil $nama berhasil diperbarui."
                        else "Profil $nama berhasil disimpan ke Cloud."
                    )
                    onSuccessNavigateDashboard()
                }
                .onFailure { err ->
                    _formError.value = err.localizedMessage
                        ?: "Gagal menyimpan profil siswa ke Cloud Firestore."
                }
            _isSavingStudent.value = false
        }
    }

    fun selectStudent(studentId: String) {
        _activeStudentId.value = studentId
        _userClearedSelection.value = false
        _selectedMatrixNode.value = MatrixNodeKey.INTI
    }

    fun editStudent(student: StudentProfile) {
        _formError.value = null
        _formValues.value = StudentFormValues(
            editId = student.id,
            nama = student.nama,
            kelas = student.kelas,
            gender = student.gender,
            tgl = student.tgl.toString(),
            bln = student.bln.toString(),
            thn = student.thn.toString(),
            jamLahir = student.jamLahir,
            observasiAwal = student.observasiAwal
        )
        _activeStudentId.value = student.id
        _userClearedSelection.value = false
    }

    fun deleteStudent(student: StudentProfile) {
        viewModelScope.launch {
            repository.deleteStudent(student.id)
                .onSuccess {
                    if (_activeStudentId.value == student.id) {
                        _activeStudentId.value = null
                        _userClearedSelection.value = false
                    }
                    _snackbarEvent.tryEmit("Profil ${student.nama} dihapus dari arsip.")
                }
                .onFailure { err ->
                    _snackbarEvent.tryEmit(
                        err.localizedMessage ?: "Gagal menghapus profil siswa."
                    )
                }
        }
    }

    fun setActiveTab(tab: DashboardTab) {
        _activeTab.value = tab
    }

    fun selectMatrixNode(node: MatrixNodeKey) {
        _selectedMatrixNode.value = node
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateFilterClass(value: String) {
        _filterClass.value = value
    }

    fun updateFilterType(value: String) {
        _filterType.value = value
    }

    fun addJournalEntry(tanggal: String, topik: String, isi: String, onSuccess: () -> Unit) {
        val student = activeSavedStudent.value
        if (student == null || student.id.isBlank()) {
            _snackbarEvent.tryEmit("Simpan profil siswa terlebih dahulu sebelum menambah jurnal.")
            return
        }
        viewModelScope.launch {
            repository.addJournalEntry(student.id, tanggal, topik, isi)
                .onSuccess {
                    _snackbarEvent.tryEmit("Catatan jurnal konseling berhasil disimpan.")
                    onSuccess()
                }
                .onFailure { err ->
                    _snackbarEvent.tryEmit(
                        err.localizedMessage ?: "Gagal menyimpan catatan jurnal."
                    )
                }
        }
    }

    fun deleteJournalEntry(journalId: String) {
        val student = activeSavedStudent.value ?: return
        if (student.id.isBlank()) return
        viewModelScope.launch {
            repository.deleteJournalEntry(student.id, journalId)
                .onSuccess {
                    _snackbarEvent.tryEmit("Catatan jurnal dihapus.")
                }
                .onFailure { err ->
                    _snackbarEvent.tryEmit(
                        err.localizedMessage ?: "Gagal menghapus catatan jurnal."
                    )
                }
        }
    }

    fun notifyMessage(message: String) {
        _snackbarEvent.tryEmit(message)
    }

    fun askAssistantQuestion(question: String) {
        val clean = question.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            _assistantState.value = AssistantUiState.Loading
            aiRepository.askCounselorQuestion(
                question = clean,
                activeStudent = activeStudent.value,
                selectedMatrixNode = _selectedMatrixNode.value
            ).onSuccess { reply ->
                _assistantState.value = AssistantUiState.Success(reply)
                _assistantSpeechEvent.tryEmit(reply)
            }.onFailure { err ->
                _assistantState.value = AssistantUiState.Error(
                    err.localizedMessage ?: "Gagal menghubungi Asisten AI Gemini."
                )
            }
        }
    }

    fun clearAssistantError() {
        if (_assistantState.value is AssistantUiState.Error) {
            _assistantState.value = AssistantUiState.Idle
        }
    }
}
