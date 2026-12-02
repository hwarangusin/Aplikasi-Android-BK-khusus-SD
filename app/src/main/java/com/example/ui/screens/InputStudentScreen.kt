package com.example.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BkKnowledge
import com.example.model.HdTypeKey
import com.example.model.StudentFormValues
import com.example.model.StudentProfile
import com.example.ui.theme.BkColors
import com.example.ui.theme.HudPanel
import com.example.ui.theme.HudSubPanel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun InputStudentScreen(
    formValues: StudentFormValues,
    formError: String?,
    isSaving: Boolean,
    autoLivePreview: Boolean,
    livePreviewStudent: StudentProfile?,
    onToggleAutoLivePreview: () -> Unit,
    onUpdateForm: ((StudentFormValues) -> StudentFormValues) -> Unit,
    onLoadSample: () -> Unit,
    onReset: () -> Unit,
    onSubmit: () -> Unit,
    onOpenDashboard: () -> Unit
) {
    val context = LocalContext.current
    var kelasExpanded by remember { mutableStateOf(false) }
    var bulanExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HudPanel {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (formValues.editId.isBlank()) "INPUT PROFIL SISWA SD" else "PERBARUI PROFIL SISWA",
                            style = MaterialTheme.typography.labelMedium,
                            color = BkColors.CyanAccent
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Data Kelahiran & Observasi Guru",
                            style = MaterialTheme.typography.titleLarge,
                            color = BkColors.TextPrimary
                        )
                    }
                    OutlinedButton(
                        onClick = onLoadSample,
                        border = BorderStroke(1.dp, BkColors.CyanAccent.copy(alpha = 0.5f)),
                        modifier = Modifier.testTag("load_sample_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = BkColors.CyanAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_load_sample), color = BkColors.CyanAccent)
                    }
                }

                Spacer(Modifier.height(14.dp))

                OutlinedTextField(
                    value = formValues.nama,
                    onValueChange = { v -> onUpdateForm { it.copy(nama = v) } },
                    label = { Text("Nama Lengkap Siswa *") },
                    placeholder = { Text("Misal: Aisyah Putri Maharani") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("student_name_input")
                )

                Spacer(Modifier.height(12.dp))

                ExposedDropdownMenuBox(
                    expanded = kelasExpanded,
                    onExpandedChange = { kelasExpanded = !kelasExpanded }
                ) {
                    OutlinedTextField(
                        value = formValues.kelas,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kelas SD *") },
                        placeholder = { Text("Pilih Kelas 1–6 SD") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = kelasExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("student_class_dropdown")
                    )
                    ExposedDropdownMenu(
                        expanded = kelasExpanded,
                        onDismissRequest = { kelasExpanded = false }
                    ) {
                        BkKnowledge.KELAS_SD_OPTIONS.forEach { opsi ->
                            DropdownMenuItem(
                                text = { Text(opsi) },
                                onClick = {
                                    onUpdateForm { it.copy(kelas = opsi) }
                                    kelasExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Jenis Kelamin",
                    style = MaterialTheme.typography.titleSmall,
                    color = BkColors.TextSecondary
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BkKnowledge.GENDER_OPTIONS.forEach { g ->
                        FilterChip(
                            selected = formValues.gender == g,
                            onClick = { onUpdateForm { it.copy(gender = g) } },
                            label = { Text(g) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BkColors.CyanAccent.copy(alpha = 0.22f),
                                selectedLabelColor = BkColors.TextPrimary
                            ),
                            modifier = Modifier.testTag("gender_chip_$g")
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Tanggal Lahir Siswa *",
                    style = MaterialTheme.typography.titleSmall,
                    color = BkColors.TextSecondary
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = formValues.tgl,
                        onValueChange = { v ->
                            val clean = v.filter { it.isDigit() }.take(2)
                            onUpdateForm { it.copy(tgl = clean) }
                        },
                        label = { Text("Tgl") },
                        placeholder = { Text("1–31") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(0.9f)
                            .testTag("birth_day_input")
                    )

                    val blnIndex = formValues.bln.toIntOrNull() ?: 0
                    val blnText = if (blnIndex in 1..12) BkKnowledge.NAMA_BULAN[blnIndex] else ""
                    ExposedDropdownMenuBox(
                        expanded = bulanExpanded,
                        onExpandedChange = { bulanExpanded = !bulanExpanded },
                        modifier = Modifier.weight(1.4f)
                    ) {
                        OutlinedTextField(
                            value = blnText,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Bulan") },
                            placeholder = { Text("Pilih") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = bulanExpanded) },
                            singleLine = true,
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                                .testTag("birth_month_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = bulanExpanded,
                            onDismissRequest = { bulanExpanded = false }
                        ) {
                            (1..12).forEach { m ->
                                DropdownMenuItem(
                                    text = { Text("$m · ${BkKnowledge.NAMA_BULAN[m]}") },
                                    onClick = {
                                        onUpdateForm { it.copy(bln = m.toString()) }
                                        bulanExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = formValues.thn,
                        onValueChange = { v ->
                            val clean = v.filter { it.isDigit() }.take(4)
                            onUpdateForm { it.copy(thn = clean) }
                        },
                        label = { Text("Tahun") },
                        placeholder = { Text("2017") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.05f)
                            .testTag("birth_year_input")
                    )
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = formValues.jamLahir,
                        onValueChange = { v ->
                            val clean = v.take(5)
                            onUpdateForm { it.copy(jamLahir = clean) }
                        },
                        label = { Text("Jam Lahir (Opsional)") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("birth_time_input")
                    )
                    OutlinedButton(
                        onClick = {
                            val parts = formValues.jamLahir.split(":")
                            val initH = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 12
                            val initM = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
                            TimePickerDialog(
                                context,
                                { _, h, m ->
                                    val formatted = "%02d:%02d".format(h, m)
                                    onUpdateForm { it.copy(jamLahir = formatted) }
                                },
                                initH,
                                initM,
                                true
                            ).show()
                        },
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        Icon(Icons.Filled.AccessTime, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Pilih Jam")
                    }
                }

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = formValues.observasiAwal,
                    onValueChange = { v -> onUpdateForm { it.copy(observasiAwal = v) } },
                    label = { Text("Observasi Awal Guru / Wali Kelas") },
                    placeholder = { Text("Catatan singkat perilaku, minat, atau dinamika di kelas...") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("initial_observation_input")
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pratinjau Telemetri Otomatis",
                            style = MaterialTheme.typography.titleSmall,
                            color = BkColors.TextPrimary
                        )
                        Text(
                            text = "Hitung Human Design & Destiny Matrix langsung saat mengetik.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BkColors.TextSecondary
                        )
                    }
                    Switch(
                        checked = autoLivePreview,
                        onCheckedChange = { onToggleAutoLivePreview() },
                        modifier = Modifier.testTag("live_preview_switch")
                    )
                }

                if (!formError.isNullOrBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        color = BkColors.RoseBg,
                        border = BorderStroke(1.dp, BkColors.RoseAccent.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = formError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onSubmit,
                        enabled = !isSaving,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("submit_student_button")
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = BkColors.DeepSpace
                            )
                        } else {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (formValues.editId.isBlank()) {
                                    stringResource(R.string.action_save_profile)
                                } else {
                                    stringResource(R.string.action_update_profile)
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onReset,
                        enabled = !isSaving,
                        modifier = Modifier.testTag("reset_form_button")
                    ) {
                        Icon(Icons.Filled.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_clear_form))
                    }
                }
            }

            if (livePreviewStudent != null) {
                val tipe = HdTypeKey.fromWire(livePreviewStudent.hd.tipeKey)
                val arketipe = BkKnowledge.PROFIL_ARKETIPE_SD.getValue(tipe)
                HudSubPanel(borderColor = BkColors.CyanAccent.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "PRATINJAU TELEMETRI LANGSUNG",
                                style = MaterialTheme.typography.labelMedium,
                                color = BkColors.CyanAccent
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = arketipe.judulTipe,
                                style = MaterialTheme.typography.titleMedium,
                                color = BkColors.TextPrimary
                            )
                            Text(
                                text = livePreviewStudent.kodeProfil,
                                style = MaterialTheme.typography.labelSmall,
                                color = BkColors.AmberAccent
                            )
                        }
                        Button(
                            onClick = onOpenDashboard,
                            modifier = Modifier.testTag("open_preview_dashboard_button")
                        ) {
                            Text("Buka Dasbor")
                        }
                    }
                }
            }
        }
    }
}
