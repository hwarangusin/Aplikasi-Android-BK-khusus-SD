package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BkKnowledge
import com.example.domain.AnalysisEngine
import com.example.model.HdTypeKey
import com.example.model.HumanDesignData
import com.example.model.DestinyMatrixData
import com.example.model.JournalEntry
import com.example.model.MatrixNodeKey
import com.example.model.StudentProfile
import com.example.model.UiState
import com.example.ui.theme.BkColors
import com.example.ui.theme.HudPanel
import com.example.ui.theme.HudSubPanel
import java.time.LocalDate

@Composable
fun HumanDesignSection(hd: HumanDesignData) {
    val tipeKey = HdTypeKey.fromWire(hd.tipeKey)
    val arketipe = BkKnowledge.PROFIL_ARKETIPE_SD.getValue(tipeKey)

    HudPanel {
        Text(
            text = "PILAR 1 · HUMAN DESIGN ANAK SD",
            style = MaterialTheme.typography.labelMedium,
            color = BkColors.CyanAccent
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = arketipe.judulTipe,
            style = MaterialTheme.typography.titleLarge,
            color = BkColors.TextPrimary
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = arketipe.deskripsiTipe,
            style = MaterialTheme.typography.bodyMedium,
            color = BkColors.TextSecondary
        )
        Spacer(Modifier.height(14.dp))

        HudSubPanel(borderColor = BkColors.TealAccent.copy(alpha = 0.35f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Bolt, contentDescription = null, tint = BkColors.TealLight, modifier = Modifier.size(16.dp))
                Text(
                    text = "Strategi Interaksi: ${arketipe.strategiJudul}",
                    style = MaterialTheme.typography.titleSmall,
                    color = BkColors.TealLight
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = arketipe.strategiIsi,
                style = MaterialTheme.typography.bodySmall,
                color = BkColors.TextPrimary
            )
        }

        Spacer(Modifier.height(10.dp))

        HudSubPanel(borderColor = BkColors.SkyAccent.copy(alpha = 0.35f)) {
            Text(
                text = "Otoritas Batin: ${hd.otoritas.nama}",
                style = MaterialTheme.typography.titleSmall,
                color = BkColors.SkyLight
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = hd.otoritas.isi,
                style = MaterialTheme.typography.bodySmall,
                color = BkColors.TextSecondary
            )
        }

        Spacer(Modifier.height(10.dp))

        HudSubPanel(borderColor = BkColors.IndigoAccent.copy(alpha = 0.35f)) {
            Text(
                text = "Profil Peran Sosial: ${hd.profilPeran.nama}",
                style = MaterialTheme.typography.titleSmall,
                color = BkColors.IndigoLight
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = hd.profilPeran.isi,
                style = MaterialTheme.typography.bodySmall,
                color = BkColors.TextSecondary
            )
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = "5 PUSAT ENERGI UTAMA",
            style = MaterialTheme.typography.labelMedium,
            color = BkColors.TextSecondary
        )
        Spacer(Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            hd.pusatEnergi.forEach { center ->
                val isDefined = center.status == "Terdefinisi"
                val accent = if (isDefined) BkColors.AmberAccent else BkColors.CyanAccent
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BkColors.SubPanelBg,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = center.nama,
                                style = MaterialTheme.typography.titleSmall,
                                color = BkColors.TextPrimary
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = center.ket,
                                style = MaterialTheme.typography.bodySmall,
                                color = BkColors.TextSecondary
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Surface(
                            color = accent.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = center.status,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class MatrixSpotlightInfo(
    val label: String,
    val accent: Color,
    val angka: Int,
    val peran: String
)

private data class MatrixCardDef(
    val key: MatrixNodeKey,
    val label: String,
    val angka: Int,
    val accent: Color
)

@Composable
fun DestinyMatrixSection(
    matrix: DestinyMatrixData,
    selectedNode: MatrixNodeKey,
    onSelectNode: (MatrixNodeKey) -> Unit
) {
    var viewMode3D by remember { mutableStateOf(true) }

    val spotlight = when (selectedNode) {
        MatrixNodeKey.KEPRIBADIAN -> MatrixSpotlightInfo(
            "Titik A (Kiri) · Kepribadian Utama",
            BkColors.TealLight,
            matrix.titikA,
            "Menggambarkan watak dasar dan cara anak mengekspresikan dirinya sehari-hari di kelas."
        )
        MatrixNodeKey.BAKAT -> MatrixSpotlightInfo(
            "Titik B (Atas) · Bakat & Kecerdasan Alami",
            BkColors.SkyLight,
            matrix.titikB,
            "Menunjukkan gaya belajar alami, kreativitas, dan talenta bawaan anak sejak lahir."
        )
        MatrixNodeKey.TUJUAN -> MatrixSpotlightInfo(
            "Titik C (Kanan) · Tujuan & Tugas Belajar",
            BkColors.IndigoLight,
            matrix.titikC,
            "Menunjukkan keterampilan karakter dan misi sosial yang sedang dilatih anak selama masa SD."
        )
        MatrixNodeKey.INTI -> MatrixSpotlightInfo(
            "Titik Tengah · Zona Nyaman & Inti Hati",
            BkColors.AmberAccent,
            matrix.titikTengah,
            "Menunjukkan kondisi emosional yang membuat anak merasa aman, diterima, dan percaya diri."
        )
        MatrixNodeKey.RELASI -> MatrixSpotlightInfo(
            "Garis Relasi · Harmoni Sosial & Pertemanan",
            BkColors.EmeraldLight,
            matrix.titikRelasi,
            "Menggambarkan cara anak bergaul dengan teman sebaya serta menyikapi perbedaan di kelas."
        )
    }

    val energiAktif = AnalysisEngine.energyFor(spotlight.angka)

    val cards = listOf(
        MatrixCardDef(MatrixNodeKey.KEPRIBADIAN, "1. Kepribadian Utama (Titik A)", matrix.titikA, BkColors.TealLight),
        MatrixCardDef(MatrixNodeKey.BAKAT, "2. Bakat & Kecerdasan Alami (Titik B)", matrix.titikB, BkColors.SkyLight),
        MatrixCardDef(MatrixNodeKey.TUJUAN, "3. Tujuan & Tugas Belajar (Titik C)", matrix.titikC, BkColors.IndigoLight),
        MatrixCardDef(MatrixNodeKey.INTI, "4. Zona Nyaman & Inti Hati (Center)", matrix.titikTengah, BkColors.AmberAccent),
        MatrixCardDef(MatrixNodeKey.RELASI, "5. Harmoni Sosial & Pertemanan", matrix.titikRelasi, BkColors.EmeraldLight)
    )

    HudPanel {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "PILAR 2 · PETA POTENSI 22 ENERGI UTAMA",
                    style = MaterialTheme.typography.labelMedium,
                    color = BkColors.CyanAccent
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Destiny Matrix Holografis",
                    style = MaterialTheme.typography.titleLarge,
                    color = BkColors.TextPrimary
                )
            }
            Surface(
                onClick = { viewMode3D = !viewMode3D },
                shape = RoundedCornerShape(10.dp),
                color = BkColors.SubPanelBg,
                border = BorderStroke(1.dp, BkColors.BorderCyan),
                modifier = Modifier.testTag("toggle_matrix_view_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (viewMode3D) Icons.Filled.GridView else Icons.Filled.ViewInAr,
                        contentDescription = null,
                        tint = BkColors.CyanAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (viewMode3D) "Diagram 2D" else "Hologram 3D",
                        style = MaterialTheme.typography.labelSmall,
                        color = BkColors.TextPrimary
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        if (viewMode3D) {
            Matrix3DCanvas(
                matrix = matrix,
                selectedNode = selectedNode,
                onSelectNode = onSelectNode,
                onSwitchTo2D = { viewMode3D = false }
            )
        } else {
            HudSubPanel(borderColor = BkColors.BorderCyan) {
                Matrix2DOctagram(
                    matrix = matrix,
                    selectedNode = selectedNode,
                    onSelectNode = onSelectNode
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Spotlight Panel
        HudSubPanel(borderColor = spotlight.accent.copy(alpha = 0.45f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = spotlight.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = spotlight.accent,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Energi #${spotlight.angka}",
                    style = MaterialTheme.typography.titleMedium,
                    color = BkColors.AmberAccent
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = energiAktif.nama,
                style = MaterialTheme.typography.titleMedium,
                color = BkColors.TextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = spotlight.peran,
                style = MaterialTheme.typography.bodySmall,
                color = BkColors.TextSecondary
            )
            Spacer(Modifier.height(10.dp))

            Surface(
                color = BkColors.EmeraldAccent.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, BkColors.EmeraldAccent.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "Potensi Positif (Cahaya)",
                        style = MaterialTheme.typography.labelLarge,
                        color = BkColors.EmeraldLight
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = energiAktif.cahaya,
                        style = MaterialTheme.typography.bodySmall,
                        color = BkColors.TextPrimary
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Surface(
                color = BkColors.RoseAccent.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, BkColors.RoseAccent.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "Area Bimbingan (Bayangan)",
                        style = MaterialTheme.typography.labelLarge,
                        color = BkColors.RoseAccent
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = energiAktif.bayangan,
                        style = MaterialTheme.typography.bodySmall,
                        color = BkColors.TextPrimary
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            cards.forEach { card ->
                val energi = AnalysisEngine.energyFor(card.angka)
                val isSelected = selectedNode == card.key
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BkColors.SubPanelBg,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) BkColors.AmberAccent else card.accent.copy(alpha = 0.28f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectNode(card.key) }
                        .testTag("matrix_card_${card.key.name.lowercase()}")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = card.label,
                                style = MaterialTheme.typography.bodySmall,
                                color = BkColors.TextSecondary
                            )
                            Text(
                                text = "#${card.angka}",
                                style = MaterialTheme.typography.labelMedium,
                                color = card.accent
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = energi.nama,
                            style = MaterialTheme.typography.titleSmall,
                            color = BkColors.TextPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Gaya Belajar: ${energi.gayaBelajar}",
                            style = MaterialTheme.typography.bodySmall,
                            color = BkColors.TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PedagogySection(
    siswa: StudentProfile,
    onCopyParentWa: () -> Unit,
    onShareParentWa: () -> Unit
) {
    val tipe = HdTypeKey.fromWire(siswa.hd.tipeKey)
    val arketipe = BkKnowledge.PROFIL_ARKETIPE_SD.getValue(tipe)
    val eBakat = AnalysisEngine.energyFor(siswa.matrix.titikB)
    val eInti = AnalysisEngine.energyFor(siswa.matrix.titikTengah)

    HudPanel {
        Text(
            text = "PILAR 3 · PANDUAN PEDAGOGIS GURU & ORANG TUA",
            style = MaterialTheme.typography.labelMedium,
            color = BkColors.CyanAccent
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Strategi Pendampingan ${siswa.nama}",
            style = MaterialTheme.typography.titleLarge,
            color = BkColors.TextPrimary
        )

        Spacer(Modifier.height(12.dp))
        HudSubPanel(borderColor = BkColors.EmeraldAccent.copy(alpha = 0.35f)) {
            Text(
                text = "Kekuatan Utama & Gaya Belajar Alami",
                style = MaterialTheme.typography.titleSmall,
                color = BkColors.EmeraldLight
            )
            Spacer(Modifier.height(6.dp))
            arketipe.kekuatan.forEach { item ->
                Text("• $item", style = MaterialTheme.typography.bodySmall, color = BkColors.TextPrimary)
                Spacer(Modifier.height(4.dp))
            }
            Text(
                text = "• Gaya Belajar Matrix: ${eBakat.gayaBelajar}",
                style = MaterialTheme.typography.bodySmall,
                color = BkColors.SkyLight
            )
        }

        Spacer(Modifier.height(10.dp))
        HudSubPanel(borderColor = BkColors.RoseAccent.copy(alpha = 0.35f)) {
            Text(
                text = "Tantangan & Hal yang Perlu Dikelola",
                style = MaterialTheme.typography.titleSmall,
                color = BkColors.RoseAccent
            )
            Spacer(Modifier.height(6.dp))
            arketipe.tantangan.forEach { item ->
                Text("• $item", style = MaterialTheme.typography.bodySmall, color = BkColors.TextPrimary)
                Spacer(Modifier.height(4.dp))
            }
            Text(
                text = "• Kebutuhan Inti Hati: ${eInti.bayangan}",
                style = MaterialTheme.typography.bodySmall,
                color = BkColors.AmberLight
            )
        }

        Spacer(Modifier.height(10.dp))
        HudSubPanel(borderColor = BkColors.CyanAccent.copy(alpha = 0.35f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.School, contentDescription = null, tint = BkColors.CyanAccent, modifier = Modifier.size(16.dp))
                Text(
                    text = "Strategi Guru di Kelas",
                    style = MaterialTheme.typography.titleSmall,
                    color = BkColors.CyanAccent
                )
            }
            Spacer(Modifier.height(6.dp))
            arketipe.pendekatanGuru.forEach { item ->
                Text("• $item", style = MaterialTheme.typography.bodySmall, color = BkColors.TextPrimary)
                Spacer(Modifier.height(4.dp))
            }
        }

        Spacer(Modifier.height(10.dp))
        HudSubPanel(borderColor = BkColors.AmberAccent.copy(alpha = 0.35f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.FamilyRestroom, contentDescription = null, tint = BkColors.AmberAccent, modifier = Modifier.size(16.dp))
                Text(
                    text = "Saran Pendampingan Orang Tua di Rumah",
                    style = MaterialTheme.typography.titleSmall,
                    color = BkColors.AmberLight
                )
            }
            Spacer(Modifier.height(6.dp))
            arketipe.saranOrtu.forEach { item ->
                Text("• $item", style = MaterialTheme.typography.bodySmall, color = BkColors.TextPrimary)
                Spacer(Modifier.height(4.dp))
            }
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onCopyParentWa,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BkColors.EmeraldAccent,
                        contentColor = BkColors.DeepSpace
                    ),
                    modifier = Modifier.testTag("copy_parent_wa_button")
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.action_copy_wa), fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onShareParentWa,
                    border = BorderStroke(1.dp, BkColors.EmeraldAccent.copy(alpha = 0.6f)),
                    modifier = Modifier.testTag("share_parent_wa_button")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, tint = BkColors.EmeraldLight, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.action_share_wa), color = BkColors.EmeraldLight)
                }
            }
        }
    }
}

@Composable
fun CounselingJournalSection(
    studentName: String,
    isLivePreview: Boolean,
    journalsState: UiState<List<JournalEntry>>,
    onAddEntry: (tanggal: String, topik: String, isi: String, onSuccess: () -> Unit) -> Unit,
    onDeleteEntry: (String) -> Unit
) {
    var tanggal by remember { mutableStateOf(LocalDate.now().toString()) }
    var topik by remember { mutableStateOf("") }
    var isi by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    HudPanel {
        Text(
            text = "PILAR 4 · JURNAL KONSELING & OBSERVASI BK",
            style = MaterialTheme.typography.labelMedium,
            color = BkColors.CyanAccent
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Catatan Pendampingan $studentName",
            style = MaterialTheme.typography.titleLarge,
            color = BkColors.TextPrimary
        )
        Spacer(Modifier.height(12.dp))

        if (isLivePreview) {
            HudSubPanel(borderColor = BkColors.AmberAccent.copy(alpha = 0.4f)) {
                Text(
                    text = "Simpan profil siswa di tab Input terlebih dahulu untuk mulai mencatat dan menyinkronkan jurnal konseling BK.",
                    style = MaterialTheme.typography.bodySmall,
                    color = BkColors.AmberLight
                )
            }
        } else {
            HudSubPanel(borderColor = BkColors.BorderCyan) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.AddCircleOutline, contentDescription = null, tint = BkColors.CyanAccent, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Tambah Catatan Konseling Baru",
                        style = MaterialTheme.typography.titleSmall,
                        color = BkColors.TextPrimary
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = tanggal,
                    onValueChange = { tanggal = it; localError = null },
                    label = { Text("Tanggal (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("journal_date_input")
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = topik,
                    onValueChange = { topik = it; localError = null },
                    label = { Text("Topik Observasi / Sesi") },
                    placeholder = { Text("Misal: Fokus belajar kelompok") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("journal_topic_input")
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = isi,
                    onValueChange = { isi = it; localError = null },
                    label = { Text("Catatan Observasi & Tindak Lanjut") },
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("journal_body_input")
                )

                if (!localError.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(localError!!, style = MaterialTheme.typography.bodySmall, color = BkColors.RoseAccent)
                }

                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        val tglTrim = tanggal.trim()
                        val topikTrim = topik.trim()
                        val isiTrim = isi.trim()
                        when {
                            !Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$").matches(tglTrim) ->
                                localError = "Gunakan format tanggal YYYY-MM-DD (contoh: ${LocalDate.now()})."
                            topikTrim.isEmpty() ->
                                localError = "Topik catatan wajib diisi."
                            isiTrim.isEmpty() ->
                                localError = "Isi catatan konseling wajib diisi."
                            else -> onAddEntry(tglTrim, topikTrim, isiTrim) {
                                topik = ""
                                isi = ""
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_journal_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Simpan Catatan Jurnal", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = BkColors.BorderSubtle)
            Spacer(Modifier.height(12.dp))

            when (journalsState) {
                is UiState.Loading -> {
                    Text("Memuat riwayat jurnal...", style = MaterialTheme.typography.bodySmall, color = BkColors.TextSecondary)
                }
                is UiState.Error -> {
                    Text(journalsState.message, style = MaterialTheme.typography.bodySmall, color = BkColors.RoseAccent)
                }
                is UiState.Success -> {
                    if (journalsState.data.isEmpty()) {
                        Text(
                            text = "Belum ada catatan konseling tersimpan untuk $studentName.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BkColors.TextSecondary
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            journalsState.data.forEach { entry ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = BkColors.SubPanelBg,
                                    border = BorderStroke(1.dp, BkColors.BorderSubtle),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = entry.tanggal,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = BkColors.CyanAccent
                                                )
                                                Text(
                                                    text = entry.topik,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = BkColors.TextPrimary
                                                )
                                            }
                                            IconButton(
                                                onClick = { onDeleteEntry(entry.id) },
                                                modifier = Modifier.testTag("delete_journal_${entry.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.DeleteOutline,
                                                    contentDescription = "Hapus catatan ${entry.topik}",
                                                    tint = BkColors.RoseAccent
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = entry.isi,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = BkColors.TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
