package com.diengcyber.jamsekolah.utils

import java.util.Calendar
import java.util.Locale

object TimeHelper {

    private val BULAN_INDONESIA = arrayOf(
        "JANUARI", "FEBRUARI", "MARET", "APRIL", "MEI", "JUNI",
        "JULI", "AGUSTUS", "SEPTEMBER", "OKTOBER", "NOVEMBER", "DESEMBER"
    )

    fun getHariIndonesia(calendar: Calendar): String {
        return when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Senin"
            Calendar.TUESDAY -> "Selasa"
            Calendar.WEDNESDAY -> "Rabu"
            Calendar.THURSDAY -> "Kamis"
            Calendar.FRIDAY -> "Jumat"
            Calendar.SATURDAY -> "Sabtu"
            Calendar.SUNDAY -> "Minggu"
            else -> "Senin"
        }
    }

    fun formatTanggalLengkap(calendar: Calendar): String {
        val hari = getHariIndonesia(calendar).uppercase(Locale.ROOT)
        val tanggal = calendar.get(Calendar.DAY_OF_MONTH)
        val bulan = BULAN_INDONESIA[calendar.get(Calendar.MONTH)]
        val tahun = calendar.get(Calendar.YEAR)
        return "$hari, $tanggal $bulan $tahun"
    }

    fun formatJamDigital(calendar: Calendar): String {
        val jam = calendar.get(Calendar.HOUR_OF_DAY)
        val menit = calendar.get(Calendar.MINUTE)
        val detik = calendar.get(Calendar.SECOND)
        return String.format(Locale.ROOT, "%02d:%02d:%02d", jam, menit, detik)
    }

    fun parseTimeToSeconds(hhmm: String): Int? {
        val parts = hhmm.trim().split(":")
        if (parts.size < 2) return null
        val jam = parts[0].toIntOrNull() ?: return null
        val menit = parts[1].toIntOrNull() ?: return null
        if (jam !in 0..23 || menit !in 0..59) return null
        return jam * 3600 + menit * 60
    }

    fun getCurrentSecondsOfDay(calendar: Calendar): Int {
        return calendar.get(Calendar.HOUR_OF_DAY) * 3600 +
            calendar.get(Calendar.MINUTE) * 60 +
            calendar.get(Calendar.SECOND)
    }

    fun formatCountdown(totalSeconds: Int): String {
        val safeSeconds = totalSeconds.coerceAtLeast(0)
        val jam = safeSeconds / 3600
        val menit = (safeSeconds % 3600) / 60
        val detik = safeSeconds % 60
        return if (jam > 0) {
            String.format(Locale.ROOT, "%02d:%02d:%02d", jam, menit, detik)
        } else {
            String.format(Locale.ROOT, "%02d:%02d", menit, detik)
        }
    }
}
