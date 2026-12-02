package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BkKnowledge
import com.example.domain.AnalysisEngine
import com.example.model.DashboardTab
import com.example.model.JournalEntry
import com.example.model.MatrixNodeKey
import com.example.model.StudentProfile
import com.example.model.UiState
import com.example.ui.components.CounselingJournalSection
import com.example.ui.components.DestinyMatrixSection
import com.example.ui.components.HumanDesignSection
import com.example.ui.components.PedagogySection
import com.example.ui.theme.BkColors
import com.example.ui.theme.HudPanel
import com.example.ui.theme.HudSubPanel
import com.example.ui.util.ReportShareHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    activeStudent: StudentProfile?,
    isShowingLivePreview: Boolean,
    activeTab: DashboardTab,
    selectedMatrixNode: MatrixNodeKey,
    journalsState: UiState<List<JournalEntry>>,
    onSelectTab: (DashboardTab) -> Unit,
    onSelectMatrixNode: (MatrixNodeKey) -> Unit,
    onLoadSample: () -> Unit,
    onNavigateToInput: () -> Unit,
    onAddJournalEntry: (tanggal: String, topik: String, isi: String, onSuccess: () -> Unit) -> Unit,
    onDeleteJournalEntry: (String) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current

    if (activeStudent == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            HudPanel(
                modifier = Modifier.widthIn(max = 520.dp),
                borderColor = BkColors.BorderCyan
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BkColors.CyanAccent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, BkColors.CyanAccent.copy(alpha = 0.4f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Explore,
                            contentDescription = null,
                            tint = BkColors.CyanAccent,
                            modifier = Modifier
                                .padding(14.dp)
                                .size(32.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.empty_dashboard_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = BkColors.TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.empty_dashboard_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = BkColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onLoadSample,
                            modifier = Modifier.testTag("empty_load_sample_button")
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.action_load_sample), fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onNavigateToInput,
                            modifier = Modifier.testTag("empty_go_input_button")
                        ) {
                            Text("Buka Formulir Input")
                        }
                    }
                }
            }
        }
        return
    }

    val namaBulan = BkKnowledge.NAMA_BULAN.getOrElse(activeStudent.bln) { "" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HudPanel {
                if (isShowingLivePreview) {
                    Surface(
                        color = BkColors.CyanAccent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, BkColors.CyanAccent.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Text(
                            text = "Mode Pratinjau Otomatis: Profil dihitung langsung dari formulir Input (belum tersimpan di arsip).",
                            style = MaterialTheme.typography.bodySmall,
                            color = BkColors.CyanAccent,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = activeStudent.kelas,
                        style = MaterialTheme.typography.labelLarge,
                        color = BkColors.TextPrimary
                    )
                    Text("·", color = BkColors.TextMuted)
                    Text(
                        text = activeStudent.gender,
                        style = MaterialTheme.typography.bodySmall,
                        color = BkColors.TextSecondary
                    )
                    Text("·", color = BkColors.TextMuted)
                    Text(
                        text = "Usia ~${activeStudent.usia} Thn",
                        style = MaterialTheme.typography.labelMedium,
                        color = BkColors.CyanAccent
                    )
                }

                Spacer(Modifier.height(4.dp))
                Text(
                    text = activeStudent.nama,
                    style = MaterialTheme.typography.headlineMedium,
                    color = BkColors.TextPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Lahir: ${activeStudent.tgl} $namaBulan ${activeStudent.thn} · " +
                        if (activeStudent.jamDefault) "Jam ${activeStudent.jamLahir} (bawaan)"
                        else "Jam ${activeStudent.jamLahir}",
                    style = MaterialTheme.typography.labelMedium,
                    color = BkColors.TextSecondary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = activeStudent.kodeProfil,
                    style = MaterialTheme.typography.labelMedium,
                    color = BkColors.AmberAccent
                )

                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val text = AnalysisEngine.buildLaporanLengkapText(activeStudent)
                            ReportShareHelper.copyToClipboard(context, "Laporan BK", text)
                            onNotify("Ringkasan profil Human Design & Destiny Matrix disalin!")
                        },
                        modifier = Modifier.testTag("copy_full_report_button")
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_copy_report))
                    }
                    Button(
                        onClick = { ReportShareHelper.printStudentReport(context, activeStudent) },
                        modifier = Modifier.testTag("print_report_button")
                    ) {
                        Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Cetak Laporan BK", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(14.dp))
                HudSubPanel(borderColor = BkColors.BorderSubtle) {
                    Text(
                        text = "Ringkasan Eksekutif Watak Siswa",
                        style = MaterialTheme.typography.titleSmall,
                        color = BkColors.CyanAccent
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = AnalysisEngine.buildRingkasanEksekutif(activeStudent),
                        style = MaterialTheme.typography.bodyMedium,
                        color = BkColors.TextPrimary
                    )
                    if (activeStudent.observasiAwal.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = BkColors.BorderSubtle)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Catatan Observasi Awal Guru: ${activeStudent.observasiAwal}",
                            style = MaterialTheme.typography.bodySmall,
                            color = BkColors.TextSecondary
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DashboardTab.entries.forEach { tab ->
                        FilterChip(
                            selected = activeTab == tab,
                            onClick = { onSelectTab(tab) },
                            label = { Text(tab.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BkColors.CyanAccent.copy(alpha = 0.22f),
                                selectedLabelColor = BkColors.TextPrimary
                            ),
                            modifier = Modifier.testTag("dashboard_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }

            if (activeTab == DashboardTab.SEMUA || activeTab == DashboardTab.HD) {
                HumanDesignSection(hd = activeStudent.hd)
            }
            if (activeTab == DashboardTab.SEMUA || activeTab == DashboardTab.MATRIX) {
                DestinyMatrixSection(
                    matrix = activeStudent.matrix,
                    selectedNode = selectedMatrixNode,
                    onSelectNode = onSelectMatrixNode
                )
            }
            if (activeTab == DashboardTab.SEMUA || activeTab == DashboardTab.PEDAGOGI) {
                PedagogySection(
                    siswa = activeStudent,
                    onCopyParentWa = {
                        val wa = AnalysisEngine.buildPesanOrangTuaWA(activeStudent)
                        ReportShareHelper.copyToClipboard(context, "Pesan Ortu WA", wa)
                        onNotify("Pesan pola asuh untuk Orang Tua disalin!")
                    },
                    onShareParentWa = {
                        val wa = AnalysisEngine.buildPesanOrangTuaWA(activeStudent)
                        ReportShareHelper.shareText(
                            context,
                            "Profil Gaya Belajar ${activeStudent.nama}",
                            wa
                        )
                    }
                )
            }
            if (activeTab == DashboardTab.SEMUA || activeTab == DashboardTab.JURNAL) {
                CounselingJournalSection(
                    studentName = activeStudent.nama,
                    isLivePreview = isShowingLivePreview,
                    journalsState = journalsState,
                    onAddEntry = onAddJournalEntry,
                    onDeleteEntry = onDeleteJournalEntry
                )
            }

            Spacer(Modifier.height(72.dp))
        }
    }
}
