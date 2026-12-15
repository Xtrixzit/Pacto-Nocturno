package com.example.audio

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.data.model.ChallengeIntensity
import com.example.data.model.QuitoChallenge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Motor inmersivo de audio sintetizado (`AudioTrack` 44.1 kHz PCM) y vibración háptica avanzada
 * (`VibratorManager` / `VibrationEffect.createWaveform`) para **Pacto Nocturno**.
 *
 * No requiere archivos `.mp3` externos ni red; genera en tiempo real efectos sonoros diseñados
 * específicamente para la intensidad de cada carta, dados, retos cumplidos y castigos de shots.
 *
 * Mantenimiento en caso de fallas:
 * - Si no vibra en Android 12+: verificar permiso `VIBRATE` en `AndroidManifest.xml` y que
 *   [GamePreferences.hapticsEnabled] esté activo.
 * - Si no suena en dispositivos reales: comprobar volumen multimedia del sistema y [GamePreferences.soundEnabled].
 * - En pruebas Robolectric o emuladores sin hardware de audio, los fallos se capturan silenciosamente.
 */
class ImmersiveFeedbackManager(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var audioJob: Job? = null
    @Volatile
    private var activeTrack: AudioTrack? = null
    @Volatile
    private var lastTickAtMs: Long = 0L

    private val vibrator: Vibrator? by lazy {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        }.getOrNull()
    }

    private val isRobolectric: Boolean by lazy {
        Build.FINGERPRINT.contains("robolectric", ignoreCase = true)
    }

    /**
     * Dispara sonido y patrón háptico acorde a la intensidad de la carta recién destapada.
     * Las cartas extremas (`PICANTE_18` o `isAdult18`) ejecutan doble latido háptico + golpe subgrave + acorde nocturno.
     */
    fun onCardRevealed(
        card: QuitoChallenge,
        soundEnabled: Boolean,
        hapticsEnabled: Boolean
    ) {
        val isExtremeDare = (card.isAdult18 || card.intensity == ChallengeIntensity.PICANTE_18) &&
            card.type == com.example.data.model.ChallengeType.RETO
        val isSpicyAdult = card.isAdult18 || card.intensity == ChallengeIntensity.PICANTE_18 ||
            card.intensity == ChallengeIntensity.INTERMEDIO
        if (hapticsEnabled) {
            when {
                isExtremeDare -> vibratePattern(
                    timings = longArrayOf(0L, 65L, 65L, 110L, 95L, 70L, 55L, 190L),
                    amplitudes = intArrayOf(0, 155, 0, 235, 0, 195, 0, 255)
                )
                isSpicyAdult -> vibratePattern(
                    timings = longArrayOf(0L, 42L, 55L, 82L),
                    amplitudes = intArrayOf(0, 145, 0, 200)
                )
                else -> vibratePattern(
                    timings = longArrayOf(0L, 36L),
                    amplitudes = intArrayOf(0, 125)
                )
            }
        }
        if (soundEnabled) {
            when {
                isExtremeDare -> playPcmAsync { synthesizeExtreme18Sting() }
                isSpicyAdult -> playPcmAsync { synthesizeIntermediateChime() }
                else -> playPcmAsync { synthesizeMildFlip() }
            }
        }
    }

    /** Efecto táctil y sonoro de barajado rápido + extracción de carta al elegir mazo. */
    fun onDeckShuffleAndDraw(
        intensity: ChallengeIntensity,
        soundEnabled: Boolean,
        hapticsEnabled: Boolean
    ) {
        if (hapticsEnabled) {
            when (intensity) {
                ChallengeIntensity.PICANTE_18 -> vibratePattern(
                    timings = longArrayOf(0L, 18L, 48L, 20L, 48L, 24L, 52L, 46L),
                    amplitudes = intArrayOf(0, 120, 0, 145, 0, 175, 0, 225)
                )
                ChallengeIntensity.INTERMEDIO -> vibratePattern(
                    timings = longArrayOf(0L, 16L, 45L, 18L, 45L, 32L),
                    amplitudes = intArrayOf(0, 105, 0, 135, 0, 180)
                )
                ChallengeIntensity.SUAVE -> vibratePattern(
                    timings = longArrayOf(0L, 15L, 45L, 26L),
                    amplitudes = intArrayOf(0, 95, 0, 145)
                )
            }
        }
        if (soundEnabled) {
            playPcmAsync { synthesizeDeckShuffle(intensity) }
        }
    }

    /** Risa pícara del diablito (`😈`) antes de destapar una carta extrema +18. */
    fun onExtremeDevilLaugh(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (hapticsEnabled) {
            vibratePattern(
                timings = longArrayOf(0L, 42L, 55L, 42L, 55L, 48L, 60L, 75L),
                amplitudes = intArrayOf(0, 140, 0, 165, 0, 195, 0, 220)
            )
        }
        if (soundEnabled) {
            playPcmAsync { synthesizeDevilLaugh() }
        }
    }

    /** Efecto háptico y sonoro breve de dados rodando en mesa o reto de pareja. */
    fun onDiceRolled(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (hapticsEnabled) {
            vibratePattern(
                timings = longArrayOf(0L, 22L, 32L, 26L, 32L, 38L),
                amplitudes = intArrayOf(0, 110, 0, 145, 0, 185)
            )
        }
        if (soundEnabled) {
            playPcmAsync { synthesizeDiceRoll() }
        }
    }

    /** Clic táctil y sonoro sutil para transiciones de menú, modo de juego o casillas. */
    fun onMenuTap(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (hapticsEnabled) {
            vibrateOneShot(durationMs = 15L, amplitude = 115)
        }
        if (soundEnabled) {
            playPcmAsync { synthesizeMenuTap() }
        }
    }

    /** Efecto ascendente al completar un reto y sumar puntos. */
    fun onCardCompleted(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (hapticsEnabled) {
            vibratePattern(
                timings = longArrayOf(0L, 30L, 45L, 60L),
                amplitudes = intArrayOf(0, 130, 0, 205)
            )
        }
        if (soundEnabled) {
            playPcmAsync { synthesizeSuccessArpeggio() }
        }
    }

    /** Efecto grave de penalización al tomar shots. */
    fun onShotsTaken(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (hapticsEnabled) {
            vibratePattern(
                timings = longArrayOf(0L, 75L, 50L, 120L),
                amplitudes = intArrayOf(0, 200, 0, 245)
            )
        }
        if (soundEnabled) {
            playPcmAsync { synthesizeShotsThud() }
        }
    }

    /** Clic táctil y sonoro breve cada vez que una división de la ruleta pasa bajo la aguja. */
    fun onRouletteTick(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        val now = System.currentTimeMillis()
        if (now - lastTickAtMs < 40L) return
        lastTickAtMs = now
        if (hapticsEnabled) {
            vibrateOneShot(durationMs = 14L, amplitude = 135)
        }
        if (soundEnabled) {
            playPcmAsync { synthesizeRouletteTick() }
        }
    }

    /** Golpe dramático + acorde al detenerse la ruleta en un castigo/prenda rápida. */
    fun onRouletteLanded(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (hapticsEnabled) {
            vibratePattern(
                timings = longArrayOf(0L, 65L, 50L, 125L, 65L, 175L),
                amplitudes = intArrayOf(0, 185, 0, 235, 0, 255)
            )
        }
        if (soundEnabled) {
            playPcmAsync { synthesizePunishmentLanded() }
        }
    }

    fun release() {
        audioJob?.cancel()
        stopActiveTrack()
        scope.cancel()
    }

    @SuppressLint("MissingPermission")
    private fun vibratePattern(timings: LongArray, amplitudes: IntArray) {
        if (isRobolectric) return
        val vib = vibrator ?: return
        runCatching {
            if (!vib.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = if (vib.hasAmplitudeControl()) {
                    VibrationEffect.createWaveform(timings, amplitudes, -1)
                } else {
                    VibrationEffect.createWaveform(timings, -1)
                }
                vib.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(timings, -1)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun vibrateOneShot(durationMs: Long, amplitude: Int) {
        if (isRobolectric) return
        val vib = vibrator ?: return
        runCatching {
            if (!vib.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effAmp = if (vib.hasAmplitudeControl()) amplitude.coerceIn(1, 255) else VibrationEffect.DEFAULT_AMPLITUDE
                vib.vibrate(VibrationEffect.createOneShot(durationMs, effAmp))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(durationMs)
            }
        }
    }

    private fun playPcmAsync(generator: () -> ShortArray) {
        if (isRobolectric) return
        audioJob?.cancel()
        stopActiveTrack()
        audioJob = scope.launch {
            val samples = runCatching { generator() }.getOrNull() ?: return@launch
            if (!isActive || samples.isEmpty()) return@launch
            val durationMs = ((samples.size * 1000L) / SAMPLE_RATE) + 80L
            val byteSize = samples.size * 2
            runCatching {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(byteSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                activeTrack = track
                track.write(samples, 0, samples.size)
                track.play()
                delay(durationMs)
                if (activeTrack === track) {
                    activeTrack = null
                }
                runCatching { track.stop() }
                runCatching { track.release() }
            }
        }
    }

    private fun stopActiveTrack() {
        val current = activeTrack ?: return
        activeTrack = null
        runCatching { current.stop() }
        runCatching { current.release() }
    }

    /**
     * Sting nocturno +18 (640 ms):
     * - 0–180 ms: doble golpe subgrave de latido (`68 Hz -> 36 Hz`).
     * - 160–640 ms: acorde de suspenso carmesí (La menor + séptima/tritono sutil: 110, 164.81, 220, 311.13 Hz)
     *   con saturación cálida `tanh` para dar presencia en altavoces móviles.
     */
    private fun synthesizeExtreme18Sting(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.64f).toInt()
        val out = ShortArray(totalSamples)

        fun beatPulse(t: Float, start: Float, len: Float): Float {
            val lt = t - start
            if (lt < 0f || lt > len) return 0f
            val env = sin(PI.toFloat() * (lt / len).coerceIn(0f, 1f)) * exp(-lt * 11f)
            val freq = 72f - 36f * (lt / len)
            return sin(2f * PI.toFloat() * freq * lt) * env
        }

        val chordFreqs = floatArrayOf(110f, 164.81f, 220f, 311.13f, 440f)
        val chordAmps = floatArrayOf(0.45f, 0.30f, 0.32f, 0.24f, 0.16f)

        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            var signal = 0f

            // Doble latido subgrave inicial
            signal += 0.90f * beatPulse(t, 0.0f, 0.085f)
            signal += 1.05f * beatPulse(t, 0.115f, 0.110f)

            // Acorde nocturno dramático desde 0.16s
            if (t >= 0.16f) {
                val ct = t - 0.16f
                val attack = min(1f, ct / 0.025f)
                val decay = exp(-ct * 4.2f)
                val env = attack * decay
                var chord = 0f
                for (k in chordFreqs.indices) {
                    val vib = 1f + 0.004f * sin(2f * PI.toFloat() * 6.5f * ct)
                    chord += chordAmps[k] * sin(2f * PI.toFloat() * chordFreqs[k] * vib * ct)
                }
                signal += 0.78f * env * chord
            }

            // Saturación suave cálida + fade out final
            val tailFade = if (i > totalSamples - 600) (totalSamples - i) / 600f else 1f
            val shaped = tanh((signal * 1.35f).toDouble()).toFloat() * tailFade
            out[i] = (shaped.coerceIn(-0.98f, 0.98f) * Short.MAX_VALUE * 0.85f).toInt().toShort()
        }
        return out
    }

    private fun synthesizeIntermediateChime(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.24f).toInt()
        val out = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            val note1 = if (t < 0.14f) sin(2f * PI.toFloat() * 349.23f * t) * exp(-t * 14f) else 0f
            val note2 = if (t >= 0.07f) {
                val lt = t - 0.07f
                sin(2f * PI.toFloat() * 523.25f * lt) * exp(-lt * 11f)
            } else 0f
            val sample = (note1 * 0.5f + note2 * 0.65f).coerceIn(-0.98f, 0.98f)
            out[i] = (sample * Short.MAX_VALUE * 0.72f).toInt().toShort()
        }
        return out
    }

    private fun synthesizeMildFlip(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.14f).toInt()
        val out = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            val freq = 520f + 220f * (t / 0.14f)
            val env = min(1f, t / 0.008f) * exp(-t * 22f)
            val s = sin(2f * PI.toFloat() * freq * t) * env
            out[i] = (s.coerceIn(-0.98f, 0.98f) * Short.MAX_VALUE * 0.62f).toInt().toShort()
        }
        return out
    }

    private fun synthesizeDiceRoll(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.24f).toInt()
        val out = ShortArray(totalSamples)
        val rng = Random(42)
        val hitTimes = floatArrayOf(0.0f, 0.055f, 0.115f, 0.175f)
        val hitFreqs = floatArrayOf(760f, 920f, 680f, 840f)
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            var s = 0f
            for (h in hitTimes.indices) {
                val lt = t - hitTimes[h]
                if (lt in 0f..0.045f) {
                    val env = exp(-lt * 85f)
                    val tone = sin(2f * PI.toFloat() * hitFreqs[h] * lt)
                    val noise = (rng.nextFloat() * 2f - 1f) * 0.35f
                    s += (tone * 0.7f + noise) * env
                }
            }
            out[i] = (s.coerceIn(-0.98f, 0.98f) * Short.MAX_VALUE * 0.65f).toInt().toShort()
        }
        return out
    }

    private fun synthesizeSuccessArpeggio(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.34f).toInt()
        val out = ShortArray(totalSamples)
        val notes = floatArrayOf(523.25f, 659.25f, 783.99f)
        val starts = floatArrayOf(0.0f, 0.075f, 0.15f)
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            var s = 0f
            for (n in notes.indices) {
                val lt = t - starts[n]
                if (lt >= 0f) {
                    val env = min(1f, lt / 0.006f) * exp(-lt * 11f)
                    s += 0.45f * sin(2f * PI.toFloat() * notes[n] * lt) * env
                }
            }
            out[i] = (s.coerceIn(-0.98f, 0.98f) * Short.MAX_VALUE * 0.72f).toInt().toShort()
        }
        return out
    }

    private fun synthesizeShotsThud(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.28f).toInt()
        val out = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            val drop = sin(2f * PI.toFloat() * (140f - 80f * (t / 0.28f)) * t) * exp(-t * 10f)
            val clink = if (t >= 0.08f) {
                val lt = t - 0.08f
                sin(2f * PI.toFloat() * 1320f * lt) * exp(-lt * 26f) * 0.35f
            } else 0f
            val s = (drop * 0.8f + clink).coerceIn(-0.98f, 0.98f)
            out[i] = (s * Short.MAX_VALUE * 0.78f).toInt().toShort()
        }
        return out
    }

    private fun synthesizeRouletteTick(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.022f).toInt()
        val out = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            val env = exp(-t * 165f)
            val click = sin(2f * PI.toFloat() * 1450f * t) * 0.65f +
                sin(2f * PI.toFloat() * 2350f * t) * 0.35f
            out[i] = (click * env * Short.MAX_VALUE * 0.55f).toInt().toShort()
        }
        return out
    }

    private fun synthesizePunishmentLanded(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.48f).toInt()
        val out = ShortArray(totalSamples)
        val notes = floatArrayOf(293.66f, 349.23f, 440f, 587.33f)
        val starts = floatArrayOf(0.0f, 0.055f, 0.11f, 0.17f)
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            var s = 0f
            if (t < 0.14f) {
                val thumpEnv = exp(-t * 18f)
                s += 0.65f * sin(2f * PI.toFloat() * (98f - 40f * (t / 0.14f)) * t) * thumpEnv
            }
            for (n in notes.indices) {
                val lt = t - starts[n]
                if (lt >= 0f) {
                    val env = min(1f, lt / 0.01f) * exp(-lt * 7.5f)
                    s += 0.38f * sin(2f * PI.toFloat() * notes[n] * lt) * env
                }
            }
            val tailFade = if (i > totalSamples - 400) (totalSamples - i) / 400f else 1f
            val shaped = tanh((s * 1.25f).toDouble()).toFloat() * tailFade
            out[i] = (shaped.coerceIn(-0.98f, 0.98f) * Short.MAX_VALUE * 0.80f).toInt().toShort()
        }
        return out
    }

    /** Risa traviesa staccato ("ja-ja-ja-ja") sintetizada en 540 ms. */
    private fun synthesizeDevilLaugh(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.54f).toInt()
        val out = ShortArray(totalSamples)
        val syllableStarts = floatArrayOf(0.0f, 0.115f, 0.23f, 0.35f)
        val syllableFreqs = floatArrayOf(355f, 305f, 260f, 215f)
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            var s = 0f
            for (k in syllableStarts.indices) {
                val lt = t - syllableStarts[k]
                if (lt in 0f..0.11f) {
                    val env = min(1f, lt / 0.012f) * exp(-lt * 22f)
                    val pitch = syllableFreqs[k] * (1f - 0.18f * (lt / 0.11f))
                    val fundamental = sin(2f * PI.toFloat() * pitch * lt)
                    val overtone = 0.45f * sin(2f * PI.toFloat() * (pitch * 2.02f) * lt)
                    s += (fundamental + overtone) * env
                }
            }
            val shaped = tanh((s * 1.3f).toDouble()).toFloat()
            out[i] = (shaped.coerceIn(-0.98f, 0.98f) * Short.MAX_VALUE * 0.78f).toInt().toShort()
        }
        return out
    }

    /** Riffle rápido de 4 naipes + deslizamiento ascendente acorde a la intensidad del mazo. */
    private fun synthesizeDeckShuffle(intensity: ChallengeIntensity): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.48f).toInt()
        val out = ShortArray(totalSamples)
        val rng = Random(intensity.ordinal * 97 + 13)
        val snapTimes = floatArrayOf(0.02f, 0.085f, 0.15f, 0.22f)
        val basePitch = when (intensity) {
            ChallengeIntensity.SUAVE -> 420f
            ChallengeIntensity.INTERMEDIO -> 360f
            ChallengeIntensity.PICANTE_18 -> 270f
        }
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            var s = 0f

            // Chasquidos nítidos de cartas pasando por los dedos
            for (k in snapTimes.indices) {
                val lt = t - snapTimes[k]
                if (lt in 0f..0.042f) {
                    val env = min(1f, lt / 0.003f) * exp(-lt * 95f)
                    val paper = (rng.nextFloat() * 2f - 1f) * 0.45f
                    val tone = sin(2f * PI.toFloat() * (basePitch + k * 70f) * lt) * 0.55f
                    s += (paper + tone) * env
                }
            }

            // Deslizamiento luminoso final al levantar la carta elegida
            if (t >= 0.27f) {
                val lt = t - 0.27f
                val env = min(1f, lt / 0.015f) * exp(-lt * 12f)
                val sweepFreq = basePitch * 0.9f + lt * 950f
                s += 0.55f * sin(2f * PI.toFloat() * sweepFreq * lt) * env
            }

            val tailFade = if (i > totalSamples - 320) (totalSamples - i) / 320f else 1f
            out[i] = (s.coerceIn(-0.98f, 0.98f) * tailFade * Short.MAX_VALUE * 0.72f).toInt().toShort()
        }
        return out
    }

    /** Chime nocturno suave y breve (~85 ms) para interacciones entre menús. */
    private fun synthesizeMenuTap(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.085f).toInt()
        val out = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            val env = min(1f, t / 0.005f) * exp(-t * 36f)
            val tone = sin(2f * PI.toFloat() * 680f * t) * 0.65f +
                sin(2f * PI.toFloat() * 1020f * t) * 0.35f
            out[i] = (tone * env * Short.MAX_VALUE * 0.48f).toInt().toShort()
        }
        return out
    }

    companion object {
        private const val SAMPLE_RATE = 44100
    }
}
