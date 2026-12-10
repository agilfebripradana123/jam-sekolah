package com.diengcyber.jamsekolah.data.prefs

import android.content.Context
import android.content.SharedPreferences

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var namaSekolah: String
        get() = prefs.getString(KEY_NAMA_SEKOLAH, DEFAULT_NAMA_SEKOLAH) ?: DEFAULT_NAMA_SEKOLAH
        set(value) = prefs.edit().putString(KEY_NAMA_SEKOLAH, value).apply()

    var alamatSekolah: String
        get() = prefs.getString(KEY_ALAMAT_SEKOLAH, DEFAULT_ALAMAT_SEKOLAH) ?: DEFAULT_ALAMAT_SEKOLAH
        set(value) = prefs.edit().putString(KEY_ALAMAT_SEKOLAH, value).apply()

    var runningText: String
        get() = prefs.getString(KEY_RUNNING_TEXT, DEFAULT_RUNNING_TEXT) ?: DEFAULT_RUNNING_TEXT
        set(value) = prefs.edit().putString(KEY_RUNNING_TEXT, value).apply()

    var logoUri: String?
        get() = prefs.getString(KEY_LOGO_URI, null)
        set(value) = prefs.edit().putString(KEY_LOGO_URI, value).apply()

    var backgroundUri: String?
        get() = prefs.getString(KEY_BACKGROUND_URI, null)
        set(value) = prefs.edit().putString(KEY_BACKGROUND_URI, value).apply()

    var overlayOpacity: Int
        get() = prefs.getInt(KEY_OVERLAY_OPACITY, DEFAULT_OVERLAY_OPACITY).coerceIn(20, 95)
        set(value) = prefs.edit().putInt(KEY_OVERLAY_OPACITY, value.coerceIn(20, 95)).apply()

    companion object {
        private const val PREFS_NAME = "jam_sekolah_prefs"
        private const val KEY_NAMA_SEKOLAH = "nama_sekolah"
        private const val KEY_ALAMAT_SEKOLAH = "alamat_sekolah"
        private const val KEY_RUNNING_TEXT = "running_text"
        private const val KEY_LOGO_URI = "logo_uri"
        private const val KEY_BACKGROUND_URI = "background_uri"
        private const val KEY_OVERLAY_OPACITY = "overlay_opacity"

        private const val DEFAULT_NAMA_SEKOLAH = "SMK NEGERI 1 WONOSOBO"
        private const val DEFAULT_ALAMAT_SEKOLAH = "Jl. Raya Kalikajar, Wonosobo, Jawa Tengah"
        private const val DEFAULT_RUNNING_TEXT =
            "Selamat datang di Sekolah | Harap menjaga ketertiban dan kebersihan selama Kegiatan Belajar Mengajar berlangsung."
        private const val DEFAULT_OVERLAY_OPACITY = 60
    }
}
