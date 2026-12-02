package com.example.firebase

import android.content.Context
import com.example.R
import com.example.data.BkKnowledge
import com.example.model.DestinyMatrixData
import com.example.model.HumanDesignData
import com.example.model.JournalEntry
import com.example.model.StudentProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException

class BkFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Guru BK harus masuk dengan Google sebelum mengakses Firestore.")
    }

    suspend fun ensureCounselorProfile(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        if (uid.isBlank()) {
            return Result.failure(IllegalStateException("UID akun Google tidak valid."))
        }
        val docRef = db.collection("users").document(uid)
        val path = docRef.path
        return try {
            val safeName = (user.displayName?.takeIf { it.isNotBlank() } ?: "Guru BK SD")
                .trim()
                .take(120)
            val safeEmail = (user.email?.takeIf { it.length >= 3 } ?: "guru@bkpintar.local")
                .trim()
                .take(254)
            val safePhoto = (user.photoUrl?.toString() ?: "").take(512)

            val existing = docRef.get().await()
            if (!existing.exists()) {
                val createPayload = mapOf(
                    "uid" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "photoURL" to safePhoto,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf(
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "photoURL" to safePhoto,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeStudents(uid: String): Flow<List<StudentProfile>> = flow {
        if (uid.isBlank() || auth.currentUser?.uid != uid) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/students"
        emitAll(
            db.collection("users")
                .document(uid)
                .collection("students")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudentProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending {
                        it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeJournals(uid: String, studentId: String): Flow<List<JournalEntry>> = flow {
        if (uid.isBlank() || studentId.isBlank() || auth.currentUser?.uid != uid) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/students/$studentId/journals"
        emitAll(
            db.collection("users")
                .document(uid)
                .collection("students")
                .document(studentId)
                .collection("journals")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        JournalEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<JournalEntry> { it.tanggal }
                            .thenByDescending { it.createdAt?.seconds ?: 0L }
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveStudent(student: StudentProfile, isEdit: Boolean): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/students"
        return try {
            val uid = requireUserId()
            val cleanName = student.nama.trim().take(120)
            require(cleanName.isNotEmpty()) { "Nama siswa wajib diisi." }
            require(student.kelas in BkKnowledge.KELAS_SD_OPTIONS) { "Kelas SD tidak valid." }
            require(student.gender in BkKnowledge.GENDER_OPTIONS) { "Jenis kelamin tidak valid." }
            require(student.tgl in 1..31 && student.bln in 1..12 && student.thn in 1990..2100) {
                "Tanggal lahir di luar rentang valid."
            }
            require(student.hd.pusatEnergi.size == 5) { "Data pusat energi tidak lengkap." }

            val collectionRef = db.collection("users").document(uid).collection("students")
            val docRef = if (isEdit && student.id.isNotBlank()) {
                collectionRef.document(student.id)
            } else {
                collectionRef.document()
            }
            docPath = docRef.path

            val hdMap = serializeHumanDesign(student.hd)
            val matrixMap = serializeMatrix(student.matrix)
            val cleanObservasi = student.observasiAwal.trim().take(1000)
            val cleanKode = student.kodeProfil.trim().ifBlank { "HD-SD" }.take(120)
            val safeUsia = student.usia.coerceIn(4, 20)
            val safeJam = student.jamLahir.take(5).ifBlank { "12:00" }

            if (isEdit && student.id.isNotBlank()) {
                val updatePayload = mapOf(
                    "nama" to cleanName,
                    "kelas" to student.kelas,
                    "gender" to student.gender,
                    "tgl" to student.tgl,
                    "bln" to student.bln,
                    "thn" to student.thn,
                    "usia" to safeUsia,
                    "jamLahir" to safeJam,
                    "jamDefault" to student.jamDefault,
                    "observasiAwal" to cleanObservasi,
                    "kodeProfil" to cleanKode,
                    "hd" to hdMap,
                    "matrix" to matrixMap,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            } else {
                val createPayload = mapOf(
                    "ownerId" to uid,
                    "nama" to cleanName,
                    "kelas" to student.kelas,
                    "gender" to student.gender,
                    "tgl" to student.tgl,
                    "bln" to student.bln,
                    "thn" to student.thn,
                    "usia" to safeUsia,
                    "jamLahir" to safeJam,
                    "jamDefault" to student.jamDefault,
                    "observasiAwal" to cleanObservasi,
                    "kodeProfil" to cleanKode,
                    "hd" to hdMap,
                    "matrix" to matrixMap,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            }

            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (isEdit) OperationType.UPDATE else OperationType.CREATE,
                docPath
            )
            Result.failure(e)
        }
    }

    suspend fun deleteStudent(studentId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/students/$studentId"
        return try {
            val uid = requireUserId()
            require(studentId.isNotBlank()) { "ID siswa kosong." }
            val studentRef = db.collection("users")
                .document(uid)
                .collection("students")
                .document(studentId)
            docPath = studentRef.path

            val journalsSnap = studentRef.collection("journals").get().await()
            val batch = db.batch()
            journalsSnap.documents.forEach { journalDoc ->
                batch.delete(journalDoc.reference)
            }
            batch.delete(studentRef)
            batch.commit().await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addJournalEntry(
        studentId: String,
        tanggal: String,
        topik: String,
        isi: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/students/$studentId/journals"
        return try {
            val uid = requireUserId()
            require(studentId.isNotBlank()) { "Pilih atau simpan profil siswa terlebih dahulu." }
            val cleanTanggal = tanggal.trim()
            val cleanTopik = topik.trim().take(160)
            val cleanIsi = isi.trim().take(2000)
            require(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$").matches(cleanTanggal)) {
                "Format tanggal jurnal harus YYYY-MM-DD."
            }
            require(cleanTopik.isNotEmpty() && cleanIsi.isNotEmpty()) {
                "Topik dan isi catatan jurnal wajib diisi."
            }

            val journalRef = db.collection("users")
                .document(uid)
                .collection("students")
                .document(studentId)
                .collection("journals")
                .document()
            docPath = journalRef.path

            val payload = mapOf(
                "ownerId" to uid,
                "studentId" to studentId,
                "tanggal" to cleanTanggal,
                "topik" to cleanTopik,
                "isi" to cleanIsi,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            journalRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteJournalEntry(studentId: String, journalId: String): Result<Unit> {
        var docPath =
            "users/${auth.currentUser?.uid ?: "unauthenticated"}/students/$studentId/journals/$journalId"
        return try {
            val uid = requireUserId()
            require(studentId.isNotBlank() && journalId.isNotBlank())
            val docRef = db.collection("users")
                .document(uid)
                .collection("students")
                .document(studentId)
                .collection("journals")
                .document(journalId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun serializeHumanDesign(hd: HumanDesignData): Map<String, Any> = mapOf(
        "tipeKey" to hd.tipeKey,
        "otoritas" to mapOf(
            "nama" to hd.otoritas.nama.take(120),
            "isi" to hd.otoritas.isi.take(500)
        ),
        "profilPeran" to mapOf(
            "kode" to hd.profilPeran.kode.take(10),
            "nama" to hd.profilPeran.nama.take(120),
            "isi" to hd.profilPeran.isi.take(500)
        ),
        "pusatEnergi" to hd.pusatEnergi.take(5).map { center ->
            mapOf(
                "nama" to center.nama.take(60),
                "status" to if (center.status == "Terdefinisi") "Terdefinisi" else "Terbuka",
                "ket" to center.ket.take(120)
            )
        }
    )

    private fun serializeMatrix(matrix: DestinyMatrixData): Map<String, Int> = mapOf(
        "titikA" to matrix.titikA.coerceIn(1, 22),
        "titikB" to matrix.titikB.coerceIn(1, 22),
        "titikC" to matrix.titikC.coerceIn(1, 22),
        "titikD" to matrix.titikD.coerceIn(1, 22),
        "titikTengah" to matrix.titikTengah.coerceIn(1, 22),
        "titikRelasi" to matrix.titikRelasi.coerceIn(1, 22),
        "sudutTL" to matrix.sudutTL.coerceIn(1, 22),
        "sudutTR" to matrix.sudutTR.coerceIn(1, 22),
        "sudutBR" to matrix.sudutBR.coerceIn(1, 22),
        "sudutBL" to matrix.sudutBL.coerceIn(1, 22),
        "dalamKiri" to matrix.dalamKiri.coerceIn(1, 22)
    )
}
