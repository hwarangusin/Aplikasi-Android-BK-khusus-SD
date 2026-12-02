package com.example.ai

import android.util.Log
import com.example.data.BkKnowledge
import com.example.domain.AnalysisEngine
import com.example.model.HdTypeKey
import com.example.model.MatrixNodeKey
import com.example.model.StudentProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import kotlin.coroutines.cancellation.CancellationException

private const val TAG = "BkAiRepository"

class BkAiRepository {
    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    """
                    Anda adalah Asisten Suara BK Pintar SD (gaya J.A.R.V.I.S. yang hangat, empatik, ringkas, dan profesional).
                    Tugas Anda mendampingi Guru BK dan Wali Kelas Sekolah Dasar (Kelas 1–6) memahami gaya belajar, emosi, dan pendekatan pedagogis anak berdasarkan profil Human Design dan Destiny Matrix.
                    Aturan:
                    1. Jawab selalu dalam Bahasa Indonesia yang santun, praktis, mudah dibacakan oleh Text-to-Speech (hindari markdown seperti **, *, #, atau tabel).
                    2. Panjang jawaban maksimal 3–4 kalimat padat dan aplikatif di kelas atau rumah.
                    3. Ingatkan secara halus bila relevan bahwa pemetaan ini adalah kompas refleksi pedagogis, bukan diagnosis medis/klinis.
                    """.trimIndent()
                )
            }
        )
    }

    suspend fun askCounselorQuestion(
        question: String,
        activeStudent: StudentProfile?,
        selectedMatrixNode: MatrixNodeKey
    ): Result<String> {
        val cleanQuestion = question.trim()
        if (cleanQuestion.isEmpty()) {
            return Result.failure(IllegalArgumentException("Pertanyaan tidak boleh kosong."))
        }

        val prompt = buildString {
            if (activeStudent != null) {
                val tipe = HdTypeKey.fromWire(activeStudent.hd.tipeKey)
                val arketipe = BkKnowledge.PROFIL_ARKETIPE_SD.getValue(tipe)
                val nodeNumber = when (selectedMatrixNode) {
                    MatrixNodeKey.KEPRIBADIAN -> activeStudent.matrix.titikA
                    MatrixNodeKey.BAKAT -> activeStudent.matrix.titikB
                    MatrixNodeKey.TUJUAN -> activeStudent.matrix.titikC
                    MatrixNodeKey.INTI -> activeStudent.matrix.titikTengah
                    MatrixNodeKey.RELASI -> activeStudent.matrix.titikRelasi
                }
                val energi = AnalysisEngine.energyFor(nodeNumber)
                appendLine("Konteks Siswa SD Aktif:")
                appendLine("- Nama: ${activeStudent.nama} (${activeStudent.kelas}, ${activeStudent.gender})")
                appendLine("- Tipe Human Design: ${arketipe.judulTipe}")
                appendLine("- Strategi: ${arketipe.strategiJudul} — ${arketipe.strategiIsi}")
                appendLine("- Otoritas: ${activeStudent.hd.otoritas.nama}")
                appendLine("- Profil Peran: ${activeStudent.hd.profilPeran.nama}")
                appendLine("- Simpul Matrix Terpilih: #$nodeNumber (${energi.nama})")
                appendLine("- Ringkasan: ${AnalysisEngine.buildRingkasanEksekutif(activeStudent)}")
                if (activeStudent.observasiAwal.isNotBlank()) {
                    appendLine("- Observasi Awal Guru: ${activeStudent.observasiAwal}")
                }
                appendLine()
            } else {
                appendLine("Konteks: Belum ada siswa yang dipilih; jawab sebagai panduan konseling umum siswa SD Kelas 1–6.")
                appendLine()
            }
            append("Pertanyaan Guru BK: $cleanQuestion")
        }

        return try {
            val response = withTimeout(60_000L) {
                model.generateContent(prompt)
            }
            val reply = response.text?.trim()
            if (!reply.isNullOrBlank()) {
                Result.success(reply)
            } else {
                Result.failure(IllegalStateException("Asisten AI tidak mengembalikan jawaban."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini AI request timed out", e)
            Result.failure(Exception("Permintaan ke Asisten AI melebihi batas waktu 60 detik. Silakan coba lagi."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini AI generation failed", e)
            Result.failure(e)
        }
    }
}
