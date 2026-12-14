package com.diengcyber.jamsekolah.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.util.Log
import com.diengcyber.jamsekolah.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.PI
import kotlin.math.sin

class BellAudioPlayer(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    private var defaultBellJob: Job? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun playBell(audioUri: String?, onComplete: (() -> Unit)? = null) {
        stop()

        if (!audioUri.isNullOrBlank()) {
            val file = File(audioUri)
            if (file.exists() && file.canRead()) {
                try {
                    val player = MediaPlayer().apply {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .build()
                        )
                        setDataSource(file.absolutePath)
                        setOnCompletionListener {
                            it.release()
                            if (mediaPlayer === it) mediaPlayer = null
                            onComplete?.invoke()
                        }
                        setOnErrorListener { mp, _, _ ->
                            mp.release()
                            if (mediaPlayer === mp) mediaPlayer = null
                            playDefaultChime(onComplete)
                            true
                        }
                        prepare()
                        start()
                    }
                    mediaPlayer = player
                    return
                } catch (_: Exception) {
                    mediaPlayer?.release()
                    mediaPlayer = null
                }
            }
        }

        playDefaultChime(onComplete)
    }

    fun testBell(audioUri: String?) {
        playBell(audioUri, null)
    }

    fun stop() {
        defaultBellJob?.cancel()
        defaultBellJob = null
        mediaPlayer?.let { player ->
            try {
                if (player.isPlaying) player.stop()
            } catch (_: Exception) {
                // Abaikan jika sudah berhenti
            } finally {
                player.release()
            }
        }
        mediaPlayer = null
    }

    private fun playDefaultChime(onComplete: (() -> Unit)?) {
        try {
            val afd = context.resources.openRawResourceFd(R.raw.bell)
            if (afd != null) {
                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    afd.close()
                    setOnCompletionListener {
                        it.release()
                        if (mediaPlayer === it) mediaPlayer = null
                        onComplete?.invoke()
                    }
                    setOnErrorListener { mp, _, _ ->
                        mp.release()
                        if (mediaPlayer === mp) mediaPlayer = null
                        playFallbackTone(onComplete)
                        true
                    }
                    prepare()
                    start()
                }
                mediaPlayer = player
                return
            }
        } catch (e: Exception) {
            Log.e("BellAudioPlayer", "Gagal memutar R.raw.bell", e)
            mediaPlayer?.release()
            mediaPlayer = null
        }
        playFallbackTone(onComplete)
    }

    private fun playFallbackTone(onComplete: (() -> Unit)?) {
        defaultBellJob = scope.launch {
            try {
                // Nada bel sekolah 2-tone (Ding-Dong) jernih via AudioTrack
                playTone(freqHz = 659.25, durationMs = 450)
                playTone(freqHz = 523.25, durationMs = 700)
            } finally {
                onComplete?.invoke()
            }
        }
    }

    private fun playTone(freqHz: Double, durationMs: Int) {
        val sampleRate = 44100
        val numSamples = (durationMs * sampleRate) / 1000
        val buffer = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val envelope = when {
                i < sampleRate / 50 -> i.toDouble() / (sampleRate / 50)
                else -> 1.0 - (i.toDouble() / numSamples) * 0.6
            }
            val angle = 2.0 * PI * i * freqHz / sampleRate
            buffer[i] = (sin(angle) * Short.MAX_VALUE * 0.85 * envelope).toInt().toShort()
        }

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(buffer.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        try {
            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep(durationMs.toLong())
        } catch (_: InterruptedException) {
            // Dihentikan oleh stop()
        } finally {
            try {
                track.stop()
            } catch (_: Exception) {
            }
            track.release()
        }
    }
}
