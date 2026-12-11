# DATABASE_SCHEMA.md — Kontrak Struktur Database & Format CSV

## 1. Struktur Tabel Room / SQLite

### Tabel `jampel`
Menyimpan daftar sesi waktu pelajaran per hari.
| Kolom | Tipe | Keterangan |
| :--- | :--- | :--- |
| `id` | `INTEGER` | Primary Key, `AutoIncrement` |
| `hari` | `TEXT` | Nama hari: `Senin`, `Selasa`, `Rabu`, `Kamis`, `Jumat`, `Sabtu`, `Minggu` |
| `jam_mulai` | `TEXT` | Format `HH:mm` (contoh: `07:00`) |
| `jam_selesai` | `TEXT` | Format `HH:mm` (contoh: `07:45`) |
| `keterangan` | `TEXT` | Nama sesi (contoh: `Upacara`, `Jam Ke-1`, `Istirahat`) |
| `audio_uri` | `TEXT` (nullable) | Path internal file audio bel kustom (opsional) |

### Tabel `jampel_detail`
Menyimpan detail kelas, mata pelajaran, dan guru yang berelasi dengan sesi `jampel`.
| Kolom | Tipe | Keterangan |
| :--- | :--- | :--- |
| `id` | `INTEGER` | Primary Key, `AutoIncrement` |
| `id_jampel` | `INTEGER` | Foreign Key ke `jampel.id` (`ON DELETE CASCADE`) |
| `mapel` | `TEXT` | Nama mata pelajaran |
| `guru` | `TEXT` | Nama guru pengajar |
| `kelas` | `TEXT` | Nama kelas (contoh: `X RPL 1`) |

## 2. Spesifikasi Format CSV Gabungan (Import/Export)
File CSV dapat diawali baris opsional `#info,"<teks berita ticker INFO>"` sebelum header jadwal. Header jadwal wajib menggunakan format berikut:
```csv
#info,"Berita sekolah..."
hari,jam_mulai,jam_selesai,keterangan,kelas,mapel,guru
```

### Aturan Grouping Parser CSV
1. Baris dengan kombinasi `hari + jam_mulai + jam_selesai + keterangan` yang sama digabung ke dalam **1 parent record** di tabel `jampel`.
2. Jika kolom `kelas` atau `mapel` bernilai bukan `-` dan tidak kosong, data tersebut dimasukkan sebagai **child record** ke tabel `jampel_detail` dengan `id_jampel` mengacu pada parent-nya.
3. Jika kolom `kelas` dan `mapel` bernilai `-` atau kosong (misal untuk sesi *Upacara* atau *Istirahat*), hanya parent `jampel` yang dibuat tanpa record `jampel_detail`.
