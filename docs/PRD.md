  # PRD — Product Requirements Document (Jam Sekolah)
  
  ## 1. Ringkasan Produk
  **Jam Sekolah** adalah aplikasi penampil jadwal pelajaran dan bel sekolah otomatis berbasis Android Smart TV / Android TV Box. Aplikasi berjalan 100% offline dengan navigasi penuh menggunakan remote TV (D-Pad).
         
  ## 2. Fitur Utama
  
  ### A. Layar Utama (Dashboard Display)
  - **Header (Top Bar):**
    - Logo sekolah (kustom atau default).
    - Nama sekolah dan alamat sekolah.
    - Tanggal hari ini (format Bahasa Indonesia, misal: *Senin, 10 Desember 2026*).
    - Tombol **Pengaturan** (dapat diakses dengan remote TV).
    - **Panel Kiri (Informasi Waktu & Sesi):**
      - Jam digital besar berformat `HH:mm:ss`.
      - Status sesi aktif saat ini (misal: *Jam Ke-1*, *Istirahat*, *Upacara*).
      - Countdown sisa waktu menuju pergantian sesi berikutnya.
      - Informasi sesi berikutnya (*Berikutnya: Jam Ke-2 (08:30)*).
    - **Panel Kanan (Tabel Jadwal Aktif):**
      - Menampilkan tabel jadwal aktif dengan kolom: `Kelas | Mata Pelajaran | Guru`.
      - Dilengkapi fitur **auto-scroll halus** jika daftar kelas melebihi tinggi layar.
      - Jika sesi aktif adalah *Istirahat*, *Upacara*, atau kegiatan non-KBM (tidak ada detail kelas), tampilkan banner khusus yang informatif.
    - **Footer (Bottom Bar):**
      - *Marquee Running Text* untuk pengumuman sekolah yang dapat diedit dari halaman Pengaturan.
    - **Custom Background & Overlay:**
      - Mendukung gambar latar belakang kustom yang dilapisi *dark overlay* dengan tingkat transparansi (opacity) yang dapat diatur agar teks tetap terbaca jelas.
  
  ### B. Sistem Bel Otomatis
  - Bel berbunyi tepat pada detik `00` saat waktu sistem cocok dengan `jam_mulai` pada hari berjalan.
    - Mendukung suara bel default bawaan aplikasi maupun file audio kustom (MP3/WAV) per sesi.
    - Menampilkan **pop-up notifikasi pergantian jam** di tengah layar selama **12 detik** saat bel berbunyi.
  
  ### C. Admin Panel / Halaman Pengaturan
  - **Import Jadwal CSV:** Memilih file `.csv` dari penyimpanan lokal/flashdisk untuk memperbarui database jadwal.
    - **Export Template CSV:** Menyimpan file `template_jadwal.csv` siap isi ke penyimpanan agar mudah diedit di komputer.
    - **Kustomisasi Tampilan:** Mengganti gambar background kustom dan mengatur opacity *dark overlay*.
    - **Pengaturan Suara Bel:** Mengatur file audio bel per sesi dan menyediakan tombol **Tes Bel**.
    - **Profil Sekolah & Running Text:** Mengedit nama sekolah, alamat, logo sekolah, dan teks pengumuman (*running text*).
