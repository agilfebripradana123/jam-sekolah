<div align="center">

# Jam Sekolah — Digital Signage & Bel Otomatis

**Papan Jadwal Pelajaran Digital & Bel Sekolah Otomatis untuk Android Smart TV, TV Box, Tablet, dan HP**

[![Platform](https://img.shields.io/badge/Platform-Android%20%7C%20Smart%20TV-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/tv)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9%2B-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![MinSDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-0284C7?style=for-the-badge)](https://developer.android.com)
[![TargetSDK](https://img.shields.io/badge/Target%20SDK-35%20(Android%2015)-0369A1?style=for-the-badge)](https://developer.android.com)
[![Offline](https://img.shields.io/badge/Mode-100%25%20Offline--First-10B981?style=for-the-badge)](#)

Dikembangkan oleh **[Dieng Cyber](https://diengcyber.com)** · Application ID: `com.diengcyber.jamsekolah`

[Fitur Utama](#-fitur-utama) · [Tech Stack](#-tech-stack--arsitektur) · [Format CSV](#-format-csv-jadwal-template_jadwalcsv) · [Build & Instalasi](#-cara-build--instalasi) · [Dokumentasi](#-daftar-dokumentasi-teknis)

</div>

---

## Tentang Aplikasi

**Jam Sekolah** adalah aplikasi *digital signage* dan bel sekolah otomatis yang dirancang khusus untuk **Android Smart TV / Android TV Box** serta mendukung **HP & Tablet Android** dalam mode *landscape* maupun *kiosk / home launcher*. Aplikasi ini berjalan **100% offline** (*offline-first*) menggunakan database lokal SQLite (Room) untuk menampilkan jam digital `WIB`, jadwal Kegiatan Belajar Mengajar (KBM) aktif & berikutnya, roster mata pelajaran dan guru dengan *auto-scroll*, *running text* informasi sekolah, serta pemutar bel sekolah otomatis.

---

## Fitur Utama

| Kategori | Kemampuan Utama |
| :--- | :--- |
| **Layar Utama (10-Foot UI)** | Tata letak *Dark Glassmorphism* kontras tinggi yang responsif dari HP/Tablet *landscape* hingga Smart TV (720p, 1080p, 4K). |
| **Jam & Countdown WIB** | Jam digital besar dengan angka tabular (`tnum`), pemisahan detik, tanggal lengkap Bahasa Indonesia, *progress bar* sisa waktu sesi, dan kartu **Sesi Berikutnya**. |
| **Always-On & Alert Bel** | Layar tetap menyala (`FLAG_KEEP_SCREEN_ON`) selama KBM. Pop-up alert bel *fullscreen* tampil otomatis selama **12 detik** saat pergantian jam, istirahat, upacara, hingga waktu pulang. |
| **Jadwal Offline & CSV** | Berbasis Room SQLite (`jampel` & `jampel_detail`). Mendukung **Export Template CSV** dan **Import Jadwal `.csv`** via Storage Access Framework (SAF), termasuk baris `#info` untuk *running text*. |
| **Kustomisasi Tampilan** | Edit/reset **Logo**, **Nama & Alamat Sekolah**, serta **Slideshow Background** hingga 10 gambar (kompresi otomatis ke internal storage, durasi `5`–`120` detik, *overlay* `20%`–`95%`). |
| **Audio Bel Fleksibel** | Mendukung file audio bel kustom (`.mp3` / `.wav`) per sesi maupun bel default bawaan aplikasi, lengkap dengan tombol **Tes Bel**. |
| **Navigasi Dual Input** | Mendukung penuh remote Smart TV / remote Bluetooth (D-Pad & Enter dengan indikator fokus kuning emas `#FACC15`) sekaligus layar sentuh (*touchscreen*). |
| **Mode Home Launcher** | Dapat dijadikan *Home Launcher* utama perangkat agar langsung terbuka saat TV menyala, disertai tombol ganti/keluar launcher di halaman Pengaturan. |

---

## Tech Stack & Arsitektur

- **Bahasa & UI:** Kotlin, XML Layout dengan `ViewBinding`, Material Components.
- **Arsitektur & Asinkronus:** Kotlin Coroutines, `StateFlow`, AndroidX Lifecycle (`lifecycle-viewmodel-ktx`, `lifecycle-runtime-ktx`).
- **Database Lokal:** Room Database (`room-runtime`, `room-ktx`, `ksp`).
- **Media & Storage:** Coil (image loading), `MediaPlayer` & `AudioTrack` (audio bel & fallback nada dua-tone), Android Storage Access Framework (SAF), dan penyimpanan internal (`context.filesDir`).

<details>
<summary><strong>Lihat Struktur Direktori Sumber</strong></summary>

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

</details>

---

## Format CSV Jadwal (`template_jadwal.csv`)

Operator sekolah dapat mengisi jadwal menggunakan Microsoft Excel, LibreOffice Calc, atau editor teks dengan format CSV (mendukung pemisah koma `,` maupun titik koma `;`).

- **Baris pertama (opsional):** `#info,"<teks running text pengumuman sekolah>"`
- **Baris header wajib:** `hari,jam_mulai,jam_selesai,keterangan,kelas,mapel,guru`

| Kolom | Keterangan | Contoh |
| :--- | :--- | :--- |
| `hari` | Nama hari dalam Bahasa Indonesia (`Senin`–`Minggu`) | `Senin` |
| `jam_mulai` | Waktu mulai sesi format `HH:mm` | `07:45` |
| `jam_selesai` | Waktu selesai sesi format `HH:mm` | `08:30` |
| `keterangan` | Nama sesi (`Upacara Bendera`, `Jam Ke-1`, `Istirahat`, dll.) | `Jam Ke-1` |
| `kelas` | Nama kelas (isi `-` jika sesi non-KBM seperti Upacara/Istirahat) | `X RPL 1` |
| `mapel` | Nama mata pelajaran (isi `-` jika non-KBM) | `Pemrograman Dasar` |
| `guru` | Nama guru pengajar (isi `-` jika non-KBM) | `Budi Santoso` |

<details>
<summary><strong>Lihat Contoh Isi <code>template_jadwal.csv</code></strong></summary>

```csv
#info,"Berita Sekolah: Harap menjaga ketertiban, kebersihan, dan semangat belajar selama Kegiatan Belajar Mengajar berlangsung."
hari,jam_mulai,jam_selesai,keterangan,kelas,mapel,guru
Senin,07:00,07:45,Upacara Bendera,-,-,-
Senin,07:45,08:30,Jam Ke-1,X RPL 1,Pemrograman Dasar,Budi Santoso
Senin,07:45,08:30,Jam Ke-1,XI TKJ 1,Administrasi Sistem Jaringan,Siti Aminah
Senin,09:15,09:30,Istirahat,-,-,-
```

> Baris dengan kombinasi `hari`, `jam_mulai`, `jam_selesai`, dan `keterangan` yang sama otomatis digabung menjadi satu sesi utama dengan beberapa daftar kelas di dalamnya.

</details>

---

## Cara Build & Instalasi

### Prasyarat
- **Android Studio** (versi terbaru yang mendukung AGP & Kotlin sesuai `gradle/libs.versions.toml`)
- **JDK 17**
- **Android SDK** (Min SDK `24` / Android 7.0, Compile & Target SDK `35` / Android 15)

### 1. Build APK
Jalankan perintah Gradle dari root project (atau gunakan menu **Build > Build Bundle(s) / APK(s) > Build APK(s)** di Android Studio):
```powershell
.\gradlew.bat assembleDebug
```
Hasil build tersedia di `app/build/outputs/apk/debug/app-debug.apk`.

### 2. Instalasi ke Smart TV / Android TV Box

- **Via ADB Wireless (Jaringan Lokal):**
  1. Aktifkan **Developer Options** dan **USB/Network Debugging** pada Smart TV / Android TV Box.
  2. Hubungkan perangkat dan instal APK:
     ```powershell
     adb connect <IP_SMART_TV>:5555
     adb install -r app/build/outputs/apk/debug/app-debug.apk
     ```
- **Via Flashdisk:**
  1. Salin `app-debug.apk` ke flashdisk.
  2. Colokkan ke port USB Smart TV, buka File Manager di TV, lalu pilih **Install**.

### 3. Menjadikan Aplikasi sebagai Home Launcher
1. Tekan tombol **Home** pada remote TV setelah instalasi.
2. Pilih **Jam Sekolah** lalu pilih **Always (Selalu)** agar otomatis terbuka saat TV menyala.
3. Untuk keluar atau mengganti launcher, buka **Pengaturan** (ikon gerigi di pojok kanan atas) lalu pilih **Ganti / Keluar Launcher**.

---

## Daftar Dokumentasi Teknis

| Dokumen | Deskripsi |
| :--- | :--- |
| [`docs/PRD.md`](docs/PRD.md) | Spesifikasi kebutuhan produk dan fitur aplikasi. |
| [`docs/DESAIN.md`](docs/DESAIN.md) | Panduan desain UI/UX Smart TV (*10-Foot UI*, palet warna, tipografi, dan proporsi layar). |
| [`docs/DATABASE_SCHEMA.md`](docs/DATABASE_SCHEMA.md) | Kontrak struktur tabel Room/SQLite dan aturan parser CSV. |
| [`docs/TECH_STACK.md`](docs/TECH_STACK.md) | Daftar library, dependensi, dan batasan teknis build. |
| [`PROGRESS.md`](PROGRESS.md) | Catatan status dan riwayat tahapan pengembangan. |
