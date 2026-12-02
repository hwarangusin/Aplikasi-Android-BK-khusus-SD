# BK Pintar SD — Android (Kotlin & Jetpack Compose)

Aplikasi Android untuk pemetaan karakter, gaya belajar, potensi emosional, dan jurnal konseling siswa Sekolah Dasar (Kelas 1–6) berbasis **Human Design** dan **Destiny Matrix 22 Energi**.

## Fitur Utama

- **Input Data Siswa & Telemetri Langsung**: Formulir data kelahiran siswa SD (Kelas 1–6), pemilih tanggal/jam lahir, catatan observasi awal guru, pemuat contoh data siswa (Aisyah, Raka, Nadia), serta pratinjau otomatis secara real-time.
- **Dasbor Human Design & Destiny Matrix 3D/2D**:
  - Profil tipe energi (*Generator*, *Manifesting Generator*, *Projector*, *Manifestor*, *Reflector*), strategi, otoritas, profil peran, dan 5 pusat energi.
  - Visualisasi interaktif **Hologram 3D** (rotasi sentuh, auto-orbit, urai lapisan Z, reset kamera, dan ketuk simpul) serta **Diagram Oktagram 2D**.
- **Panduan Pedagogis Guru & Orang Tua + Cetak/Bagikan**: Strategi kelas, saran pengasuhan rumah, salin/bagikan pesan WhatsApp orang tua, serta cetak laporan BK via Android Print Manager.
- **Arsip Siswa & Jurnal Konseling BK (Cloud Firestore)**: Autentikasi Google Sign-In melalui Jetpack Credential Manager dengan penyimpanan per akun Guru BK di Cloud Firestore, pencarian nama, serta filter kelas dan tipe energi.
- **Asisten Suara BK (Firebase AI Logic + TextToSpeech)**: Tanya-jawab kontekstual siswa bersama model Gemini (`gemini-3.8-flash`) dilengkapi pembacaan suara berbahasa Indonesia.
