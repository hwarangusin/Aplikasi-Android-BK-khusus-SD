package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BkKnowledge
import com.example.model.StudentProfile
import com.example.model.UiState
import com.example.ui.theme.BkColors
import com.example.ui.theme.HudPanel
import com.example.ui.theme.HudSubPanel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StudentArchiveScreen(
    studentsState: UiState<List<StudentProfile>>,
    activeStudentId: String?,
    searchQuery: String,
    filterClass: String,
    filterType: String,
    onSearchChange: (String) -> Unit,
    onFilterClassChange: (String) -> Unit,
    onFilterTypeChange: (String) -> Unit,
    onSelectStudent: (StudentProfile) -> Unit,
    onEditStudent: (StudentProfile) -> Unit,
    onDeleteStudent: (StudentProfile) -> Unit,
    onAddNewStudent: () -> Unit
) {
    var classDropdownOpen by remember { mutableStateOf(false) }
    var typeDropdownOpen by remember { mutableStateOf(false) }
    var pendingDeleteStudent by remember { mutableStateOf<StudentProfile?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HudPanel {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ARSIP PROFIL SISWA CLOUD",
                            style = MaterialTheme.typography.labelMedium,
                            color = BkColors.CyanAccent
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Daftar & Filter Karakter Siswa SD",
                            style = MaterialTheme.typography.titleLarge,
                            color = BkColors.TextPrimary
                        )
                    }
                    Surface(
                        color = BkColors.EmeraldAccent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, BkColors.EmeraldAccent.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudDone,
                                contentDescription = null,
                                tint = BkColors.EmeraldLight,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text("Firestore", style = MaterialTheme.typography.labelSmall, color = BkColors.EmeraldLight)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    label = { Text("Cari Nama Siswa") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("archive_search_input")
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExposedDropdownMenuBox(
                        expanded = classDropdownOpen,
                        onExpandedChange = { classDropdownOpen = !classDropdownOpen },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = if (filterClass == "ALL") "Semua Kelas" else filterClass,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Filter Kelas") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = classDropdownOpen) },
                            singleLine = true,
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                                .testTag("archive_class_filter")
                        )
                        ExposedDropdownMenu(
                            expanded = classDropdownOpen,
                            onDismissRequest = { classDropdownOpen = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Semua Kelas") },
                                onClick = {
                                    onFilterClassChange("ALL")
                                    classDropdownOpen = false
                                }
                            )
                            BkKnowledge.KELAS_SD_OPTIONS.forEach { kelas ->
                                DropdownMenuItem(
                                    text = { Text(kelas) },
                                    onClick = {
                                        onFilterClassChange(kelas)
                                        classDropdownOpen = false
                                    }
                                )
                            }
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = typeDropdownOpen,
                        onExpandedChange = { typeDropdownOpen = !typeDropdownOpen },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = if (filterType == "ALL") "Semua Tipe HD" else filterType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tipe Energi") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeDropdownOpen) },
                            singleLine = true,
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                                .testTag("archive_type_filter")
                        )
                        ExposedDropdownMenu(
                            expanded = typeDropdownOpen,
                            onDismissRequest = { typeDropdownOpen = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Semua Tipe HD") },
                                onClick = {
                                    onFilterTypeChange("ALL")
                                    typeDropdownOpen = false
                                }
                            )
                            BkKnowledge.HD_TYPE_OPTIONS.forEach { t ->
                                DropdownMenuItem(
                                    text = { Text(t.wireValue) },
                                    onClick = {
                                        onFilterTypeChange(t.wireValue)
                                        typeDropdownOpen = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            when (studentsState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = BkColors.CyanAccent)
                    }
                }
                is UiState.Error -> {
                    HudSubPanel(borderColor = BkColors.RoseAccent.copy(alpha = 0.5f)) {
                        Text(
                            text = studentsState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = BkColors.RoseAccent
                        )
                    }
                }
                is UiState.Success -> {
                    val filtered = remember(studentsState.data, searchQuery, filterClass, filterType) {
                        val q = searchQuery.trim().lowercase()
                        studentsState.data.filter { s ->
                            (q.isEmpty() || s.nama.lowercase().contains(q)) &&
                                (filterClass == "ALL" || s.kelas == filterClass) &&
                                (filterType == "ALL" || s.hd.tipeKey == filterType)
                        }
                    }

                    if (filtered.isEmpty()) {
                        HudSubPanel(borderColor = BkColors.BorderCyan) {
                            Text(
                                text = if (studentsState.data.isEmpty()) {
                                    "Belum ada profil siswa yang tersimpan di Cloud."
                                } else {
                                    "Tidak ada siswa yang cocok dengan pencarian atau filter saat ini."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = BkColors.TextSecondary
                            )
                            if (studentsState.data.isEmpty()) {
                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = onAddNewStudent,
                                    modifier = Modifier.testTag("archive_empty_add_button")
                                ) {
                                    Text("+ Tambah Siswa Baru")
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            items(filtered, key = { it.id }) { student ->
                                val isActive = student.id == activeStudentId
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = BkColors.PanelBg,
                                    border = BorderStroke(
                                        width = if (isActive) 1.5.dp else 1.dp,
                                        color = if (isActive) BkColors.AmberAccent else BkColors.BorderSubtle
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("archive_student_card_${student.id}")
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = student.nama,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = BkColors.TextPrimary
                                                )
                                                Spacer(Modifier.height(2.dp))
                                                Text(
                                                    text = "${student.kelas} · ${student.gender} · ~${student.usia} Thn",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = BkColors.TextSecondary
                                                )
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    text = student.kodeProfil,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = BkColors.AmberAccent
                                                )
                                            }
                                            Surface(
                                                color = BkColors.CyanAccent.copy(alpha = 0.14f),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = student.hd.tipeKey,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = BkColors.CyanAccent,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }

                                        Spacer(Modifier.height(10.dp))
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Button(
                                                onClick = { onSelectStudent(student) },
                                                modifier = Modifier.testTag("open_student_${student.id}")
                                            ) {
                                                Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Buka Dasbor", fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = { onEditStudent(student) },
                                                modifier = Modifier.testTag("edit_student_${student.id}")
                                            ) {
                                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Edit")
                                            }
                                            IconButton(
                                                onClick = { pendingDeleteStudent = student },
                                                modifier = Modifier.testTag("delete_student_${student.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.DeleteOutline,
                                                    contentDescription = "Hapus ${student.nama}",
                                                    tint = BkColors.RoseAccent
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            item { Spacer(Modifier.height(72.dp)) }
                        }
                    }
                }
            }
        }
    }

    pendingDeleteStudent?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteStudent = null },
            title = { Text("Hapus Profil Siswa?") },
            text = {
                Text("Profil ${target.nama} beserta seluruh catatan jurnal konselingnya akan dihapus permanen dari Cloud Firestore.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteStudent(target)
                        pendingDeleteStudent = null
                    }
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteStudent = null }) {
                    Text("Batal")
                }
            }
        )
    }
}
