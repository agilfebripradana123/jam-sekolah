package com.diengcyber.jamsekolah.service

import com.diengcyber.jamsekolah.data.db.dao.JampelDao
import com.diengcyber.jamsekolah.data.db.entity.JampelEntity
import com.diengcyber.jamsekolah.data.db.model.JampelWithDetails
import com.diengcyber.jamsekolah.utils.TimeHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

data class ScheduleUiState(
    val jamDigital: String = "00:00:00",
    val tanggalLengkap: String = "",
    val hariIni: String = "Senin",
    val sesiAktif: JampelWithDetails? = null,
    val sesiBerikutnya: JampelEntity? = null,
    val sisaWaktuFormatted: String = "00:00",
    val sisaProgress: Int = 0,
    val statusKeterangan: String = "MEMUAT JADWAL...",
    val bannerBelAktif: JampelEntity? = null
)

class ScheduleEngine(
    private val dao: JampelDao,
    private val bellAudioPlayer: BellAudioPlayer
) {
    private val _uiState = MutableStateFlow(ScheduleUiState())
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    private var tickerJob: Job? = null
    private var observerJob: Job? = null
    private var currentDayObserved: String? = null
    private var todaySchedules: List<JampelWithDetails> = emptyList()

    private var lastTriggeredKey: String? = null
    private var bannerHideAtMillis: Long = 0L
    private var activeBannerEntity: JampelEntity? = null
    @Volatile
    private var testTimeOffsetMillis: Long = 0L

    fun setTestTimeOffset(offsetMillis: Long) {
        testTimeOffsetMillis = offsetMillis
        lastTriggeredKey = null
        activeBannerEntity = null
    }

    fun getTestTimeOffset(): Long = testTimeOffsetMillis

    fun start(scope: CoroutineScope) {
        stop()
        tickerJob = scope.launch {
            while (isActive) {
                val now = Calendar.getInstance().apply {
                    timeInMillis = System.currentTimeMillis() + testTimeOffsetMillis
                }
                val hariIni = TimeHelper.getHariIndonesia(now)

                if (hariIni != currentDayObserved) {
                    currentDayObserved = hariIni
                    observeDaySchedules(scope, hariIni)
                }

                evaluateTick(now, hariIni)

                val delayMs = 1000L - (System.currentTimeMillis() % 1000L)
                delay(delayMs.coerceAtLeast(50L))
            }
        }
    }

    fun stop() {
        tickerJob?.cancel()
        tickerJob = null
        observerJob?.cancel()
        observerJob = null
        bellAudioPlayer.stop()
    }

    private fun observeDaySchedules(scope: CoroutineScope, hari: String) {
        observerJob?.cancel()
        observerJob = scope.launch {
            dao.observeByHari(hari).collect { list ->
                todaySchedules = list
            }
        }
    }

    private fun evaluateTick(now: Calendar, hariIni: String) {
        val currentSec = TimeHelper.getCurrentSecondsOfDay(now)
        val nowMillis = System.currentTimeMillis() + testTimeOffsetMillis

        var sesiAktif: JampelWithDetails? = null
        var sesiBerikutnya: JampelEntity? = null

        for (item in todaySchedules) {
            val startSec = TimeHelper.parseTimeToSeconds(item.jampel.jamMulai) ?: continue
            val endSec = TimeHelper.parseTimeToSeconds(item.jampel.jamSelesai) ?: continue

            if (currentSec in startSec until endSec) {
                sesiAktif = item
            } else if (startSec > currentSec && sesiBerikutnya == null) {
                sesiBerikutnya = item.jampel
            }

            // Trigger bel tepat pada detik 00..02 saat jam_mulai tercapai
            if (currentSec in startSec..(startSec + 2)) {
                val triggerKey = "${hariIni}_${item.jampel.id}_${item.jampel.jamMulai}"
                if (triggerKey != lastTriggeredKey) {
                    lastTriggeredKey = triggerKey
                    bellAudioPlayer.playBell(item.jampel.audioUri)
                    activeBannerEntity = item.jampel
                    bannerHideAtMillis = nowMillis + BANNER_DURATION_MS
                }
            }
        }

        // Trigger bel & pop-up pulang saat sesi terakhir hari ini selesai
        val lastSession = todaySchedules.maxByOrNull {
            TimeHelper.parseTimeToSeconds(it.jampel.jamSelesai) ?: -1
        }
        val lastEndSec = lastSession?.let { TimeHelper.parseTimeToSeconds(it.jampel.jamSelesai) }
        if (lastSession != null && lastEndSec != null && currentSec in lastEndSec..(lastEndSec + 2)) {
            val hasSessionStartingAtEnd = todaySchedules.any {
                TimeHelper.parseTimeToSeconds(it.jampel.jamMulai) == lastEndSec
            }
            if (!hasSessionStartingAtEnd) {
                val pulangKey = "${hariIni}_PULANG_${lastSession.jampel.jamSelesai}"
                if (pulangKey != lastTriggeredKey) {
                    lastTriggeredKey = pulangKey
                    bellAudioPlayer.playBell(null)
                    activeBannerEntity = JampelEntity(
                        id = -1,
                        hari = hariIni,
                        jamMulai = lastSession.jampel.jamSelesai,
                        jamSelesai = lastSession.jampel.jamSelesai,
                        keterangan = "WAKTU PULANG / KBM SELESAI"
                    )
                    bannerHideAtMillis = nowMillis + BANNER_DURATION_MS
                }
            }
        }

        if (activeBannerEntity != null && nowMillis >= bannerHideAtMillis) {
            activeBannerEntity = null
        }

        val sisaWaktuFormatted: String
        val sisaProgress: Int
        val statusKeterangan: String

        if (sesiAktif != null) {
            val startSec = TimeHelper.parseTimeToSeconds(sesiAktif.jampel.jamMulai) ?: currentSec
            val endSec = TimeHelper.parseTimeToSeconds(sesiAktif.jampel.jamSelesai) ?: currentSec
            val total = (endSec - startSec).coerceAtLeast(1)
            val remaining = (endSec - currentSec).coerceAtLeast(0)
            sisaProgress = ((remaining * 100) / total).coerceIn(0, 100)
            sisaWaktuFormatted = TimeHelper.formatCountdown(remaining)
            statusKeterangan = "SEDANG BERLANGSUNG: ${sesiAktif.jampel.keterangan.uppercase(Locale.ROOT)}"
        } else if (sesiBerikutnya != null) {
            val nextStartSec = TimeHelper.parseTimeToSeconds(sesiBerikutnya.jamMulai) ?: currentSec
            val prevEndSec = todaySchedules
                .mapNotNull { TimeHelper.parseTimeToSeconds(it.jampel.jamSelesai) }
                .filter { it <= currentSec }
                .maxOrNull() ?: (nextStartSec - 3600)
            val total = (nextStartSec - prevEndSec).coerceAtLeast(1)
            val remaining = (nextStartSec - currentSec).coerceAtLeast(0)
            sisaProgress = ((remaining * 100) / total).coerceIn(0, 100)
            sisaWaktuFormatted = TimeHelper.formatCountdown(remaining)
            statusKeterangan = "MENUNGGU ${sesiBerikutnya.keterangan.uppercase(Locale.ROOT)}"
        } else {
            sisaProgress = 0
            sisaWaktuFormatted = "00:00"
            statusKeterangan = if (todaySchedules.isEmpty()) {
                "TIDAK ADA JADWAL HARI INI"
            } else {
                "KBM HARI INI TELAH SELESAI"
            }
        }

        _uiState.value = ScheduleUiState(
            jamDigital = TimeHelper.formatJamDigital(now),
            tanggalLengkap = TimeHelper.formatTanggalLengkap(now),
            hariIni = hariIni,
            sesiAktif = sesiAktif,
            sesiBerikutnya = sesiBerikutnya,
            sisaWaktuFormatted = sisaWaktuFormatted,
            sisaProgress = sisaProgress,
            statusKeterangan = statusKeterangan,
            bannerBelAktif = activeBannerEntity
        )
    }

    companion object {
        private const val BANNER_DURATION_MS = 12_000L
    }
}
