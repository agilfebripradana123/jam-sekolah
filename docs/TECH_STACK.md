# TECH_STACK.md — Daftar Library & Aturan Teknis

## 1. Bahasa & Arsitektur Inti
- **Bahasa Pemrograman:** Kotlin
- **UI Toolkit:** XML Layout dengan `ViewBinding`
- **Asinkronus:** Kotlin Coroutines (`kotlinx-coroutines-android`)
- **Arsitektur:** AndroidX Core KTX, AppCompat, Material Components, RecyclerView, Lifecycle (`lifecycle-viewmodel-ktx`, `lifecycle-runtime-ktx`)

## 2. Database Lokal
- **Room Database:**
  - `androidx.room:room-runtime`
  - `androidx.room:room-ktx`
  - Compiler menggunakan `ksp` (atau `kapt` jika KSP belum dikonfigurasi)

## 3. Pembacaan & Penulisan CSV
- Gunakan **parser Kotlin ringan** atau **OpenCSV** untuk membaca dan menulis file `.csv`.
- **Dilarang** menggunakan Apache POI atau library office berat lainnya karena rawan konflik method dan memberatkan build/performa di Android TV.

## 4. Image Loading
- Gunakan **Coil** atau **Glide** untuk memuat gambar background kustom beresolusi tinggi secara efisien dan mencegah `OutOfMemoryError`.

## 5. Audio
- Gunakan `android.media.MediaPlayer` bawaan Android untuk memutar file audio bel (default raw resource maupun file MP3/WAV dari internal storage `context.filesDir`).
