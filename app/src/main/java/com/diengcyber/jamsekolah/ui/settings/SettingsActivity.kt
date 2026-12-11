package com.diengcyber.jamsekolah.ui.settings

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.diengcyber.jamsekolah.R
import com.diengcyber.jamsekolah.data.db.AppDatabase
import com.diengcyber.jamsekolah.data.db.dao.JampelDao
import com.diengcyber.jamsekolah.data.db.entity.JampelEntity
import com.diengcyber.jamsekolah.data.parser.CsvScheduleParser
import com.diengcyber.jamsekolah.data.prefs.SettingsManager
import com.diengcyber.jamsekolah.databinding.ActivitySettingsBinding
import com.diengcyber.jamsekolah.service.BellAudioPlayer
import com.diengcyber.jamsekolah.ui.adapter.SesiBelAdapter
import com.diengcyber.jamsekolah.utils.InternalStorageHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var settingsManager: SettingsManager
    private lateinit var jampelDao: JampelDao
    private val bellAudioPlayer = BellAudioPlayer()

    private lateinit var sesiAdapter: SesiBelAdapter
    private var selectedHari = "Senin"
    private var observeJob: Job? = null
    private var pendingAudioTarget: JampelEntity? = null

    private val pickBackgroundLauncher =
        registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
            if (uris.isEmpty()) return@registerForActivityResult
            lifecycleScope.launch(Dispatchers.IO) {
                val currentList = settingsManager.backgroundUris.filter { File(it).exists() }.toMutableList()
                val remaining = SettingsManager.MAX_BACKGROUND_IMAGES - currentList.size
                if (remaining <= 0) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            this@SettingsActivity,
                            "Maksimal ${SettingsManager.MAX_BACKGROUND_IMAGES} gambar background. Reset dulu jika ingin ganti.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    return@launch
                }

                var added = 0
                for (uri in uris.take(remaining)) {
                    val path = InternalStorageHelper.copyUriToInternalStorage(
                        this@SettingsActivity,
                        uri,
                        "backgrounds",
                        "bg"
                    )
                    if (path != null) {
                        currentList.add(path)
                        added++
                    }
                }

                withContext(Dispatchers.Main) {
                    if (added > 0) {
                        settingsManager.backgroundUris = currentList
                        refreshBackgroundPreview()
                        Toast.makeText(
                            this@SettingsActivity,
                            "$added gambar ditambahkan (Total: ${currentList.size}/${SettingsManager.MAX_BACKGROUND_IMAGES})",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(this@SettingsActivity, "Gagal menyalin gambar background", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

    private val pickLogoLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri ?: return@registerForActivityResult
            lifecycleScope.launch(Dispatchers.IO) {
                val path = InternalStorageHelper.copyUriToInternalStorage(
                    this@SettingsActivity,
                    uri,
                    "logos",
                    "logo"
                )
                withContext(Dispatchers.Main) {
                    if (path != null) {
                        settingsManager.logoUri = path
                        refreshLogoPreview()
                        Toast.makeText(this@SettingsActivity, "Logo sekolah berhasil diperbarui", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@SettingsActivity, "Gagal menyalin logo sekolah", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

    private val importCsvLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri ?: return@registerForActivityResult
            lifecycleScope.launch {
                val result = withContext(Dispatchers.IO) {
                    contentResolver.openInputStream(uri)?.use { stream ->
                        CsvScheduleParser.importFromInputStream(stream, jampelDao, replaceExisting = true)
                    } ?: Result.failure(IllegalStateException("Gagal membuka file CSV"))
                }
                result.onSuccess { summary ->
                    if (!summary.infoText.isNullOrBlank()) {
                        settingsManager.runningText = summary.infoText
                    }
                    val infoMsg = if (!summary.infoText.isNullOrBlank()) " + berita INFO" else ""
                    Toast.makeText(
                        this@SettingsActivity,
                        "Berhasil mengimpor ${summary.jumlahSesi} sesi dan ${summary.jumlahDetail} jadwal kelas$infoMsg",
                        Toast.LENGTH_LONG
                    ).show()
                }.onFailure { err ->
                    Toast.makeText(
                        this@SettingsActivity,
                        "Gagal import CSV: ${err.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

    private val exportTemplateLauncher =
        registerForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
            uri ?: return@registerForActivityResult
            lifecycleScope.launch {
                val result = CsvScheduleParser.exportTemplateToUri(
                    this@SettingsActivity,
                    uri,
                    settingsManager.runningText
                )
                result.onSuccess {
                    Toast.makeText(this@SettingsActivity, "Template CSV berhasil disimpan", Toast.LENGTH_SHORT).show()
                }.onFailure { err ->
                    Toast.makeText(this@SettingsActivity, "Gagal menyimpan template: ${err.message}", Toast.LENGTH_LONG).show()
                }
            }
        }

    private val pickAudioLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            val target = pendingAudioTarget ?: return@registerForActivityResult
            pendingAudioTarget = null
            uri ?: return@registerForActivityResult

            lifecycleScope.launch(Dispatchers.IO) {
                val path = InternalStorageHelper.copyUriToInternalStorage(
                    this@SettingsActivity,
                    uri,
                    "audio",
                    "bel_${target.id}"
                )
                if (path != null) {
                    jampelDao.updateAudioUri(target.id, path)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@SettingsActivity, "Suara bel ${target.keterangan} diperbarui", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@SettingsActivity, "Gagal menyalin file audio", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        settingsManager = SettingsManager(this)
        jampelDao = AppDatabase.getInstance(this).jampelDao()

        setupProfilSection()
        setupBackgroundAndCsvSection()
        setupDayFilterAndRecycler()
        binding.btnKembali.setOnClickListener { finish() }
        binding.btnKembali.requestFocus()
    }

    override fun onPause() {
        bellAudioPlayer.stop()
        super.onPause()
    }

    override fun onDestroy() {
        bellAudioPlayer.stop()
        super.onDestroy()
    }

    private fun setupProfilSection() {
        binding.etNamaSekolah.setText(settingsManager.namaSekolah)
        binding.etAlamatSekolah.setText(settingsManager.alamatSekolah)

        binding.btnSimpanProfil.setOnClickListener {
            settingsManager.namaSekolah = binding.etNamaSekolah.text.toString().trim()
            settingsManager.alamatSekolah = binding.etAlamatSekolah.text.toString().trim()
            Toast.makeText(this, "Profil sekolah disimpan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupBackgroundAndCsvSection() {
        refreshBackgroundPreview()
        refreshLogoPreview()
        updateOpacityText()
        updateIntervalText()

        binding.btnPilihBackground.setOnClickListener {
            pickBackgroundLauncher.launch(arrayOf("image/*"))
        }
        binding.btnResetBackground.setOnClickListener {
            InternalStorageHelper.clearFolder(this, "backgrounds")
            settingsManager.backgroundUris = emptyList()
            refreshBackgroundPreview()
            Toast.makeText(this, "Background dikembalikan ke default", Toast.LENGTH_SHORT).show()
        }
        binding.btnOpacityKurang.setOnClickListener {
            settingsManager.overlayOpacity = (settingsManager.overlayOpacity - 5).coerceIn(20, 95)
            updateOpacityText()
        }
        binding.btnOpacityTambah.setOnClickListener {
            settingsManager.overlayOpacity = (settingsManager.overlayOpacity + 5).coerceIn(20, 95)
            updateOpacityText()
        }
        binding.btnIntervalKurang.setOnClickListener {
            settingsManager.backgroundIntervalSeconds = (settingsManager.backgroundIntervalSeconds - 5).coerceIn(5, 120)
            updateIntervalText()
        }
        binding.btnIntervalTambah.setOnClickListener {
            settingsManager.backgroundIntervalSeconds = (settingsManager.backgroundIntervalSeconds + 5).coerceIn(5, 120)
            updateIntervalText()
        }
        binding.btnPilihLogo.setOnClickListener {
            pickLogoLauncher.launch(arrayOf("image/*"))
        }
        binding.btnResetLogo.setOnClickListener {
            InternalStorageHelper.deleteFileIfExists(settingsManager.logoUri)
            settingsManager.logoUri = null
            refreshLogoPreview()
            Toast.makeText(this, "Logo dikembalikan ke default", Toast.LENGTH_SHORT).show()
        }
        binding.btnImportCsv.setOnClickListener {
            importCsvLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "*/*"))
        }
        binding.btnExportTemplate.setOnClickListener {
            exportTemplateLauncher.launch("template_jadwal.csv")
        }
        binding.btnGantiLauncher.setOnClickListener {
            startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
        }
    }

    private fun setupDayFilterAndRecycler() {
        sesiAdapter = SesiBelAdapter(
            onTesBel = { item -> bellAudioPlayer.testBell(item.audioUri) },
            onGantiAudio = { item ->
                pendingAudioTarget = item
                pickAudioLauncher.launch(arrayOf("audio/*"))
            },
            onResetAudio = { item ->
                lifecycleScope.launch(Dispatchers.IO) {
                    InternalStorageHelper.deleteFileIfExists(item.audioUri)
                    jampelDao.updateAudioUri(item.id, null)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@SettingsActivity, "Bel ${item.keterangan} dikembalikan ke default", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )

        binding.rvSesiBel.apply {
            layoutManager = LinearLayoutManager(this@SettingsActivity)
            adapter = sesiAdapter
        }

        val days = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
        days.forEach { day ->
            val btn = Button(this).apply {
                text = day
                isFocusable = true
                textSize = 13f
                setBackgroundResource(R.drawable.selector_tv_button)
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    40.dpToPx()
                ).apply { marginEnd = 8.dpToPx() }
                layoutParams = lp
                setPadding(16.dpToPx(), 0, 16.dpToPx(), 0)
                setOnClickListener {
                    selectedHari = day
                    observeSesiHari(day)
                }
            }
            binding.layoutFilterHari.addView(btn)
        }

        observeSesiHari(selectedHari)
    }

    private fun observeSesiHari(hari: String) {
        observeJob?.cancel()
        observeJob = lifecycleScope.launch {
            jampelDao.observeByHari(hari).collect { list ->
                sesiAdapter.submitList(list.map { it.jampel })
            }
        }
    }

    private fun refreshBackgroundPreview() {
        val customFiles = settingsManager.backgroundUris.map { File(it) }.filter { it.exists() }
        binding.layoutBgThumbnails.removeAllViews()

        if (customFiles.isNotEmpty()) {
            binding.ivPreviewBg.load(customFiles.first()) {
                error(R.drawable.bg)
            }
            binding.tvBgInfo.text =
                "Mode Custom (${customFiles.size}/${SettingsManager.MAX_BACKGROUND_IMAGES}) — klik gambar untuk hapus"

            customFiles.forEach { file ->
                val itemBox = FrameLayout(this).apply {
                    layoutParams = LinearLayout.LayoutParams(96.dpToPx(), 58.dpToPx()).apply {
                        marginEnd = 8.dpToPx()
                        gravity = Gravity.CENTER_VERTICAL
                    }
                    setBackgroundResource(R.drawable.selector_tv_button)
                    setPadding(3.dpToPx(), 3.dpToPx(), 3.dpToPx(), 3.dpToPx())
                    isFocusable = true
                    isClickable = true
                    isFocusableInTouchMode = true
                    contentDescription = "Hapus background ${file.name}"
                    setOnClickListener {
                        InternalStorageHelper.deleteFileIfExists(file.absolutePath)
                        settingsManager.backgroundUris = settingsManager.backgroundUris.filter { it != file.absolutePath }
                        refreshBackgroundPreview()
                        Toast.makeText(this@SettingsActivity, "Gambar background dihapus", Toast.LENGTH_SHORT).show()
                    }
                }
                val iv = ImageView(this).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                    )
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    load(file) { error(R.drawable.bg) }
                }
                val badge = TextView(this).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.TOP or Gravity.END
                    )
                    text = "✕"
                    textSize = 11f
                    setTextColor(Color.WHITE)
                    setBackgroundColor(0xCCDC2626.toInt())
                    setPadding(5.dpToPx(), 1.dpToPx(), 5.dpToPx(), 1.dpToPx())
                }
                itemBox.addView(iv)
                itemBox.addView(badge)
                binding.layoutBgThumbnails.addView(itemBox)
            }
        } else {
            val defaultResIds = listOf("bg", "bg1", "bg2", "bg3", "bg4", "bg5", "bg6", "bg7", "bg8", "bg9")
                .mapNotNull { name -> resources.getIdentifier(name, "drawable", packageName).takeIf { it != 0 } }
                .ifEmpty { listOf(R.drawable.bg) }
            binding.ivPreviewBg.load(defaultResIds.first())
            binding.tvBgInfo.text = "Mode Bawaan (${defaultResIds.size} gambar)"

            defaultResIds.forEach { resId ->
                val iv = ImageView(this).apply {
                    layoutParams = LinearLayout.LayoutParams(90.dpToPx(), 54.dpToPx()).apply {
                        marginEnd = 8.dpToPx()
                        gravity = Gravity.CENTER_VERTICAL
                    }
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    load(resId)
                }
                binding.layoutBgThumbnails.addView(iv)
            }
        }
    }

    private fun refreshLogoPreview() {
        val logoPath = settingsManager.logoUri
        if (!logoPath.isNullOrBlank() && File(logoPath).exists()) {
            binding.ivPreviewLogo.load(File(logoPath)) {
                error(R.drawable.logo)
            }
        } else {
            binding.ivPreviewLogo.load(R.drawable.logo)
        }
    }

    private fun updateOpacityText() {
        binding.tvOpacityValue.text = "${settingsManager.overlayOpacity}%"
    }

    private fun updateIntervalText() {
        binding.tvIntervalValue.text = "${settingsManager.backgroundIntervalSeconds} dtk"
    }

    private fun Int.dpToPx(): Int = (this * resources.displayMetrics.density).toInt()
}
