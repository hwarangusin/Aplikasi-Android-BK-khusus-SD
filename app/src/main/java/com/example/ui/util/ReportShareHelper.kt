package com.example.ui.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.text.TextUtils
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.BkKnowledge
import com.example.domain.AnalysisEngine
import com.example.model.HdTypeKey
import com.example.model.StudentProfile

object ReportShareHelper {
    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun shareText(context: Context, subject: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Bagikan Laporan BK"))
    }

    fun printStudentReport(context: Context, siswa: StudentProfile) {
        val webView = WebView(context)
        val tipe = HdTypeKey.fromWire(siswa.hd.tipeKey)
        val arketipe = BkKnowledge.PROFIL_ARKETIPE_SD.getValue(tipe)
        val namaBulan = BkKnowledge.NAMA_BULAN.getOrElse(siswa.bln) { "" }
        val escNama = TextUtils.htmlEncode(siswa.nama)
        val escKelas = TextUtils.htmlEncode(siswa.kelas)
        val escGender = TextUtils.htmlEncode(siswa.gender)
        val escKode = TextUtils.htmlEncode(siswa.kodeProfil)
        val escRingkasan = TextUtils.htmlEncode(AnalysisEngine.buildRingkasanEksekutif(siswa))
        val escJudulTipe = TextUtils.htmlEncode(arketipe.judulTipe)
        val escStrategi = TextUtils.htmlEncode("${arketipe.strategiJudul} — ${arketipe.strategiIsi}")
        val escOtoritas = TextUtils.htmlEncode(siswa.hd.otoritas.nama)
        val escPeran = TextUtils.htmlEncode(siswa.hd.profilPeran.nama)

        val m = siswa.matrix
        val guruItems = arketipe.pendekatanGuru.joinToString("") {
            "<li>${TextUtils.htmlEncode(it)}</li>"
        }
        val ortuItems = arketipe.saranOrtu.joinToString("") {
            "<li>${TextUtils.htmlEncode(it)}</li>"
        }

        val html = """
            <!DOCTYPE html>
            <html lang="id">
            <head>
              <meta charset="utf-8"/>
              <style>
                body { font-family: sans-serif; color: #0f172a; margin: 24px; line-height: 1.5; }
                .header { border-bottom: 2px solid #0891b2; padding-bottom: 12px; margin-bottom: 16px; }
                .tag { font-size: 11px; color: #0e7490; font-weight: bold; letter-spacing: 0.5px; }
                h1 { margin: 4px 0; font-size: 22px; }
                .meta { font-size: 12px; color: #475569; }
                .card { border: 1px solid #cbd5e1; border-radius: 8px; padding: 14px; margin-bottom: 14px; background: #f8fafc; }
                h2 { font-size: 14px; color: #0f172a; margin: 0 0 8px 0; }
                ul { margin: 6px 0 0 18px; padding: 0; }
                li { margin-bottom: 4px; font-size: 13px; }
                .ethics { font-size: 11px; color: #78350f; background: #fffbeb; border: 1px solid #fde68a; padding: 10px; border-radius: 6px; }
              </style>
            </head>
            <body>
              <div class="header">
                <div class="tag">LAPORAN PROFIL KARAKTER SISWA — BK PINTAR SD</div>
                <h1>$escNama</h1>
                <div class="meta">$escKelas · $escGender · Usia ~${siswa.usia} Tahun · Lahir ${siswa.tgl} $namaBulan ${siswa.thn} (${siswa.jamLahir})</div>
                <div class="meta"><strong>$escKode</strong></div>
              </div>
              <div class="card">
                <h2>Ringkasan Eksekutif Sinergi</h2>
                <p style="font-size:13px;margin:0;">$escRingkasan</p>
              </div>
              <div class="card">
                <h2>Human Design Siswa</h2>
                <p style="font-size:13px;margin:0 0 4px 0;"><strong>Tipe Energi:</strong> $escJudulTipe</p>
                <p style="font-size:13px;margin:0 0 4px 0;"><strong>Strategi:</strong> $escStrategi</p>
                <p style="font-size:13px;margin:0 0 4px 0;"><strong>Otoritas:</strong> $escOtoritas</p>
                <p style="font-size:13px;margin:0;"><strong>Profil Peran:</strong> $escPeran</p>
              </div>
              <div class="card">
                <h2>Destiny Matrix (Matriks 22 Energi)</h2>
                <ul>
                  <li>Kepribadian Utama (A): #${m.titikA} — ${TextUtils.htmlEncode(AnalysisEngine.energyFor(m.titikA).nama)}</li>
                  <li>Bakat Alami (B): #${m.titikB} — ${TextUtils.htmlEncode(AnalysisEngine.energyFor(m.titikB).nama)}</li>
                  <li>Tugas Belajar (C): #${m.titikC} — ${TextUtils.htmlEncode(AnalysisEngine.energyFor(m.titikC).nama)}</li>
                  <li>Inti Hati (Tengah): #${m.titikTengah} — ${TextUtils.htmlEncode(AnalysisEngine.energyFor(m.titikTengah).nama)}</li>
                  <li>Harmoni Sosial: #${m.titikRelasi} — ${TextUtils.htmlEncode(AnalysisEngine.energyFor(m.titikRelasi).nama)}</li>
                </ul>
              </div>
              <div class="card">
                <h2>Strategi Pendekatan Guru di Kelas</h2>
                <ul>$guruItems</ul>
                <h2 style="margin-top:12px;">Saran Pendampingan Orang Tua</h2>
                <ul>$ortuItems</ul>
              </div>
              <div class="ethics">
                <strong>Catatan Etika:</strong> Hasil pemetaan ini adalah kompas refleksi dan empati pedagogis Guru BK &amp; Wali Kelas, bukan diagnosis medis maupun psikologis.
              </div>
            </body>
            </html>
        """.trimIndent()

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                if (printManager != null && view != null) {
                    val jobName = "Laporan_BK_${siswa.nama.replace(" ", "_")}"
                    val adapter = view.createPrintDocumentAdapter(jobName)
                    printManager.print(jobName, adapter, PrintAttributes.Builder().build())
                }
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }
}
