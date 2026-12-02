package com.example.domain

import com.example.data.BkKnowledge
import com.example.model.DestinyEnergyMeaning
import com.example.model.DestinyMatrixData
import com.example.model.EnergyCenter
import com.example.model.HdTypeKey
import com.example.model.HumanDesignData
import com.example.model.MatrixNodeKey
import com.example.model.StudentProfile
import java.time.LocalDate
import kotlin.math.abs

data class AnalysisResult(
    val jamDigunakan: String,
    val jamDefault: Boolean,
    val kodeProfil: String,
    val hd: HumanDesignData,
    val matrix: DestinyMatrixData
)

object AnalysisEngine {
    private val timeRegex = Regex("^\\d{2}:\\d{2}$")

    fun reduksiKe22(angka: Int): Int {
        var n = abs(angka)
        if (n == 0) return 22
        while (n > 22) {
            n = n.toString().sumOf { it.digitToIntOrNull() ?: 0 }
        }
        return if (n == 0) 22 else n
    }

    fun reduksiSatuDigit(angka: Int): Int {
        var total = abs(angka)
        while (total > 9) {
            total = total.toString().sumOf { it.digitToIntOrNull() ?: 0 }
        }
        return if (total == 0) 9 else total
    }

    fun isTanggalValid(tgl: Int, bln: Int, thn: Int): Boolean {
        return try {
            LocalDate.of(thn, bln, tgl)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun hitungUsiaTahun(tgl: Int, bln: Int, thn: Int): Int {
        val hariIni = LocalDate.now()
        var usia = hariIni.year - thn
        val belumUltah =
            hariIni.monthValue < bln ||
                (hariIni.monthValue == bln && hariIni.dayOfMonth < tgl)
        if (belumUltah) usia -= 1
        return usia.coerceIn(4, 20)
    }

    fun hitungAnalisisLengkapSD(
        tgl: Int,
        bln: Int,
        thn: Int,
        jamLahirStr: String
    ): AnalysisResult {
        val jamAman = if (timeRegex.matches(jamLahirStr)) jamLahirStr else "12:00"
        val parts = jamAman.split(":")
        val jamBagian = parts.getOrNull(0)?.toIntOrNull() ?: 12
        val menitBagian = parts.getOrNull(1)?.toIntOrNull() ?: 0

        // BAGIAN A: DESTINY MATRIX (SISTEM KLASIK 1-22)
        val titikA = reduksiKe22(tgl)
        val titikB = reduksiKe22(bln)
        val jumlahDigitTahun = abs(thn).toString().sumOf { it.digitToIntOrNull() ?: 0 }
        val titikC = reduksiKe22(jumlahDigitTahun)
        val titikD = reduksiKe22(titikA + titikB + titikC)
        val titikTengah = reduksiKe22(titikA + titikB + titikC + titikD)

        val sudutTL = reduksiKe22(titikA + titikB)
        val sudutTR = reduksiKe22(titikB + titikC)
        val sudutBR = reduksiKe22(titikC + titikD)
        val sudutBL = reduksiKe22(titikD + titikA)
        val dalamKiri = reduksiKe22(titikA + titikTengah)
        val titikRelasi = reduksiKe22(titikC + titikD + titikTengah)

        val matrix = DestinyMatrixData(
            titikA = titikA,
            titikB = titikB,
            titikC = titikC,
            titikD = titikD,
            titikTengah = titikTengah,
            titikRelasi = titikRelasi,
            sudutTL = sudutTL,
            sudutTR = sudutTR,
            sudutBR = sudutBR,
            sudutBL = sudutBL,
            dalamKiri = dalamKiri
        )

        // BAGIAN B: HUMAN DESIGN GENERATOR DETERMINISTIK
        val yDigit = reduksiSatuDigit(thn)
        val bobotJam = reduksiSatuDigit(jamBagian + (menitBagian / 15))

        val urutanTipe = listOf(
            HdTypeKey.GENERATOR,
            HdTypeKey.MANIFESTING_GENERATOR,
            HdTypeKey.PROJECTOR,
            HdTypeKey.MANIFESTOR,
            HdTypeKey.REFLECTOR
        )
        val indeksTipe = abs(tgl * 3 + bln * 5 + yDigit * 7 + bobotJam) % 5
        val tipeKey = urutanTipe[indeksTipe]

        val otoritasList = BkKnowledge.DAFTAR_OTORITAS_SD
        var indeksOtoritas = abs(tgl + bln * 2 + bobotJam) % otoritasList.size
        if (tipeKey == HdTypeKey.REFLECTOR) {
            indeksOtoritas = 6
        } else if (tipeKey == HdTypeKey.GENERATOR || tipeKey == HdTypeKey.MANIFESTING_GENERATOR) {
            indeksOtoritas = if (abs(tgl + bobotJam) % 2 == 0) 1 else 0
        }
        val otoritas = otoritasList[indeksOtoritas]

        val profilList = BkKnowledge.DAFTAR_PROFIL_PERAN_SD
        val indeksProfilPeran = abs(titikA + titikB + bobotJam) % profilList.size
        val profilPeran = profilList[indeksProfilPeran]

        val sakralAktif =
            tipeKey == HdTypeKey.GENERATOR || tipeKey == HdTypeKey.MANIFESTING_GENERATOR
        val pusatEnergi = listOf(
            EnergyCenter(
                nama = "Sakral (Vitalitas)",
                status = if (sakralAktif) "Terdefinisi" else "Terbuka",
                ket = if (sakralAktif) {
                    "Energi kerja stabil saat antusias"
                } else {
                    "Perlu jeda istirahat terukur"
                }
            ),
            EnergyCenter(
                nama = "Emosi (Perasaan)",
                status = if ((titikTengah + bln) % 2 == 0) "Terdefinisi" else "Terbuka",
                ket = if ((titikTengah + bln) % 2 == 0) {
                    "Punya gelombang rasa khas"
                } else {
                    "Sangat peka emosi sekitar"
                }
            ),
            EnergyCenter(
                nama = "Kepala (Pikiran)",
                status = if ((titikB + tgl) % 2 == 0) "Terdefinisi" else "Terbuka",
                ket = if ((titikB + tgl) % 2 == 0) {
                    "Fokus pada pertanyaan inti"
                } else {
                    "Kaya rasa ingin tahu luas"
                }
            ),
            EnergyCenter(
                nama = "Tenggorokan (Ekspresi)",
                status = if ((titikA + bobotJam) % 2 == 0) "Terdefinisi" else "Terbuka",
                ket = if ((titikA + bobotJam) % 2 == 0) {
                    "Gaya bicara konsisten"
                } else {
                    "Luwes menyesuaikan lawan bicara"
                }
            ),
            EnergyCenter(
                nama = "Pusat Diri (G-Center)",
                status = if ((titikC + titikD) % 2 == 0) "Terdefinisi" else "Terbuka",
                ket = if ((titikC + titikD) % 2 == 0) {
                    "Punya arah minat kuat"
                } else {
                    "Sangat dipengaruhi suasana kelas"
                }
            )
        )

        return AnalysisResult(
            jamDigunakan = jamAman,
            jamDefault = jamAman == "12:00",
            kodeProfil = "HD ${profilPeran.kode} · Matrix $titikA-$titikB-$titikC (Inti #$titikTengah)",
            hd = HumanDesignData(
                tipeKey = tipeKey.wireValue,
                otoritas = otoritas,
                profilPeran = profilPeran,
                pusatEnergi = pusatEnergi
            ),
            matrix = matrix
        )
    }

    fun energyFor(num: Int): DestinyEnergyMeaning =
        BkKnowledge.DESTINY_MATRIX_22_SD[num]
            ?: BkKnowledge.DESTINY_MATRIX_22_SD.getValue(1)

    fun buildRingkasanEksekutif(siswa: StudentProfile): String {
        val tipe = HdTypeKey.fromWire(siswa.hd.tipeKey)
        val arketipeHD = BkKnowledge.PROFIL_ARKETIPE_SD.getValue(tipe)
        val m = siswa.matrix
        val ePribadi = energyFor(m.titikA)
        val eBakat = energyFor(m.titikB)
        val eInti = energyFor(m.titikTengah)

        return "${siswa.nama} (${siswa.kelas}) memiliki karakter dasar tipe ${arketipeHD.judulTipe} dengan peran belajar ${siswa.hd.profilPeran.nama}. " +
            "Dalam peta Destiny Matrix, kepribadian utamanya dipengaruhi ${ePribadi.nama} dan bakat alaminya diperkuat oleh ${eBakat.nama}, " +
            "dengan zona nyaman emosional pada ${eInti.nama}. Secara keseluruhan, ananda akan berkembang optimal ketika guru menggunakan strategi " +
            "\"${arketipeHD.strategiJudul.lowercase()}\" serta memberi ruang aman sesuai pola belajarnya."
    }

    fun buildPesanOrangTuaWA(siswa: StudentProfile): String {
        val tipe = HdTypeKey.fromWire(siswa.hd.tipeKey)
        val arketipeHD = BkKnowledge.PROFIL_ARKETIPE_SD.getValue(tipe)
        val eInti = energyFor(siswa.matrix.titikTengah)
        val eBakat = energyFor(siswa.matrix.titikB)
        val bakatLabel = if (eBakat.nama.contains("·")) {
            eBakat.nama.substringAfter("·").trim()
        } else {
            eBakat.nama
        }

        return buildString {
            appendLine("Assalamu'alaikum / Salam hangat Ayah & Bunda dari ananda *${siswa.nama}* (${siswa.kelas}).")
            appendLine()
            appendLine("Melalui pemetaan gaya belajar & potensi karakter di layanan Bimbingan Konseling sekolah, ananda memiliki kecenderungan karakter *${arketipeHD.judulTipe}* dengan kekuatan alami di bidang *$bakatLabel*.")
            appendLine()
            appendLine("*Tips Pendampingan Hangat di Rumah:*")
            arketipeHD.saranOrtu.forEach { appendLine("• $it") }
            appendLine("• Kebutuhan Inti Hati Ananda: ${eInti.cahaya}")
            appendLine()
            append("Semoga catatan kecil ini bermanfaat untuk mendampingi ananda belajar dengan gembira di rumah. Terima kasih atas kerja sama Ayah & Bunda.")
        }
    }

    fun buildLaporanLengkapText(siswa: StudentProfile): String {
        val tipe = HdTypeKey.fromWire(siswa.hd.tipeKey)
        val arketipeHD = BkKnowledge.PROFIL_ARKETIPE_SD.getValue(tipe)
        val m = siswa.matrix
        val namaBln = BkKnowledge.NAMA_BULAN.getOrElse(siswa.bln) { "" }

        return buildString {
            appendLine("LAPORAN PROFIL KARAKTER SISWA — BK PINTAR SD")
            appendLine("=======================================================")
            appendLine("Nama Siswa : ${siswa.nama} (${siswa.gender})")
            appendLine("Kelas      : ${siswa.kelas} (~${siswa.usia} Tahun)")
            appendLine("Tgl Lahir  : ${siswa.tgl} $namaBln ${siswa.thn} | Jam: ${siswa.jamLahir}")
            appendLine("Kode Peta  : ${siswa.kodeProfil}")
            appendLine()
            appendLine("[1] RINGKASAN EKSEKUTIF")
            appendLine(buildRingkasanEksekutif(siswa))
            appendLine()
            appendLine("[2] HUMAN DESIGN ANAK")
            appendLine("- Tipe Energi  : ${arketipeHD.judulTipe}")
            appendLine("- Strategi     : ${arketipeHD.strategiJudul} — ${arketipeHD.strategiIsi}")
            appendLine("- Otoritas     : ${siswa.hd.otoritas.nama}")
            appendLine("- Profil Peran : ${siswa.hd.profilPeran.nama}")
            appendLine()
            appendLine("[3] DESTINY MATRIX (MATRIKS POTENSI 22 ENERGI)")
            appendLine("- Kepribadian Utama (A) : #${m.titikA} (${energyFor(m.titikA).nama})")
            appendLine("- Bakat Alami (B)       : #${m.titikB} (${energyFor(m.titikB).nama})")
            appendLine("- Tugas Belajar (C)     : #${m.titikC} (${energyFor(m.titikC).nama})")
            appendLine("- Inti Hati (Tengah)    : #${m.titikTengah} (${energyFor(m.titikTengah).nama})")
            appendLine("- Harmoni Sosial        : #${m.titikRelasi} (${energyFor(m.titikRelasi).nama})")
            appendLine()
            appendLine("[4] STRATEGI PENDEKATAN GURU DI KELAS")
            arketipeHD.pendekatanGuru.forEach { appendLine("- $it") }
            appendLine()
            append("Catatan Etika: Kompas reflektif & empati pedagogis guru, bukan diagnosis medis/psikologis.")
        }
    }

    fun buildAssistantBriefingScript(
        siswa: StudentProfile?,
        mode: String,
        selectedMatrixNode: MatrixNodeKey
    ): String {
        if (siswa == null) {
            return "Halo Bapak dan Ibu Guru. Saya asisten suara BK Pintar SD. " +
                "Silakan isi tanggal lahir siswa pada formulir Input, atau tekan Contoh Data Siswa agar saya dapat membacakan profil Human Design dan Destiny Matrix anak."
        }
        val tipe = HdTypeKey.fromWire(siswa.hd.tipeKey)
        val arketipe = BkKnowledge.PROFIL_ARKETIPE_SD.getValue(tipe)
        return when (mode) {
            "ringkasan" -> "Laporan singkat untuk ananda ${siswa.nama}. ${buildRingkasanEksekutif(siswa)}"
            "kelas" -> {
                val strategiList = arketipe.pendekatanGuru.take(3).joinToString(" ")
                "Strategi pendekatan kelas untuk ${siswa.nama}, tipe ${arketipe.judulTipe}. $strategiList"
            }
            "ortu" -> {
                val saranList = arketipe.saranOrtu.take(3).joinToString(" ")
                "Saran pendampingan hangat di rumah untuk orang tua dari ${siswa.nama}. $saranList"
            }
            else -> {
                val (label, angka) = when (selectedMatrixNode) {
                    MatrixNodeKey.KEPRIBADIAN -> "Kepribadian Utama Titik A" to siswa.matrix.titikA
                    MatrixNodeKey.BAKAT -> "Bakat Alami Titik B" to siswa.matrix.titikB
                    MatrixNodeKey.TUJUAN -> "Tugas Belajar Titik C" to siswa.matrix.titikC
                    MatrixNodeKey.INTI -> "Inti Hati Titik Tengah" to siswa.matrix.titikTengah
                    MatrixNodeKey.RELASI -> "Harmoni Sosial" to siswa.matrix.titikRelasi
                }
                val energi = energyFor(angka)
                "Simpul $label ananda ${siswa.nama} berada pada energi nomor $angka, yaitu ${energi.nama}. " +
                    "Potensi positifnya: ${energi.cahaya} Sedangkan area bimbingannya: ${energi.bayangan}"
            }
        }
    }
}
