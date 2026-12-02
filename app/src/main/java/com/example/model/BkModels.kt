package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class HdTypeKey(val wireValue: String) {
    GENERATOR("Generator"),
    MANIFESTING_GENERATOR("Manifesting Generator"),
    PROJECTOR("Projector"),
    MANIFESTOR("Manifestor"),
    REFLECTOR("Reflector");

    companion object {
        fun fromWire(raw: String?): HdTypeKey =
            entries.firstOrNull { it.wireValue == raw } ?: GENERATOR
    }
}

enum class MatrixNodeKey {
    KEPRIBADIAN,
    BAKAT,
    TUJUAN,
    INTI,
    RELASI
}

enum class DashboardTab(val label: String) {
    SEMUA("Terpadu"),
    HD("Human Design"),
    MATRIX("Destiny Matrix"),
    PEDAGOGI("Guru & Ortu"),
    JURNAL("Jurnal BK")
}

data class HdArchetype(
    val labelPendek: String,
    val judulTipe: String,
    val deskripsiTipe: String,
    val strategiJudul: String,
    val strategiIsi: String,
    val kekuatan: List<String>,
    val tantangan: List<String>,
    val pendekatanGuru: List<String>,
    val saranOrtu: List<String>
)

@Keep
@IgnoreExtraProperties
data class AuthorityProfile(
    val nama: String = "",
    val isi: String = ""
)

@Keep
@IgnoreExtraProperties
data class RoleProfile(
    val kode: String = "1/3",
    val nama: String = "",
    val isi: String = ""
)

@Keep
@IgnoreExtraProperties
data class EnergyCenter(
    val nama: String = "",
    val status: String = "Terbuka",
    val ket: String = ""
)

data class DestinyEnergyMeaning(
    val nama: String,
    val cahaya: String,
    val bayangan: String,
    val gayaBelajar: String
)

@Keep
@IgnoreExtraProperties
data class DestinyMatrixData(
    val titikA: Int = 1,
    val titikB: Int = 1,
    val titikC: Int = 1,
    val titikD: Int = 1,
    val titikTengah: Int = 1,
    val titikRelasi: Int = 1,
    val sudutTL: Int = 1,
    val sudutTR: Int = 1,
    val sudutBR: Int = 1,
    val sudutBL: Int = 1,
    val dalamKiri: Int = 1
)

@Keep
@IgnoreExtraProperties
data class HumanDesignData(
    val tipeKey: String = HdTypeKey.GENERATOR.wireValue,
    val otoritas: AuthorityProfile = AuthorityProfile(),
    val profilPeran: RoleProfile = RoleProfile(),
    val pusatEnergi: List<EnergyCenter> = emptyList()
)

@Keep
@IgnoreExtraProperties
data class JournalEntry(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val studentId: String = "",
    val tanggal: String = "",
    val topik: String = "",
    val isi: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudentProfile(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val nama: String = "",
    val kelas: String = "Kelas 1 SD",
    val gender: String = "Perempuan",
    val tgl: Int = 1,
    val bln: Int = 1,
    val thn: Int = 2017,
    val usia: Int = 8,
    val jamLahir: String = "12:00",
    val jamDefault: Boolean = true,
    val observasiAwal: String = "",
    val kodeProfil: String = "",
    val hd: HumanDesignData = HumanDesignData(),
    val matrix: DestinyMatrixData = DestinyMatrixData(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class StudentFormValues(
    val editId: String = "",
    val nama: String = "",
    val kelas: String = "",
    val gender: String = "Perempuan",
    val tgl: String = "",
    val bln: String = "",
    val thn: String = "",
    val jamLahir: String = "12:00",
    val observasiAwal: String = ""
)

data class SampleStudentSeed(
    val nama: String,
    val kelas: String,
    val gender: String,
    val tgl: String,
    val bln: String,
    val thn: String,
    val jamLahir: String,
    val observasiAwal: String
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
