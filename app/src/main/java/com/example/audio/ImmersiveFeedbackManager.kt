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
import com.example.data.model.ChallengeType
import com.example.data.model.QuitoChallenge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Motor inmersivo de audio sintetizado (`AudioTrack` 44.1 kHz PCM) y vibración háptica avanzada
 * (`VibratorManager` / `VibrationEffect.createWaveform`) para **Pacto Nocturno**.
 *
 * Reproduce capas polifónicas suaves (hasta [MAX_CONCURRENT_TRACKS] colas simultáneas) para que
 * las reverberaciones místicas de cartas y dados no se corten abruptamente entre acciones.
 */
class ImmersiveFeedbackManager(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val activeJobs = CopyOnWriteArrayList<Job>()
    private val activeTracks = CopyOnWriteArrayList<AudioTrack>()

    @Volatile
    private var lastRouletteTickAtMs: Long = 0L

    @Volatile
    private var lastDiceTickAtMs: Long = 0L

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
     * Dispara sonido atmosférico y patrón háptico acorde a la intensidad y tipo de carta destapada.
     */
    fun onCardRevealed(
        card: QuitoChallenge,
        soundEnabled: Boolean,
        hapticsEnabled: Boolean,
        isCouplesMode: Boolean = false
    ) {
        val isAdult18 = card.isAdult18 || card.intensity == ChallengeIntensity.PICANTE_18
        val isDare = card.type == ChallengeType.RETO
        val isExtremeDare = isAdult18 && isDare
        val isIntermediate = card.intensity == ChallengeIntensity.INTERMEDIO

        if (hapticsEnabled) {
            when {
                isExtremeDare -> vibratePattern(
                    timings = longArrayOf(0L, 65L, 65L, 110L, 95L, 70L, 55L, 190L),
                    amplitudes = intArrayOf(0, 155, 0, 235, 0, 195, 0, 255)
                )
                isAdult18 -> vibratePattern(
                    timings = longArrayOf(0L, 55L, 65L, 115L),
                    amplitudes = intArrayOf(0, 165, 0, 225)
                )
                isIntermediate -> vibratePattern(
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
                isExtremeDare -> playPcmAsync(replacePrevious = true) {
                    NocturnalAudioSynthesizer.synthesizeExtreme18Sting()
                }
                isAdult18 -> playPcmAsync(replacePrevious = true) {
                    NocturnalAudioSynthesizer.synthesizeExtreme18QuestionSting(isCouplesMode)
                }
                isIntermediate -> playPcmAsync(replacePrevious = true) {
                    NocturnalAudioSynthesizer.synthesizeMysticIntermediateReveal(isDare, isCouplesMode)
                }
                else -> playPcmAsync(replacePrevious = true) {
                    NocturnalAudioSynthesizer.synthesizeMysticMildReveal(isDare, isCouplesMode)
                }
            }
        }
    }

    /** Efecto táctil y sonoro místico de barajado en abanico + extracción de carta al elegir mazo. */
    fun onDeckShuffleAndDraw(
        intensity: ChallengeIntensity,
        soundEnabled: Boolean,
        hapticsEnabled: Boolean,
        isCouplesMode: Boolean = false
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
            playPcmAsync(replacePrevious = true) {
                NocturnalAudioSynthesizer.synthesizeDeckShuffle(intensity, isCouplesMode)
            }
        }
    }

    /** Risa pícara nocturna del diablito (`😈`) antes de destapar una carta extrema +18. */
    fun onExtremeDevilLaugh(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (hapticsEnabled) {
            vibratePattern(
                timings = longArrayOf(0L, 42L, 55L, 42L, 55L, 48L, 60L, 75L),
                amplitudes = intArrayOf(0, 140, 0, 165, 0, 195, 0, 220)
            )
        }
        if (soundEnabled) {
            playPcmAsync(replacePrevious = true) {
                NocturnalAudioSynthesizer.synthesizeDevilLaugh()
            }
        }
    }

    /** Inicio de tirada de dados con sacudida mística de cubilete y aire nocturno. */
    fun onDiceRolled(
        soundEnabled: Boolean,
        hapticsEnabled: Boolean,
        isPartnerDice: Boolean = false
    ) {
        if (hapticsEnabled) {
            vibratePattern(
                timings = longArrayOf(0L, 24L, 34L, 28L, 34L, 42L),
                amplitudes = intArrayOf(0, 115, 0, 150, 0, 195)
            )
        }
        if (soundEnabled) {
            playPcmAsync(replacePrevious = false) {
                NocturnalAudioSynthesizer.synthesizeMysticDiceStart(isPartnerDice)
            }
        }
    }

    /** Rebote rítmico de dados sobre el tablero mientras giran las caras aleatorias. */
    fun onDiceTick(
        stepSeed: Int,
        soundEnabled: Boolean,
        hapticsEnabled: Boolean,
        isPartnerDice: Boolean = false
    ) {
        val now = System.currentTimeMillis()
        if (now - lastDiceTickAtMs < 55L) return
        lastDiceTickAtMs = now
        if (hapticsEnabled) {
            vibrateOneShot(durationMs = 12L, amplitude = 95)
        }
        if (soundEnabled) {
            playPcmAsync(replacePrevious = false) {
                NocturnalAudioSynthesizer.synthesizeMysticDiceTick(stepSeed, isPartnerDice)
            }
        }
    }

    /** Asentamiento final de los dados con acorde armónico de confirmación. */
    fun onDiceLanded(
        soundEnabled: Boolean,
        hapticsEnabled: Boolean,
        isPartnerDice: Boolean = false,
        allPlayersReady: Boolean = false
    ) {
        if (hapticsEnabled) {
            vibratePattern(
                timings = longArrayOf(0L, 32L, 40L, 65L),
                amplitudes = intArrayOf(0, 145, 0, 215)
            )
        }
        if (soundEnabled) {
            playPcmAsync(replacePrevious = false) {
                NocturnalAudioSynthesizer.synthesizeMysticDiceLand(isPartnerDice, allPlayersReady)
            }
        }
    }

    /** Susurro etéreo al limpiar/reiniciar los dados de la mesa. */
    fun onDiceCleared(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (hapticsEnabled) {
            vibrateOneShot(durationMs = 20L, amplitude = 120)
        }
        if (soundEnabled) {
            playPcmAsync(replacePrevious = false) {
                NocturnalAudioSynthesizer.synthesizeDiceCleared()
            }
        }
    }

    /** Toque íntimo al seleccionar manualmente un compañero para un reto. */
    fun onPartnerSelected(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (hapticsEnabled) {
            vibrateOneShot(durationMs = 22L, amplitude = 140)
        }
        if (soundEnabled) {
            playPcmAsync(replacePrevious = false) {
                NocturnalAudioSynthesizer.synthesizePartnerBond()
            }
        }
    }

    /** Clic táctil y sonoro sutil para transiciones de menú, modo de juego o casillas. */
    fun onMenuTap(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (hapticsEnabled) {
            vibrateOneShot(durationMs = 15L, amplitude = 115)
        }
        if (soundEnabled) {
            playPcmAsync(replacePrevious = false) {
                NocturnalAudioSynthesizer.synthesizeMenuTap()
            }
        }
    }

    /** Acorde dorado ascendente al completar una carta y sumar puntos. */
    fun onCardCompleted(
        soundEnabled: Boolean,
        hapticsEnabled: Boolean,
        intensity: ChallengeIntensity = ChallengeIntensity.SUAVE,
        isCouplesMode: Boolean = false
    ) {
        if (hapticsEnabled) {
            vibratePattern(
                timings = longArrayOf(0L, 30L, 45L, 60L),
                amplitudes = intArrayOf(0, 130, 0, 205)
            )
        }
        if (soundEnabled) {
            playPcmAsync(replacePrevious = false) {
                NocturnalAudioSynthesizer.synthesizeSuccessArpeggio(intensity, isCouplesMode)
            }
        }
    }

    /** Efecto nocturno + brindis al aceptar los shots de penalización. */
    fun onShotsTaken(
        soundEnabled: Boolean,
        hapticsEnabled: Boolean,
        shotsCount: Int = 1
    ) {
        if (hapticsEnabled) {
            vibratePattern(
                timings = longArrayOf(0L, 75L, 50L, 120L),
                amplitudes = intArrayOf(0, 200, 0, 245)
            )
        }
        if (soundEnabled) {
            playPcmAsync(replacePrevious = false) {
                NocturnalAudioSynthesizer.synthesizeShotsThud(shotsCount)
            }
        }
    }

    /** Suspiro etéreo al pasar el turno actual en el selector de mazos. */
    fun onTurnSkipped(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (hapticsEnabled) {
            vibrateOneShot(durationMs = 18L, amplitude = 115)
        }
        if (soundEnabled) {
            playPcmAsync(replacePrevious = false) {
                NocturnalAudioSynthesizer.synthesizeTurnSkipped()
            }
        }
    }

    /** Apertura atmosférica de la Ruleta de Castigos (+18). */
    fun onPunishmentRouletteOpened(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (hapticsEnabled) {
            vibratePattern(
                timings = longArrayOf(0L, 28L, 40L, 45L),
                amplitudes = intArrayOf(0, 125, 0, 175)
            )
        }
        if (soundEnabled) {
            playPcmAsync(replacePrevious = false) {
                NocturnalAudioSynthesizer.synthesizeRouletteOpen()
            }
        }
    }

    /** Clic táctil y sonoro breve cada vez que una división de la ruleta pasa bajo la aguja. */
    fun onRouletteTick(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        val now = System.currentTimeMillis()
        if (now - lastRouletteTickAtMs < 40L) return
        lastRouletteTickAtMs = now
        if (hapticsEnabled) {
            vibrateOneShot(durationMs = 14L, amplitude = 135)
        }
        if (soundEnabled) {
            playPcmAsync(replacePrevious = false) {
                NocturnalAudioSynthesizer.synthesizeRouletteTick()
            }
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
            playPcmAsync(replacePrevious = true) {
                NocturnalAudioSynthesizer.synthesizePunishmentLanded()
            }
        }
    }

    /** Fanfarria nocturna al mostrar al ganador de la partida. */
    fun onGameVictory(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (hapticsEnabled) {
            vibratePattern(
                timings = longArrayOf(0L, 50L, 55L, 70L, 55L, 140L),
                amplitudes = intArrayOf(0, 150, 0, 195, 0, 255)
            )
        }
        if (soundEnabled) {
            playPcmAsync(replacePrevious = false) {
                NocturnalAudioSynthesizer.synthesizeVictoryFanfare()
            }
        }
    }

    fun release() {
        activeJobs.forEach { it.cancel() }
        activeJobs.clear()
        stopAllTracks()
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

    private fun playPcmAsync(replacePrevious: Boolean, generator: () -> ShortArray) {
        if (isRobolectric) return
        if (replacePrevious) {
            activeJobs.forEach { it.cancel() }
            activeJobs.clear()
            stopAllTracks()
        } else {
            while (activeTracks.size >= MAX_CONCURRENT_TRACKS) {
                val oldest = activeTracks.firstOrNull() ?: break
                activeTracks.remove(oldest)
                runCatching { oldest.stop() }
                runCatching { oldest.release() }
            }
        }

        lateinit var launchedJob: Job
        launchedJob = scope.launch {
            val samples = runCatching { generator() }.getOrNull() ?: return@launch
            if (!isActive || samples.isEmpty()) return@launch
            val durationMs = ((samples.size * 1000L) / NocturnalAudioSynthesizer.SAMPLE_RATE) + 80L
            val byteSize = samples.size * 2
            var track: AudioTrack? = null
            try {
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(NocturnalAudioSynthesizer.SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(byteSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                activeTracks.add(track)
                track.write(samples, 0, samples.size)
                track.play()
                delay(durationMs)
            } catch (_: Throwable) {
                // Ignorar silenciosamente si el dispositivo no expone hardware de audio
            } finally {
                track?.let { t ->
                    activeTracks.remove(t)
                    runCatching { t.stop() }
                    runCatching { t.release() }
                }
                activeJobs.remove(launchedJob)
            }
        }
        activeJobs.add(launchedJob)
    }

    private fun stopAllTracks() {
        val snapshot = activeTracks.toList()
        activeTracks.clear()
        snapshot.forEach { track ->
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }

    companion object {
        private const val MAX_CONCURRENT_TRACKS = 3
    }
}
