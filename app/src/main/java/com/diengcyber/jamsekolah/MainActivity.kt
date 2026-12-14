package com.diengcyber.jamsekolah

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Toast
import java.util.Calendar
import android.view.View
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.diengcyber.jamsekolah.data.db.AppDatabase
import com.diengcyber.jamsekolah.data.parser.CsvScheduleParser
import com.diengcyber.jamsekolah.data.prefs.SettingsManager
import com.diengcyber.jamsekolah.databinding.ActivityMainBinding
import com.diengcyber.jamsekolah.service.BellAudioPlayer
import com.diengcyber.jamsekolah.service.ScheduleEngine
import com.diengcyber.jamsekolah.service.ScheduleUiState
import com.diengcyber.jamsekolah.ui.adapter.JadwalDetailAdapter
import com.diengcyber.jamsekolah.ui.settings.SettingsActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var settingsManager: SettingsManager
    private lateinit var scheduleEngine: ScheduleEngine
    private lateinit var bellAudioPlayer: BellAudioPlayer
    private val jadwalAdapter = JadwalDetailAdapter()
    private var autoScrollJob: Job? = null
    private var testBannerJob: Job? = null
    private var backgroundJob: Job? = null
    private var currentBgIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        enableImmersiveFullscreen()

        settingsManager = SettingsManager(this)
        bellAudioPlayer = BellAudioPlayer(this)
        val dao = AppDatabase.getInstance(this).jampelDao()
        scheduleEngine = ScheduleEngine(dao, bellAudioPlayer)

        binding.rvJadwalDetail.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = jadwalAdapter
        }

        val dismissBanner = {
            testBannerJob?.cancel()
            binding.layoutBannerBel.visibility = View.GONE
        }
        binding.layoutBannerBel.setOnClickListener { dismissBanner() }

        binding.btnTestJam.setOnClickListener {
            showTestJamDialog()
        }

        binding.btnTestBel.setOnClickListener {
            bellAudioPlayer.testBell(null)
            testBannerJob?.cancel()
            testBannerJob = lifecycleScope.launch {
                binding.layoutBannerBel.visibility = View.VISIBLE
                binding.layoutBannerBel.bringToFront()
                binding.layoutBannerBel.alpha = 0f
                binding.layoutBannerBel.scaleX = 0.94f
                binding.layoutBannerBel.scaleY = 0.94f
                binding.layoutBannerBel.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(250L)
                    .start()
                binding.tvBannerSesi.text = "TES POP-UP & BEL"
                binding.tvBannerJam.text = "Simulasi Notifikasi Bel"
                delay(10_000L)
                binding.layoutBannerBel.visibility = View.GONE
            }
        }

        binding.btnPengaturan.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        binding.btnPengaturan.requestFocus()

        lifecycleScope.launch {
            val seededInfo = CsvScheduleParser.seedFromAssetsIfEmpty(this@MainActivity, dao)
            if (!seededInfo.isNullOrBlank()) {
                settingsManager.runningText = seededInfo
                binding.tvRunningText.text = seededInfo
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                scheduleEngine.start(this)
                scheduleEngine.uiState.collect { state ->
                    renderUiState(state)
                }
            }
        }

        startAutoScroll()
    }

    override fun onResume() {
        super.onResume()
        enableImmersiveFullscreen()
        loadSettings()
        binding.btnPengaturan.isFocusableInTouchMode = true
        binding.btnPengaturan.requestFocus()
    }

    override fun onPause() {
        backgroundJob?.cancel()
        super.onPause()
    }

    override fun onDestroy() {
        autoScrollJob?.cancel()
        testBannerJob?.cancel()
        backgroundJob?.cancel()
        scheduleEngine.stop()
        super.onDestroy()
    }

    private fun enableImmersiveFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, binding.root).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    private fun showTestJamDialog() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 8, 32, 0)
        }
        val hari = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
            )
            isFocusable = true
        }
        val jam = EditText(this).apply {
            hint = "Jam (HH)"
            inputType = 2
            isFocusable = true
        }
        val menit = EditText(this).apply {
            hint = "Menit (mm)"
            inputType = 2
            isFocusable = true
        }
        container.addView(hari)
        container.addView(jam)
        container.addView(menit)
        val dialog = AlertDialog.Builder(this)
            .setTitle("SIMULASI JAM TESTING")
            .setView(container)
            .setPositiveButton("TERAPKAN", null)
            .setNeutralButton("RESET REAL-TIME") { _, _ ->
                scheduleEngine.setTestTimeOffset(0L)
                binding.tvModeTestJam.visibility = View.GONE
            }
            .setNegativeButton("BATAL", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val hour = jam.text.toString().toIntOrNull()
                val minute = menit.text.toString().toIntOrNull()
                if (hour !in 0..23 || minute !in 0..59) {
                    jam.error = "Isi HH 00-23 dan mm 00-59"
                    return@setOnClickListener
                }
                val now = Calendar.getInstance()
                val days = listOf(
                    Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY,
                    Calendar.THURSDAY, Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY
                )
                val simulated = now.clone() as Calendar
                simulated.set(Calendar.DAY_OF_WEEK, days[hari.selectedItemPosition])
                simulated.set(Calendar.HOUR_OF_DAY, hour!!)
                simulated.set(Calendar.MINUTE, minute!!)
                simulated.set(Calendar.SECOND, 0)
                simulated.set(Calendar.MILLISECOND, 0)
                scheduleEngine.setTestTimeOffset(simulated.timeInMillis - now.timeInMillis)
                binding.tvModeTestJam.visibility = View.VISIBLE
                dialog.dismiss()
            }
        }
        dialog.window?.setGravity(Gravity.CENTER)
        dialog.show()
    }

    private fun loadSettings() {
        binding.tvNamaSekolah.text = settingsManager.namaSekolah
        binding.tvAlamatSekolah.text = settingsManager.alamatSekolah
        binding.tvRunningText.text = settingsManager.runningText
        binding.tvRunningText.isSelected = true
        binding.viewBackgroundOverlay.alpha = settingsManager.overlayOpacity / 100f

        val logoPath = settingsManager.logoUri
        if (!logoPath.isNullOrBlank() && File(logoPath).exists()) {
            binding.ivLogoSekolah.load(File(logoPath)) {
                error(R.drawable.logo)
            }
        } else {
            binding.ivLogoSekolah.load(R.drawable.logo)
        }

        startBackgroundSlideshow()
    }

    private fun startBackgroundSlideshow() {
        backgroundJob?.cancel()
        val customFiles = settingsManager.backgroundUris.map { File(it) }.filter { it.exists() }
        val sources: List<Any> = if (customFiles.isNotEmpty()) {
            customFiles.take(SettingsManager.MAX_BACKGROUND_IMAGES)
        } else {
            listOf("bg", "bg1", "bg2", "bg3", "bg4", "bg5", "bg6", "bg7", "bg8", "bg9")
                .mapNotNull { name ->
                    resources.getIdentifier(name, "drawable", packageName).takeIf { it != 0 }
                }
                .ifEmpty { listOf(R.drawable.bg) }
                .take(SettingsManager.MAX_BACKGROUND_IMAGES)
        }

        currentBgIndex = currentBgIndex % sources.size
        binding.ivBackground.load(sources[currentBgIndex]) {
            error(R.drawable.bg)
        }

        if (sources.size <= 1) return

        val intervalMs = settingsManager.backgroundIntervalSeconds * 1000L
        backgroundJob = lifecycleScope.launch {
            while (isActive) {
                delay(intervalMs)
                currentBgIndex = (currentBgIndex + 1) % sources.size
                val previousDrawable = binding.ivBackground.drawable
                binding.ivBackground.load(sources[currentBgIndex]) {
                    crossfade(800)
                    if (previousDrawable != null) placeholder(previousDrawable)
                    error(R.drawable.bg)
                }
            }
        }
    }

    private fun renderUiState(state: ScheduleUiState) {
        val active = state.sesiAktif
        binding.tvTanggalPanel.text = state.tanggalLengkap
        val jamParts = state.jamDigital.split(":")
        if (jamParts.size >= 3) {
            binding.tvJamDigital.text = "${jamParts[0]}:${jamParts[1]}"
            binding.tvJamDetik.text = ":${jamParts[2]}"
        } else {
            binding.tvJamDigital.text = state.jamDigital
            binding.tvJamDetik.text = ""
        }
        binding.tvStatusSesi.text = active?.jampel?.keterangan ?: "STANDBY"
        binding.progressSisaWaktu.progress = state.sisaProgress
        binding.tvCountdown.text = when {
            active != null -> "Sisa: ${state.sisaWaktuFormatted}"
            state.sesiBerikutnya != null -> "Mulai dalam: ${state.sisaWaktuFormatted}"
            else -> "-- : --"
        }

        val next = state.sesiBerikutnya
        binding.tvSesiBerikutnya.text = if (next != null) {
            "${next.jamMulai} • ${next.keterangan}"
        } else {
            "Tidak ada jadwal tersisa"
        }
        if (active != null && active.details.isNotEmpty()) {
            binding.layoutHeaderTabel.visibility = View.VISIBLE
            binding.rvJadwalDetail.visibility = View.VISIBLE
            binding.layoutInfoKhusus.visibility = View.GONE
            jadwalAdapter.submitList(active.details)
        } else {
            binding.layoutHeaderTabel.visibility = View.GONE
            binding.rvJadwalDetail.visibility = View.GONE
            binding.layoutInfoKhusus.visibility = View.VISIBLE

            if (active != null) {
                binding.tvJudulInfoKhusus.text = active.jampel.keterangan
                binding.tvJamInfoKhusus.text = "${active.jampel.jamMulai} - ${active.jampel.jamSelesai}"
            } else {
                binding.tvJudulInfoKhusus.text = state.statusKeterangan
                binding.tvJamInfoKhusus.text = state.tanggalLengkap
            }
        }

        val banner = state.bannerBelAktif
        if (banner != null) {
            if (binding.layoutBannerBel.visibility != View.VISIBLE) {
                binding.layoutBannerBel.visibility = View.VISIBLE
                binding.layoutBannerBel.bringToFront()
                binding.layoutBannerBel.alpha = 0f
                binding.layoutBannerBel.scaleX = 0.94f
                binding.layoutBannerBel.scaleY = 0.94f
                binding.layoutBannerBel.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(250L)
                    .start()
            }
            binding.tvBannerSesi.text = banner.keterangan
            binding.tvBannerJam.text = if (banner.jamMulai == banner.jamSelesai) {
                "Pukul ${banner.jamMulai}"
            } else {
                "${banner.jamMulai} - ${banner.jamSelesai}"
            }
        } else {
            binding.layoutBannerBel.visibility = View.GONE
        }
    }

    private fun startAutoScroll() {
        autoScrollJob?.cancel()
        autoScrollJob = lifecycleScope.launch {
            while (isActive) {
                delay(4000L)
                val rv = binding.rvJadwalDetail
                if (rv.visibility == View.VISIBLE && jadwalAdapter.itemCount > 0) {
                    if (rv.canScrollVertically(1)) {
                        rv.smoothScrollBy(0, 120)
                    } else {
                        rv.smoothScrollToPosition(0)
                    }
                }
            }
        }
    }
}
