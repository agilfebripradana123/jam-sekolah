# AGENTS.md — Aturan Main & Panduan AI Agent

## 1. Identitas Proyek
- **Nama Aplikasi:** Jam Sekolah
- **Package Name:** `com.diengcyber.jamsekolah`
- **Target Perangkat:** Android Smart TV / Android TV Box (Layar Landscape 16:9)
- **SDK:** Min SDK `24` (Android 7.0), Target SDK `35` (Android 15)
- **Tech Stack:** Kotlin, XML ViewBinding, Room Database (SQLite), Kotlin Coroutines, `MediaPlayer`

## 2. Single Source of Truth
Sebelum menulis atau mengubah kode apa pun, AI Agent **WAJIB** membaca dan mematuhi dokumen berikut:
1. `docs/PRD.md` — Spesifikasi kebutuhan produk & fitur.
2. `docs/DESAIN.md` — Aturan UI/UX Smart TV (10-Foot UI, warna, tipografi, proporsi).
3. `docs/DATABASE_SCHEMA.md` — Kontrak struktur tabel Room/SQLite & format CSV.
4. `docs/TECH_STACK.md` — Daftar library, dependensi, dan batasan teknis build.
5. `PROGRESS.md` — Status tahapan pengembangan terkini.

## 3. Strict Guardrails (Batasan Keras)
1. **Package Name Tetap:** Dilarang mengubah package name `com.diengcyber.jamsekolah`.
2. **Skema Database Inti:** Dilarang mengubah nama kolom inti pada tabel:
   - `jampel`: `id`, `hari`, `jam_mulai`, `jam_selesai`, `keterangan`
   - `jampel_detail`: `id`, `id_jampel`, `mapel`, `guru`, `kelas`
   - Kolom tambahan opsional (misal `audio_uri`) wajib menggunakan migrasi Room yang aman (`Migration(x, y)`).
3. **Offline-First:** Aplikasi wajib berjalan 100% tanpa koneksi internet menggunakan Room SQLite lokal.
4. **Navigasi Remote TV (D-Pad):** Semua tombol, input, dan daftar interaktif wajib mendukung `android:focusable="true"` dan indikator *focus state* visual yang jelas saat disorot tombol arah remote TV. Dilarang membuat komponen *touch-only*.
5. **Always-On Display:** Layar utama wajib menggunakan `WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON` agar Smart TV tidak masuk mode sleep saat Kegiatan Belajar Mengajar (KBM).
6. **Penyimpanan File Internal:** Gambar background dan file audio MP3/WAV yang dipilih user wajib disalin ke internal storage (`context.filesDir`) agar tidak hilang ketika flashdisk atau penyimpanan eksternal dicabut.

## 4. Workflow Pengembangan
1. Baca `PROGRESS.md` sebelum memulai pekerjaan.
2. Kerjakan secara modular sesuai checklist tahapan di `PROGRESS.md`.
3. Update `PROGRESS.md` setiap kali selesai menyelesaikan 1 modul/fitur.
4. Gunakan **Bahasa Indonesia** untuk seluruh teks UI dan komentar dokumentasi utama.
5. **Git Commit & Push per Sesi:** Setiap selesai menyelesaikan 1 sesi tugas/fitur dan memperbarui `PROGRESS.md`, WAJIB jalankan `git status` (pastikan berada di dalam direktori project `JamSekolah` agar tidak menyertakan file luar), lalu lakukan `git add .`, `git commit -m "<pesan commit konvensional>"`, dan `git push origin main` ke repository `https://github.com/agilfebripradana123/jam-sekolah.git` (gunakan pemisah titik koma `;` untuk PowerShell di Windows).
