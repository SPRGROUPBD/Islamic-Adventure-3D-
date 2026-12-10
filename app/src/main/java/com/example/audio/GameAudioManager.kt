package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class GameAudioManager(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var masterVol = 0.85f
    private var musicVol = 0.55f
    private var sfxVol = 0.80f
    private var quranVol = 1.0f
    private var adhanVol = 1.0f

    private var mediaPlayer: MediaPlayer? = null
    private var ambientJob: Job? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private val _playingLabel = MutableStateFlow<String?>(null)
    val playingLabel: StateFlow<String?> = _playingLabel.asStateFlow()

    private val _isQuranOrAdhanActive = MutableStateFlow(false)
    val isQuranOrAdhanActive: StateFlow<Boolean> = _isQuranOrAdhanActive.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = tts?.setLanguage(Locale("ar"))
                ttsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
            }
        }
    }

    fun updateVolumes(master: Float, music: Float, sfx: Float, quran: Float, adhan: Float) {
        masterVol = master
        musicVol = music
        sfxVol = sfx
        quranVol = quran
        adhanVol = adhan
        runCatching {
            val activeVol = if (_isQuranOrAdhanActive.value) (masterVol * quranVol) else (masterVol * musicVol)
            mediaPlayer?.setVolume(activeVol, activeVol)
        }
    }

    fun startAmbientWindIfAllowed() {
        if (_isQuranOrAdhanActive.value || ambientJob?.isActive == true) return
        ambientJob = scope.launch {
            val sampleRate = 16000
            val bufSamples = 4096
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(bufSamples * 2)
            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            val pcm = ShortArray(bufSamples)
            var lp = 0f
            var phase = 0f
            var seed = 12345
            track.play()
            try {
                while (isActive && !_isQuranOrAdhanActive.value) {
                    val gain = masterVol * musicVol * 0.08f
                    for (i in 0 until bufSamples) {
                        seed = (seed * 1103515245 + 12345)
                        val white = ((seed shr 16) and 0x7FFF) / 16384f - 1f
                        lp += 0.045f * (white - lp)
                        phase += 0.00018f
                        val swell = 0.55f + 0.45f * sin(phase * 2f * PI.toFloat())
                        pcm[i] = (lp * swell * gain * 32767f).toInt().coerceIn(-32767, 32767).toShort()
                    }
                    track.write(pcm, 0, bufSamples)
                }
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    fun stopAmbientWind() {
        ambientJob?.cancel()
        ambientJob = null
    }

    fun playFootstep() {
        val gain = masterVol * sfxVol * 0.22f
        if (gain < 0.01f) return
        playShortBurst(durationMs = 55, baseFreq = 140f, noiseMix = 0.7f, gain = gain)
    }

    fun playUiTap() {
        val gain = masterVol * sfxVol * 0.24f
        if (gain < 0.01f) return
        playShortBurst(durationMs = 75, baseFreq = 587.33f, noiseMix = 0.05f, gain = gain)
    }

    fun playMissionFanfare() {
        val gain = masterVol * sfxVol * 0.35f
        if (gain < 0.01f) return
        scope.launch {
            val notes = listOf(440f, 554.37f, 659.25f, 880f)
            for (freq in notes) {
                playToneSync(durationMs = 130, freq = freq, gain = gain)
            }
        }
    }

    fun playQuranAyah(audioUrl: String, arabicFallbackText: String, label: String) {
        // Strictly stop any ambient wind/music when Quran is played
        stopAmbientWind()
        stopAudioPlayback()
        _isQuranOrAdhanActive.value = true
        _playingLabel.value = label

        val vol = (masterVol * quranVol).coerceIn(0f, 1f)
        scope.launch {
            val started = tryStreamMediaPlayer(audioUrl, vol)
            if (!started) {
                if (ttsReady) {
                    tts?.speak(arabicFallbackText, TextToSpeech.QUEUE_FLUSH, null, "quran_ayah")
                } else {
                    playToneSync(220, 392f, vol * 0.25f)
                    playToneSync(240, 440f, vol * 0.25f)
                    _isQuranOrAdhanActive.value = false
                    _playingLabel.value = null
                }
            }
        }
    }

    fun playAdhanPreview(styleName: String) {
        // Strictly stop any ambient wind/music when Adhan is played
        stopAmbientWind()
        stopAudioPlayback()
        _isQuranOrAdhanActive.value = true
        _playingLabel.value = "Adhan — $styleName"

        val vol = (masterVol * adhanVol).coerceIn(0f, 1f)
        scope.launch {
            // Respectful Maqam-inspired harmonic Adhan chime cadence offline
            val hijazCadence = listOf(
                293.66f to 360,
                311.13f to 260,
                392.00f to 420,
                369.99f to 320,
                311.13f to 320,
                293.66f to 520
            )
            for ((freq, ms) in hijazCadence) {
                if (!_isQuranOrAdhanActive.value) break
                playToneSync(ms, freq, vol * 0.30f)
            }
            _isQuranOrAdhanActive.value = false
            _playingLabel.value = null
        }
    }

    fun stopAudioPlayback() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        runCatching { tts?.stop() }
        _isQuranOrAdhanActive.value = false
        _playingLabel.value = null
    }

    private fun tryStreamMediaPlayer(url: String, vol: Float): Boolean {
        return try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(url)
                setVolume(vol, vol)
                setOnCompletionListener {
                    _isQuranOrAdhanActive.value = false
                    _playingLabel.value = null
                    it.release()
                    if (mediaPlayer === it) mediaPlayer = null
                }
                setOnErrorListener { player, _, _ ->
                    _isQuranOrAdhanActive.value = false
                    _playingLabel.value = null
                    player.release()
                    if (mediaPlayer === player) mediaPlayer = null
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = mp
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun playShortBurst(durationMs: Int, baseFreq: Float, noiseMix: Float, gain: Float) {
        scope.launch {
            playToneSync(durationMs, baseFreq, gain, noiseMix)
        }
    }

    private fun playToneSync(durationMs: Int, freq: Float, gain: Float, noiseMix: Float = 0f) {
        val sampleRate = 16000
        val count = (sampleRate * durationMs) / 1000
        if (count <= 0) return
        val pcm = ShortArray(count)
        var seed = 54321
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val env = exp(-5.0 * i / count).toFloat()
            val sine = sin(2.0 * PI * freq * t).toFloat()
            seed = seed * 1664525 + 1013904223
            val noise = ((seed shr 16) and 0x7FFF) / 16384f - 1f
            val sample = (sine * (1f - noiseMix) + noise * noiseMix) * env * gain
            pcm[i] = (sample * 32767f).toInt().coerceIn(-32767, 32767).toShort()
        }
        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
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
                .setBufferSizeInBytes(count * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
        }.getOrNull() ?: return

        runCatching {
            track.write(pcm, 0, count)
            track.play()
            Thread.sleep(durationMs.toLong() + 20L)
            track.stop()
            track.release()
        }
    }

    fun release() {
        stopAmbientWind()
        stopAudioPlayback()
        runCatching { tts?.shutdown() }
    }
}
