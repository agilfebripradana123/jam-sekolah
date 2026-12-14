# PROGRESS.md — Status Pengembangan Jam Sekolah

Status Saat Ini: **[Tahap 6: Implementasi Halaman Pengaturan Lengkap]**

## Checklist Pengembangan Bertahap

- [x] **Tahap 1:** Pembuatan struktur dokumentasi patokan (`AGENTS.md`, `PROGRESS.md`, `docs/PRD.md`, `docs/DESAIN.md`, `docs/DATABASE_SCHEMA.md`, `docs/TECH_STACK.md`, dan `app/src/main/assets/template_jadwal.csv`)
- [x] **Tahap 2:** Setup Gradle dependencies (`docs/TECH_STACK.md`) & konfigurasi `AndroidManifest.xml` Smart TV (Landscape, Leanback banner/launcher)
- [x] **Tahap 3:** Layer Database Room (`JampelEntity`, `JampelDetailEntity`, `JampelDao`, `AppDatabase`)

### File yang Dibuat pada Tahap 2:
- `gradle/libs.versions.toml`, `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, `app/build.gradle.kts`
- `app/src/main/AndroidManifest.xml`, `app/src/main/res/values/styles.xml`, `app/src/main/java/com/diengcyber/jamsekolah/MainActivity.kt`
- `app/src/main/java/com/diengcyber/jamsekolah/data/db/entity/JampelEntity.kt`
- `app/src/main/java/com/diengcyber/jamsekolah/data/db/entity/JampelDetailEntity.kt`
- `app/src/main/java/com/diengcyber/jamsekolah/data/db/model/JampelWithDetails.kt`
- `app/src/main/java/com/diengcyber/jamsekolah/data/db/dao/JampelDao.kt`
- `app/src/main/java/com/diengcyber/jamsekolah/data/db/AppDatabase.kt`
- [x] **Tahap 4:** Parser CSV Import/Export Jadwal & manajemen file internal (gambar background & audio bel)
- [x] **Tahap 4:** Mesin waktu real-time & pemutar audio bel otomatis (`BellAudioPlayer`, `TimeHelper`, `ScheduleEngine`)

### File yang Dibuat pada Tahap 4:
- `app/src/main/java/com/diengcyber/jamsekolah/service/BellAudioPlayer.kt`
- `app/src/main/java/com/diengcyber/jamsekolah/utils/TimeHelper.kt`
- `app/src/main/java/com/diengcyber/jamsekolah/service/ScheduleEngine.kt`

Catatan teknis: `BellAudioPlayer` memakai file audio internal bila valid, lalu fallback ke nada dua-tone `AudioTrack`. `ScheduleEngine` memakai `StateFlow`, evaluasi tiap detik, anti-double trigger, toleransi detik `00..02`, dan banner bel 12 detik.

### File yang Dibuat/Diubah pada Tahap 3 (Parser CSV & File Manager):
- `app/src/main/java/com/diengcyber/jamsekolah/data/prefs/SettingsManager.kt`
- `app/src/main/java/com/diengcyber/jamsekolah/utils/InternalStorageHelper.kt`
- `app/src/main/java/com/diengcyber/jamsekolah/data/parser/CsvScheduleParser.kt` (mendukung delimiter `,` dan `;` serta grouping parent-child)
- `app/src/main/java/com/diengcyber/jamsekolah/data/db/dao/JampelDao.kt` (ditambah `countJampel()`)
- `app/src/main/java/com/diengcyber/jamsekolah/MainActivity.kt` (integrasi `seedFromAssetsIfEmpty`)
- [ ] **Tahap 5:** Mesin waktu real-time & pemutar audio bel otomatis (`BellScheduler`)
- [x] **Tahap 5:** UI Layar Utama Smart TV (Jam digital besar, countdown sesi, tabel jadwal aktif dengan auto-scroll, custom background + dark overlay, running text, banner pop-up pergantian jam)

### File yang Dibuat/Diubah pada Tahap 5 (UI Layar Utama Smart TV):
- `app/src/main/res/values/colors.xml`
- `app/src/main/res/values/styles.xml`
- `app/src/main/res/drawable/bg_tv_card.xml`
- `app/src/main/res/drawable/selector_tv_button.xml`
- `app/src/main/res/drawable/ic_school_default.xml`
- `app/src/main/res/layout/item_jadwal_detail.xml`
- `app/src/main/res/layout/activity_main.xml`
- `app/src/main/java/com/diengcyber/jamsekolah/ui/adapter/JadwalDetailAdapter.kt`
- `app/src/main/java/com/diengcyber/jamsekolah/ui/settings/SettingsActivity.kt` (stub navigasi)

### Penyesuaian Home Launcher (HP/Tablet & Smart TV):
- `app/src/main/AndroidManifest.xml`: `MainActivity` ditambahkan `android:launchMode="singleTask"` serta kategori `HOME` dan `DEFAULT` pada intent-filter utama.
- `app/src/main/res/layout/activity_settings.xml` & `SettingsActivity.kt`: ditambahkan tombol `btnGantiLauncher` (`Settings.ACTION_HOME_SETTINGS`).
- **Layout Responsif Multi-Layar & Dual Input:** Ditambahkan `res/values/dimens.xml` & `res/values-sw600dp/dimens.xml` untuk HP landscape, tablet, dan Smart TV, serta `isFocusableInTouchMode = true` pada `MainActivity.onResume()` untuk dukungan remote Bluetooth.
- `app/src/main/java/com/diengcyber/jamsekolah/MainActivity.kt`
- `app/src/main/AndroidManifest.xml` (pendaftaran `SettingsActivity`)
- [x] **Tahap 6:** Halaman Pengaturan (Upload jadwal CSV, export template CSV, ganti gambar background & opacity, atur suara bel per sesi + tombol tes bel, edit nama/logo sekolah & running text)

- `app/src/main/java/com/diengcyber/jamsekolah/ui/settings/SettingsActivity.kt`

### Pembaruan UI & Asset Default (Tahap 6 Lanjutan):
- `app/src/main/res/drawable/ic_settings.xml` (ikon gerigi Material Design 24dp)
- `app/src/main/res/drawable/ic_settings_gear.xml` (ikon gerigi pengaturan putih `#F8FAFC`)
- `app/src/main/res/layout/activity_main.xml` (ubah `btnPengaturan` menjadi `MaterialButton` dengan `app:icon` dan `app:backgroundTint="@null"`)
- `app/src/main/res/layout/activity_main.xml` (ubah `btnPengaturan` menjadi `ImageButton` ikon gerigi `44dp x 44dp` & hapus duplikat atribut XML)
- `app/src/main/java/com/diengcyber/jamsekolah/MainActivity.kt` (fallback default `R.drawable.bg` dan `R.drawable.logo`)
- `app/src/main/res/layout/activity_settings.xml` & `app/src/main/java/com/diengcyber/jamsekolah/ui/settings/SettingsActivity.kt` (preview + tombol pilih & reset background/logo default `R.drawable.bg` & `R.drawable.logo`)

