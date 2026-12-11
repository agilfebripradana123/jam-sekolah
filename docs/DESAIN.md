# DESAIN.md — Panduan Desain UI/UX Smart TV (10-Foot UI)

## 1. Prinsip Tata Letak TV
- **Orientasi Wajib:** `landscape` (rasio 16:9).
- **Safe Margin (Overscan Protection):** Berikan margin tepi layar sebesar `24dp` hingga `32dp` pada seluruh sisi agar konten tidak terpotong oleh bezel TV.
- **Navigasi Remote (D-Pad):** Semua elemen interaktif wajib memiliki `focusable="true"` dan state visual sorotan yang jelas saat mendapat fokus.

## 2. Skema Warna (*Dark Glassmorphism* Kontras Tinggi)
Dirancang agar background kustom tetap estetik namun teks tetap tajam dibaca dari jarak 3–5 meter:
- **Overlay Background:** `#CC0F172A` (default opacity `60%`, dapat disesuaikan `20%`–`95%`)
- **Card / Panel:** `#B31E293B` dengan border `#33FFFFFF`
- **Aksen Utama (Jam & Sorotan Remote):** `#FACC15` (Amber / Kuning Emas)
- **Aksen Sekunder:** `#38BDF8` (Sky Blue)
- **Teks Utama:** `#F8FAFC` (Slate 50)
- **Teks Sekunder:** `#94A3B8` (Slate 400)

## 3. Tipografi TV
- **Jam Utama:** `124sp` TV / `68sp` HP, Bold dengan `fontFeatureSettings="tnum"` dan auto-size responsif; `HH:mm` berwarna emas, `:ss` dan label `WIB` dipisah secara visual, tanggal lengkap Bahasa Indonesia tampil di bawah dengan teks putih tebal. Tanggal dihapus dari header.
- Seluruh teks layar utama diperbesar responsif agar terbaca dari jarak jauh. Countdown memakai progress bar horizontal dan teks sisa waktu.
- **Judul Sesi:** `28sp`, Bold.
- **Nama Sekolah:** `22sp`, Bold.
- **Tabel Jadwal:** `18sp` – `20sp` (header dan isi tabel).
- **Running Text:** `18sp`.

## 4. Proporsi Layar
- **Top Bar (Header):** `12%` tinggi layar.
- **Main Content:** `80%` tinggi layar, dibagi menjadi:
  - **Panel Kiri (Jam & Countdown):** `35%` lebar konten.
  - **Panel Kanan (Tabel Jadwal Aktif):** `65%` lebar konten.
- **Bottom Bar (Running Text):** `8%` tinggi layar.

## 5. Dukungan Multi-Layar & Dual Input (Touch + Remote Bluetooth)
- Layout responsif menggunakan `values/dimens.xml` (HP/tablet kecil landscape) dan `values-sw600dp/dimens.xml` (Tablet besar & Smart TV).
- Mendukung mode Home Launcher (`HOME` + `DEFAULT`) serta dual input sentuhan layar (`clickable="true"`) dan navigasi D-Pad remote Bluetooth (`focusable="true"` + `isFocusableInTouchMode = true`).
- Pop-up alert bel (`layoutBannerBel`) tampil besar fullscreen/topmost (`width=90%`, `height=78%`, `elevation="24dp"`, `translationZ="24dp"`, `bringToFront()`) tanpa tombol dengan backdrop `#CC020617`, border `#FACC15` `4dp`, dan animasi masuk `250ms` (termasuk notifikasi otomatis saat waktu pulang).
- Penyatuan token warna di `res/values/colors.xml` (`bg_overlay_base`, `surface_card`, `surface_card_elevated`, `border_subtle`, `accent_primary`, `accent_secondary`, `text_primary`, `text_secondary`, `btn_primary`, `btn_danger`) dengan `cornerRadius="16dp"` seragam pada `bg_tv_card.xml`.
- Panel kiri hanya menampilkan status singkat (`STANDBY` / nama sesi) & countdown, dengan blok `SESI BERIKUTNYA` menempel di bagian bawah kartu, sedangkan status lengkap (`KBM HARI INI TELAH SELESAI`, dll.) hanya tampil di panel kanan; footer langsung menampilkan teks berjalan (*running text*) tanpa label `INFO`.
