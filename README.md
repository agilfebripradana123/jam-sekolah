# Jam Sekolah — Digital Signage & Bel Otomatis Smart TV / Android

**Jam Sekolah** (`com.diengcyber.jamsekolah`) adalah aplikasi *digital signage* dan bel sekolah otomatis berbasis Android yang dirancang khusus untuk **Android Smart TV / Android TV Box** serta mendukung **HP & Tablet Android** dalam mode *landscape* maupun *kiosk / home launcher*. Dikembangkan oleh **Dieng Cyber** ([diengcyber.com](https://diengcyber.com)), aplikasi ini berjalan **100% offline** (*offline-first*) menggunakan database lokal SQLite (Room) untuk menampilkan jam digital `WIB`, jadwal Kegiatan Belajar Mengajar (KBM) aktif & berikutnya, roster mata pelajaran dan guru dengan *auto-scroll*, *running text* informasi sekolah, serta pemutar bel sekolah otomatis.

---

## Fitur Utama

- **Layar Utama Landscape Responsif (10-Foot UI):**
  - Mendukung berbagai ukuran layar mulai dari HP/Tablet *landscape* hingga Smart TV (720p, 1080p, 4K) dengan tata letak *Dark Glassmorphism* kontras tinggi.
  - Jam digital `WIB` berukuran besar dengan angka tabular (`tnum`), pemisahan detik, tanggal lengkap Bahasa Indonesia, *progress bar* hitung mundur sesi aktif, dan kartu informasi **Sesi Berikutnya**.
  - Layar tetap menyala (*Always-On Display* via `FLAG_KEEP_SCREEN_ON`) selama KBM berlangsung.
  - Pop-up alert bel *fullscreen* otomatis (tampil 12 detik tanpa tombol) saat pergantian jam pelajaran, istirahat, upacara, maupun waktu pulang sekolah.
- **Manajemen Jadwal Offline-First & CSV:**
  - Berbasis database lokal Room SQLite (`jampel` dan `jampel_detail`).
  - Fitur **Export Template CSV** untuk memudahkan pengisian jadwal di komputer dan **Upload/Import Jadwal `.csv`** melalui Storage Access Framework (SAF).
  - Mendukung baris opsional `#info,"..."` pada file CSV untuk memperbarui *running text* informasi sekolah secara langsung saat impor.
- **Kustomisasi Tampilan & Audio Bel:**
  - Edit dan reset **Logo Sekolah** serta **Nama & Alamat Sekolah**.
  - **Slideshow Background Otomatis** hingga 10 gambar (aset bawaan atau multi-pilih gambar kustom yang dikompresi otomatis ke internal storage) dengan pengaturan durasi ganti (`5`–`120` detik) dan tingkat kegelapan *overlay* (`20%`–`95%`, default `60%`).
  - Pengaturan audio bel kustom (`.mp3` / `.wav`) per sesi maupun bel default bawaan aplikasi, lengkap dengan tombol **Tes Bel**.
- **Navigasi Dual Input (Remote TV & Touchscreen):**
  - Mendukung penuh navigasi D-Pad & tombol Enter pada remote Smart TV / remote Bluetooth dengan indikator fokus kuning emas (`#FACC15`), sekaligus responsif untuk layar sentuh.
- **Mode Home Launcher / Kiosk:**
  - Dapat dijadikan *Home Launcher* utama pada perangkat Android/Smart TV agar langsung menampilkan papan jadwal saat perangkat menyala, disertai tombol keluar/ganti launcher di halaman Pengaturan.

---

## Tech Stack & Arsitektur

- **Bahasa & UI:** Kotlin, XML Layout dengan `ViewBinding`, Material Components.
- **Arsitektur & Asinkronus:** Kotlin Coroutines, `StateFlow`, AndroidX Lifecycle (`lifecycle-viewmodel-ktx`, `lifecycle-runtime-ktx`).
- **Database Lokal:** Room Database (`room-runtime`, `room-ktx`, `ksp`).
- **Media & Storage:** Coil (image loading), `MediaPlayer` & `AudioTrack` (audio bel & fallback nada dua-tone), Android Storage Access Framework (SAF), dan penyimpanan internal (`context.filesDir`).

### Struktur Direktori Utama

```text
app/src/main/java/com/diengcyber/jamsekolah/
├── MainActivity.kt                  # Layar utama dashboard Smart TV & launcher
├── data/
│   ├── db/
│   │   ├── AppDatabase.kt           # Konfigurasi Room Database
│   │   ├── dao/JampelDao.kt         # Query jadwal & detail relasi
│   │   ├── entity/                  # Entitas JampelEntity & JampelDetailEntity
│   │   └── model/                   # Model relasi JampelWithDetails
│   ├── parser/CsvScheduleParser.kt  # Parser import/export CSV & baris #info
│   └── prefs/SettingsManager.kt     # Manajemen preferensi tampilan & sekolah
├── service/
│   ├── ScheduleEngine.kt            # Mesin evaluasi waktu real-time & pemicu bel
│   └── BellAudioPlayer.kt           # Pemutar audio bel internal & fallback
├── ui/
│   ├── adapter/                     # Adapter daftar jadwal auto-scroll & sesi bel
│   └── settings/SettingsActivity.kt # Halaman pengaturan lengkap
└── utils/
    ├── InternalStorageHelper.kt     # Salin & kompresi file gambar/audio internal
    └── TimeHelper.kt                # Utilitas format waktu & tanggal WIB
```

---

## Format CSV Jadwal (`template_jadwal.csv`)

Operator sekolah dapat mengisi jadwal menggunakan Microsoft Excel, LibreOffice Calc, atau editor teks dengan format CSV (mendukung pemisah koma `,` maupun titik koma `;`).

### Struktur Kolom

- Baris pertama (opsional): `#info,"<teks running text pengumuman sekolah>"`
- Baris header wajib: `hari,jam_mulai,jam_selesai,keterangan,kelas,mapel,guru`

| Kolom | Keterangan | Contoh |
| :--- | :--- | :--- |
| `hari` | Nama hari dalam Bahasa Indonesia (`Senin`–`Minggu`) | `Senin` |
| `jam_mulai` | Waktu mulai sesi format `HH:mm` | `07:45` |
| `jam_selesai` | Waktu selesai sesi format `HH:mm` | `08:30` |
| `keterangan` | Nama sesi (`Upacara Bendera`, `Jam Ke-1`, `Istirahat`, dll.) | `Jam Ke-1` |
| `kelas` | Nama kelas (isi `-` jika sesi non-KBM seperti Upacara/Istirahat) | `X RPL 1` |
| `mapel` | Nama mata pelajaran (isi `-` jika non-KBM) | `Pemrograman Dasar` |
| `guru` | Nama guru pengajar (isi `-` jika non-KBM) | `Budi Santoso` |

### Contoh Isi `template_jadwal.csv`

```csv
#info,"Berita Sekolah: Harap menjaga ketertiban, kebersihan, dan semangat belajar selama Kegiatan Belajar Mengajar berlangsung."
hari,jam_mulai,jam_selesai,keterangan,kelas,mapel,guru
Senin,07:00,07:45,Upacara Bendera,-,-,-
Senin,07:45,08:30,Jam Ke-1,X RPL 1,Pemrograman Dasar,Budi Santoso
Senin,07:45,08:30,Jam Ke-1,XI TKJ 1,Administrasi Sistem Jaringan,Siti Aminah
Senin,09:15,09:30,Istirahat,-,-,-
```

> Catatan: Baris dengan kombinasi `hari`, `jam_mulai`, `jam_selesai`, dan `keterangan` yang sama akan otomatis digabung menjadi satu sesi utama dengan beberapa daftar kelas di dalamnya.

---

## Cara Build & Instalasi

### Prasyarat
- **Android Studio** (versi terbaru yang mendukung AGP & Kotlin sesuai `gradle/libs.versions.toml`)
- **JDK 17**
- **Android SDK** (Min SDK `24` / Android 7.0, Compile & Target SDK `35` / Android 15)

### Langkah Build APK
1. Clone repository ini dan buka di Android Studio, atau jalankan perintah Gradle dari root project:
   ```powershell
   .\gradlew.bat assembleDebug
   ```
2. File APK hasil build akan tersedia di:
   ```text
   app/build/outputs/apk/debug/app-debug.apk
   ```
   *(Atau gunakan menu **Build > Build Bundle(s) / APK(s) > Build APK(s)** di Android Studio).*

### Instalasi ke Smart TV / Android TV Box

#### 1. Melalui ADB Wireless (Jaringan Lokal)
1. Aktifkan **Developer Options** dan **USB/Network Debugging** pada Smart TV / Android TV Box.
2. Hubungkan perangkat melalui ADB dan instal APK:
   ```powershell
   adb connect <IP_SMART_TV>:5555
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

#### 2. Melalui Flashdisk
1. Salin file `app-debug.apk` ke dalam flashdisk.
2. Colokkan flashdisk ke port USB Smart TV / Android Box, lalu buka menggunakan aplikasi File Manager di TV dan pilih **Install**.

#### 3. Menjadikan Aplikasi sebagai Home Launcher
1. Setelah terinstal, tekan tombol **Home** pada remote TV.
2. Pilih **Jam Sekolah** dan pilih **Always (Selalu)** jika ingin aplikasi otomatis terbuka setiap kali TV dinyalakan.
3. Untuk keluar atau mengganti kembali ke launcher bawaan TV, buka menu **Pengaturan** (ikon gerigi di pojok kanan atas) lalu pilih tombol **Ganti / Keluar Launcher**.

---

## Daftar Dokumentasi Teknis

- [`docs/PRD.md`](docs/PRD.md) — Spesifikasi kebutuhan produk dan fitur aplikasi.
- [`docs/DESAIN.md`](docs/DESAIN.md) — Panduan desain UI/UX Smart TV (*10-Foot UI*, palet warna, tipografi, dan proporsi layar).
- [`docs/DATABASE_SCHEMA.md`](docs/DATABASE_SCHEMA.md) — Kontrak struktur tabel Room/SQLite dan aturan parser CSV.
- [`docs/TECH_STACK.md`](docs/TECH_STACK.md) — Daftar library, dependensi, dan batasan teknis build.
- [`PROGRESS.md`](PROGRESS.md) — Catatan status dan riwayat tahapan pengembangan.