### Pembaruan Desain Glassmorphism:
- Palet warna Deep Navy, Sky Blue, Emerald, Warm Amber, dan Crisp White diperbarui di `res/values/colors.xml`.
- Panel glass radius `20dp` dan tombol fokus D-Pad Sky Blue radius `12dp` diperbarui di `bg_tv_card.xml` dan `selector_tv_button.xml`.
- Dashboard memakai split `38% : 62%`, jam `76sp`, status Emerald, ticker `INFO SEKOLAH`, dan header `GURU PENGAJAR`.
- Default opacity background overlay diubah menjadi `60%` (rentang `20%`–`95%`) di `SettingsManager.kt` & `SettingsActivity.kt`.
- Pop-up alert bel (`layoutBannerBel`) diperbesar fullscreen/topmost (`elevation="24dp"`, `translationZ="24dp"`, `bringToFront()`, animasi scale/fade `250ms`, border `#FACC15` `4dp`).
- Penyatuan sistem warna terpusat di `res/values/colors.xml`, `bg_tv_card.xml` (`16dp`), `selector_tv_button.xml`, penghapusan duplikasi status KBM di panel kiri (`STANDBY` / countdown), serta ticker footer `INFO` dengan `bg_info_pill.xml`.
- Jam digital disempurnakan: `HH:mm` dan `:ss` terpisah, angka tabular `tnum`, label `WIB`, serta tanggal lengkap Bahasa Indonesia di bawah blok jam.
- Tata letak layar utama disempurnakan: tanggal header dihapus, ukuran jam digital diperbesar responsif (`56sp` HP / `104sp` TV dengan `autoSize`), dan kartu `SESI BERIKUTNYA` didorong ke bagian bawah panel kiri.
- Countdown panel kiri memakai progress bar sisa waktu; tipografi layar utama diperbesar agar lebih terbaca.
- Parser & template CSV mendukung baris opsional `#info,"..."` untuk memperbarui berita ticker `INFO` saat import/export tanpa mengubah kolom inti jadwal, serta posisi blok jam/tanggal/sisa dan `SESI BERIKUTNYA` diseimbangkan di panel kiri.
- Footer layar utama hanya menampilkan *running text* tanpa kapsul label `INFO`, dan form input *running text* di Pengaturan dihapus karena dikelola melalui baris `#info` pada CSV.
- Slideshow background otomatis mendukung hingga 10 gambar (default `bg`–`bg9` atau multi-pilih custom internal storage) dengan transisi fade (`800ms`) dan pengaturan durasi ganti (`5`–`120` detik).
- Pop-up alert bel diperbesar tanpa tombol tutup, ditambah pemicu bel & pop-up otomatis untuk waktu pulang saat sesi terakhir selesai.
- Manajemen gambar background ditingkatkan: thumbnail strip di Pengaturan dengan hapus per gambar, kompresi otomatis maks `1920x1080` JPEG 85% saat upload, serta optimasi aset bawaan (`bg`–`bg5` & `logo.png`) ke `res/drawable-nodpi/`.
- Audio bel default sekarang memutar `res/raw/bell.mpeg` melalui `BellAudioPlayer` (dengan fallback nada dua-tone `AudioTrack`).
- Tombol sementara `SET JAM` dan `TEST BEL` dihapus dari layar utama; bel otomatis dan pop-up jadwal tetap aktif.
