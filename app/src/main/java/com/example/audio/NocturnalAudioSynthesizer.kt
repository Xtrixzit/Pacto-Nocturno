package com.example.audio

import com.example.data.model.ChallengeIntensity
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Sintetizador DSP puro (44.1 kHz, PCM 16-bit mono) para efectos sonoros **atmosféricos y místicos**
 * en **Pacto Nocturno**.
 *
 * Diseñado sin dependencias de Android para poder probar todas las formas de onda en unit tests JVM.
 * Combina armónicos nocturnos, intervalos pentatónicos/menores novena, reverberación tipo espejo
 * de cola suave y chasquidos orgánicos de naipe y dados de obsidiana.
 */
internal object NocturnalAudioSynthesizer {

    const val SAMPLE_RATE = 44100
    private const val TWO_PI = (2.0 * PI).toFloat()

    /** Ráfaga inicial mística al lanzar los dados (sacudida de cubilete + aire nocturno). */
    fun synthesizeMysticDiceStart(isPartnerDice: Boolean): ShortArray {
        val duration = if (isPartnerDice) 0.28f else 0.24f
        val totalSamples = (SAMPLE_RATE * duration).toInt()
        val out = ShortArray(totalSamples)
        val rng = Random(if (isPartnerDice) 701 else 313)
        val knockTimes = floatArrayOf(0.0f, 0.055f, 0.125f, 0.185f)
        val knockFreqs = if (isPartnerDice) {
            floatArrayOf(580f, 740f, 640f, 880f)
        } else {
            floatArrayOf(510f, 670f, 590f, 790f)
        }
        val shimmerBase = if (isPartnerDice) 392.0f else 329.63f // G4 o E4

        var noiseLow = 0f
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            val rawNoise = rng.nextFloat() * 2f - 1f
            noiseLow += 0.14f * (rawNoise - noiseLow)

            var s = 0f
            // Velo de aire místico inicial
            val airEnv = min(1f, t / 0.025f) * exp(-t * 9.5f)
            s += noiseLow * 0.35f * airEnv

            // Resonancia mística subyacente
            s += 0.22f * sin(TWO_PI * shimmerBase * t) * airEnv
            s += 0.14f * sin(TWO_PI * (shimmerBase * 1.5f) * t) * airEnv

            // Golpes orgánicos de dados de madera/obsidiana
            for (k in knockTimes.indices) {
                val lt = t - knockTimes[k]
                if (lt in 0f..0.05f) {
                    val kEnv = min(1f, lt / 0.002f) * exp(-lt * 88f)
                    val f = knockFreqs[k]
                    val tone = sin(TWO_PI * f * lt) * 0.55f +
                        sin(TWO_PI * (f * 2.15f) * lt) * 0.25f +
                        rawNoise * 0.25f
                    s += tone * kEnv * 0.72f
                }
            }

            out[i] = finalizeSample(s, i, totalSamples, gain = 0.72f, fadeTail = 300)
        }
        return out
    }

    /** Tick breve de dado rebotando en el tablero mientras gira (sincronizado con cada fotograma). */
    fun synthesizeMysticDiceTick(stepSeed: Int, isPartnerDice: Boolean): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.048f).toInt()
        val out = ShortArray(totalSamples)
        val rng = Random(stepSeed * 43 + if (isPartnerDice) 19 else 7)
        val baseFreq = (if (isPartnerDice) 690f else 610f) + ((stepSeed % 5) - 2) * 55f
        val shimmerFreq = baseFreq * 1.98f

        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            val env = min(1f, t / 0.002f) * exp(-t * 95f)
            val body = sin(TWO_PI * baseFreq * t) * 0.60f +
                sin(TWO_PI * shimmerFreq * t) * 0.26f +
                (rng.nextFloat() * 2f - 1f) * 0.22f
            out[i] = finalizeSample(body * env, i, totalSamples, gain = 0.56f, fadeTail = 140)
        }
        return out
    }

    /** Aterrizaje atmosférico del dado: golpe suave sobre terciopelo + acorde cristalino de confirmación. */
    fun synthesizeMysticDiceLand(isPartnerDice: Boolean, allPlayersReady: Boolean): ShortArray {
        val duration = if (isPartnerDice || allPlayersReady) 0.58f else 0.42f
        val totalSamples = (SAMPLE_RATE * duration).toInt()
        val out = ShortArray(totalSamples)

        val chord = when {
            isPartnerDice -> floatArrayOf(293.66f, 440.0f, 523.25f, 659.25f) // Dm9 / Am7 cálido
            allPlayersReady -> floatArrayOf(261.63f, 392.0f, 493.88f, 659.25f) // Cmaj7 luminoso
            else -> floatArrayOf(293.66f, 440.0f, 587.33f) // D5 místico
        }

        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            var s = 0f

            // Impacto cálido sobre el tapete de terciopelo
            if (t < 0.14f) {
                val thumpEnv = min(1f, t / 0.004f) * exp(-t * 24f)
                val f = 145f - 75f * (t / 0.14f)
                s += 0.68f * sin(TWO_PI * f * t) * thumpEnv
            }

            // Campana armónica escalonada
            for (k in chord.indices) {
                val lt = t - k * 0.022f
                if (lt >= 0f) {
                    val decayRate = if (isPartnerDice || allPlayersReady) 5.5f else 7.2f
                    val env = min(1f, lt / 0.008f) * exp(-lt * decayRate)
                    val freq = chord[k]
                    val tone = sin(TWO_PI * freq * lt) * 0.55f +
                        sin(TWO_PI * (freq * 1.0035f) * lt) * 0.25f +
                        sin(TWO_PI * (freq * 2.0f) * lt) * 0.16f
                    s += tone * env * (0.40f - k * 0.05f)
                }
            }

            out[i] = finalizeSample(s, i, totalSamples, gain = 0.78f, fadeTail = 420)
        }
        return out
    }

    /** Susurro descendente al reiniciar los dados de la mesa. */
    fun synthesizeDiceCleared(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.30f).toInt()
        val out = ShortArray(totalSamples)
        val notes = floatArrayOf(587.33f, 440.0f, 329.63f)
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            var s = 0f
            for (k in notes.indices) {
                val lt = t - k * 0.055f
                if (lt >= 0f) {
                    val env = min(1f, lt / 0.006f) * exp(-lt * 13f)
                    s += 0.42f * sin(TWO_PI * notes[k] * lt) * env
                }
            }
            out[i] = finalizeSample(s, i, totalSamples, gain = 0.62f, fadeTail = 260)
        }
        return out
    }

    /**
     * Barajado atmosférico del mazo (860 ms):
     * 5 naipes en abanico con textura de pergamino + velo armónico místico ascendente
     * adaptado a cada intensidad y al Modo Parejas.
     */
    fun synthesizeDeckShuffle(intensity: ChallengeIntensity, isCouplesMode: Boolean): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.86f).toInt()
        val out = ShortArray(totalSamples)
        val rng = Random(intensity.ordinal * 131 + if (isCouplesMode) 59 else 17)
        val snapTimes = floatArrayOf(0.03f, 0.105f, 0.18f, 0.26f, 0.35f)

        val padNotes = when {
            intensity == ChallengeIntensity.PICANTE_18 -> floatArrayOf(146.83f, 220.0f, 261.63f, 349.23f) // Dm7 oscuro
            intensity == ChallengeIntensity.INTERMEDIO -> floatArrayOf(196.0f, 293.66f, 349.23f, 440.0f) // Gm9 sensual
            isCouplesMode -> floatArrayOf(220.0f, 329.63f, 415.30f, 493.88f) // Amaj9 íntimo
            else -> floatArrayOf(220.0f, 329.63f, 392.0f, 493.88f) // Am9 cristalino
        }

        var noiseLP = 0f
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            val white = rng.nextFloat() * 2f - 1f
            noiseLP += 0.18f * (white - noiseLP)
            var s = 0f

            // Viento suave de terciopelo acompañando el abanico
            val swooshEnv = sin(PI.toFloat() * (t / 0.86f).coerceIn(0f, 1f)) * exp(-t * 1.1f)
            s += noiseLP * 0.22f * swooshEnv

            // Chasquidos orgánicos de cartas deslizándose
            for (k in snapTimes.indices) {
                val lt = t - snapTimes[k]
                if (lt in 0f..0.048f) {
                    val snapEnv = min(1f, lt / 0.0025f) * exp(-lt * 88f)
                    val cardTone = sin(TWO_PI * (340f + k * 65f) * lt) * 0.45f
                    val paperSnap = (white * 0.55f + noiseLP * 0.45f) * 0.55f
                    s += (cardTone + paperSnap) * snapEnv * 0.72f
                }
            }

            // Velo místico ascendente cuando la carta queda fijada en el centro (0.28s..0.86s)
            if (t >= 0.26f) {
                val vt = t - 0.26f
                for (n in padNotes.indices) {
                    val nt = vt - n * 0.06f
                    if (nt >= 0f) {
                        val nEnv = min(1f, nt / 0.035f) * exp(-nt * 3.8f)
                        val shimmer = sin(TWO_PI * padNotes[n] * nt) * 0.55f +
                            sin(TWO_PI * (padNotes[n] * 1.004f) * nt) * 0.25f +
                            sin(TWO_PI * (padNotes[n] * 2.0f) * nt) * 0.14f
                        s += shimmer * nEnv * 0.34f
                    }
                }
            }

            out[i] = finalizeSample(s, i, totalSamples, gain = 0.78f, fadeTail = 520)
        }
        return out
    }

    /**
     * Carta Azul / Complicidad destapada: cruce sedoso de naipe + destello de cristal nocturno.
     */
    fun synthesizeMysticMildReveal(isDare: Boolean, isCouplesMode: Boolean): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.42f).toInt()
        val out = ShortArray(totalSamples)
        val notes = when {
            isCouplesMode && isDare -> floatArrayOf(440.0f, 554.37f, 659.25f, 830.61f) // Amaj7
            isDare -> floatArrayOf(392.0f, 493.88f, 587.33f, 739.99f) // Gmaj7
            else -> floatArrayOf(349.23f, 440.0f, 523.25f, 659.25f) // Fmaj7
        }
        val rng = Random(if (isDare) 11 else 23)
        var noiseLP = 0f

        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            val white = rng.nextFloat() * 2f - 1f
            noiseLP += 0.20f * (white - noiseLP)
            var s = 0f

            // Toque de seda inicial al voltear el naipe
            if (t < 0.09f) {
                val flipEnv = min(1f, t / 0.005f) * exp(-t * 38f)
                s += (noiseLP * 0.5f + sin(TWO_PI * (480f + t * 2400f) * t) * 0.5f) * flipEnv * 0.55f
            }

            for (k in notes.indices) {
                val lt = t - k * 0.032f
                if (lt >= 0f) {
                    val env = min(1f, lt / 0.01f) * exp(-lt * 6.8f)
                    val tone = sin(TWO_PI * notes[k] * lt) * 0.58f +
                        sin(TWO_PI * (notes[k] * 1.003f) * lt) * 0.25f +
                        sin(TWO_PI * (notes[k] * 2.0f) * lt) * 0.12f
                    s += tone * env * 0.34f
                }
            }

            out[i] = finalizeSample(s, i, totalSamples, gain = 0.74f, fadeTail = 360)
        }
        return out
    }

    /**
     * Carta Verde / Seducción destapada: acorde aterciopelado con tensión armónica sensual.
     */
    fun synthesizeMysticIntermediateReveal(isDare: Boolean, isCouplesMode: Boolean): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.52f).toInt()
        val out = ShortArray(totalSamples)
        val chord = when {
            isCouplesMode -> floatArrayOf(261.63f, 329.63f, 392.0f, 493.88f, 587.33f) // Cmaj9 íntimo
            isDare -> floatArrayOf(293.66f, 349.23f, 440.0f, 523.25f, 659.25f) // Dm9 cálido
            else -> floatArrayOf(246.94f, 329.63f, 392.0f, 493.88f) // Bm7(b5)/Em9 místico
        }

        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            var s = 0f

            // Pulso aterciopelado de entrada
            if (t < 0.12f) {
                val pEnv = min(1f, t / 0.006f) * exp(-t * 24f)
                s += 0.45f * sin(TWO_PI * (120f - 45f * (t / 0.12f)) * t) * pEnv
            }

            for (k in chord.indices) {
                val lt = t - k * 0.036f
                if (lt >= 0f) {
                    val env = min(1f, lt / 0.016f) * exp(-lt * 5.2f)
                    val vib = 1f + 0.0025f * sin(TWO_PI * 5.2f * lt)
                    val tone = sin(TWO_PI * chord[k] * vib * lt) * 0.55f +
                        sin(TWO_PI * (chord[k] * 1.004f) * lt) * 0.28f +
                        sin(TWO_PI * (chord[k] * 2.0f) * lt) * 0.12f
                    s += tone * env * 0.34f
                }
            }

            out[i] = finalizeSample(s, i, totalSamples, gain = 0.78f, fadeTail = 420)
        }
        return out
    }

    /**
     * Pregunta Roja +18 / Confesión Íntima +18: suspenso carmesí oscuro con campana nocturna y eco.
     */
    fun synthesizeExtreme18QuestionSting(isCouplesMode: Boolean): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.62f).toInt()
        val out = ShortArray(totalSamples)
        val chord = if (isCouplesMode) {
            floatArrayOf(196.0f, 246.94f, 293.66f, 369.99f, 440.0f) // Gmaj7 oscuro sensual
        } else {
            floatArrayOf(164.81f, 220.0f, 246.94f, 329.63f, 466.16f) // Em(add9/b5) suspenso nocturno
        }

        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            var s = 0f

            // Latido profundo único de confesión sin censura
            if (t < 0.14f) {
                val beatEnv = sin(PI.toFloat() * (t / 0.14f)) * exp(-t * 10f)
                s += 0.75f * sin(TWO_PI * (82f - 34f * (t / 0.14f)) * t) * beatEnv
            }

            // Velo místico con campana oscura
            if (t >= 0.08f) {
                val ct = t - 0.08f
                for (k in chord.indices) {
                    val lt = ct - k * 0.03f
                    if (lt >= 0f) {
                        val env = min(1f, lt / 0.018f) * exp(-lt * 4.4f)
                        val vib = 1f + 0.0035f * sin(TWO_PI * 5.8f * lt)
                        s += (sin(TWO_PI * chord[k] * vib * lt) * 0.55f +
                            sin(TWO_PI * (chord[k] * 1.005f) * lt) * 0.25f) * env * 0.34f
                    }
                }
            }

            out[i] = finalizeSample(s, i, totalSamples, gain = 0.82f, fadeTail = 480)
        }
        return out
    }

    /**
     * Reto Extremo +18 / Pasión +18 (720 ms):
     * Doble latido subgrave + acorde carmesí ritual con shimmer dorado y cola atmosférica.
     */
    fun synthesizeExtreme18Sting(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.72f).toInt()
        val out = ShortArray(totalSamples)

        fun beatPulse(t: Float, start: Float, len: Float): Float {
            val lt = t - start
            if (lt < 0f || lt > len) return 0f
            val env = sin(PI.toFloat() * (lt / len).coerceIn(0f, 1f)) * exp(-lt * 10.5f)
            val freq = 74f - 38f * (lt / len)
            return sin(TWO_PI * freq * lt) * env
        }

        val chordFreqs = floatArrayOf(110f, 164.81f, 220f, 311.13f, 440f, 523.25f)
        val chordAmps = floatArrayOf(0.42f, 0.28f, 0.30f, 0.24f, 0.16f, 0.10f)

        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            var signal = 0f

            // Doble latido subgrave de impacto
            signal += 0.88f * beatPulse(t, 0.0f, 0.088f)
            signal += 1.05f * beatPulse(t, 0.115f, 0.115f)

            // Acorde nocturno dramático + eco cristalino desde 0.16s
            if (t >= 0.16f) {
                val ct = t - 0.16f
                val attack = min(1f, ct / 0.024f)
                val decay = exp(-ct * 3.8f)
                val env = attack * decay
                var chord = 0f
                for (k in chordFreqs.indices) {
                    val vib = 1f + 0.004f * sin(TWO_PI * 6.4f * ct)
                    chord += chordAmps[k] * sin(TWO_PI * chordFreqs[k] * vib * ct)
                    chord += (chordAmps[k] * 0.35f) * sin(TWO_PI * (chordFreqs[k] * 1.0045f) * ct)
                }
                signal += 0.72f * env * chord
            }

            out[i] = finalizeSample(signal, i, totalSamples, gain = 0.85f, fadeTail = 650)
        }
        return out
    }

    /** Risa pícara del diablito (`😈`) con eco oscuro nocturno y subgrave travieso (600 ms). */
    fun synthesizeDevilLaugh(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.60f).toInt()
        val out = ShortArray(totalSamples)
        val syllableStarts = floatArrayOf(0.0f, 0.115f, 0.23f, 0.35f)
        val syllableFreqs = floatArrayOf(355f, 305f, 260f, 215f)

        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            var s = 0f

            // Bruma grave nocturna de fondo
            val padEnv = min(1f, t / 0.04f) * exp(-t * 3.8f)
            s += 0.24f * (sin(TWO_PI * 110f * t) + 0.5f * sin(TWO_PI * 164.81f * t)) * padEnv

            // Sílabas staccato de risa
            for (k in syllableStarts.indices) {
                val lt = t - syllableStarts[k]
                if (lt in 0f..0.115f) {
                    val env = min(1f, lt / 0.012f) * exp(-lt * 20f)
                    val pitch = syllableFreqs[k] * (1f - 0.18f * (lt / 0.115f))
                    val fundamental = sin(TWO_PI * pitch * lt)
                    val overtone = 0.45f * sin(TWO_PI * (pitch * 2.02f) * lt)
                    s += (fundamental + overtone) * env * 0.90f
                }
            }

            // Eco sombrío final
            if (t >= 0.40f) {
                val et = t - 0.40f
                s += 0.22f * sin(TWO_PI * 220f * et) * exp(-et * 9.5f)
            }

            out[i] = finalizeSample(s, i, totalSamples, gain = 0.78f, fadeTail = 420)
        }
        return out
    }

    /** Dos notas cristalinas cálidas al elegir compañero manualmente en una carta. */
    fun synthesizePartnerBond(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.26f).toInt()
        val out = ShortArray(totalSamples)
        val notes = floatArrayOf(440.0f, 659.25f)
        val starts = floatArrayOf(0.0f, 0.065f)
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            var s = 0f
            for (k in notes.indices) {
                val lt = t - starts[k]
                if (lt >= 0f) {
                    val env = min(1f, lt / 0.008f) * exp(-lt * 11f)
                    s += (sin(TWO_PI * notes[k] * lt) * 0.6f +
                        sin(TWO_PI * (notes[k] * 1.5f) * lt) * 0.2f) * env * 0.55f
                }
            }
            out[i] = finalizeSample(s, i, totalSamples, gain = 0.68f, fadeTail = 220)
        }
        return out
    }

    /** Acorde dorado ascendente místico al completar un reto y sellar puntos. */
    fun synthesizeSuccessArpeggio(intensity: ChallengeIntensity, isCouplesMode: Boolean): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.48f).toInt()
        val out = ShortArray(totalSamples)
        val notes = when {
            intensity == ChallengeIntensity.PICANTE_18 -> floatArrayOf(392.0f, 493.88f, 587.33f, 783.99f, 987.77f)
            isCouplesMode -> floatArrayOf(440.0f, 554.37f, 659.25f, 880.0f)
            else -> floatArrayOf(440.0f, 523.25f, 659.25f, 783.99f)
        }
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            var s = 0f
            for (k in notes.indices) {
                val lt = t - k * 0.055f
                if (lt >= 0f) {
                    val env = min(1f, lt / 0.007f) * exp(-lt * 7.2f)
                    val tone = sin(TWO_PI * notes[k] * lt) * 0.62f +
                        sin(TWO_PI * (notes[k] * 1.003f) * lt) * 0.22f +
                        sin(TWO_PI * (notes[k] * 2.0f) * lt) * 0.14f
                    s += tone * env * 0.38f
                }
            }
            out[i] = finalizeSample(s, i, totalSamples, gain = 0.76f, fadeTail = 380)
        }
        return out
    }

    /** Brindis oscuro + impacto grave al aceptar los shots de penalización. */
    fun synthesizeShotsThud(shotsCount: Int): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.44f).toInt()
        val out = ShortArray(totalSamples)
        val clinkCount = shotsCount.coerceIn(1, 3)
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            var s = 0f

            // Tambor nocturno descendente
            if (t < 0.28f) {
                val dropEnv = min(1f, t / 0.005f) * exp(-t * 9.5f)
                val f = 138f - 82f * (t / 0.28f)
                s += 0.72f * sin(TWO_PI * f * t) * dropEnv
            }

            // Tintineos de copa de cristal escalonados según la cantidad de shots
            for (c in 0 until clinkCount) {
                val start = 0.06f + c * 0.075f
                val lt = t - start
                if (lt >= 0f) {
                    val cEnv = min(1f, lt / 0.002f) * exp(-lt * 16f)
                    val cf = 1380f + c * 190f
                    s += (sin(TWO_PI * cf * lt) * 0.6f + sin(TWO_PI * (cf * 1.51f) * lt) * 0.3f) * cEnv * 0.36f
                }
            }

            out[i] = finalizeSample(s, i, totalSamples, gain = 0.78f, fadeTail = 360)
        }
        return out
    }

    /** Suspiro etéreo descendente al pasar de turno sin sacar carta. */
    fun synthesizeTurnSkipped(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.26f).toInt()
        val out = ShortArray(totalSamples)
        val notes = floatArrayOf(523.25f, 392.0f)
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            var s = 0f
            for (k in notes.indices) {
                val lt = t - k * 0.065f
                if (lt >= 0f) {
                    val env = min(1f, lt / 0.008f) * exp(-lt * 13.5f)
                    s += 0.45f * sin(TWO_PI * notes[k] * lt) * env
                }
            }
            out[i] = finalizeSample(s, i, totalSamples, gain = 0.62f, fadeTail = 220)
        }
        return out
    }

    /** Apertura mística de la Ruleta de Castigos (+18). */
    fun synthesizeRouletteOpen(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.38f).toInt()
        val out = ShortArray(totalSamples)
        val notes = floatArrayOf(220.0f, 293.66f, 392.0f, 523.25f)
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            var s = 0f
            for (k in notes.indices) {
                val lt = t - k * 0.045f
                if (lt >= 0f) {
                    val env = min(1f, lt / 0.01f) * exp(-lt * 7.5f)
                    s += 0.38f * sin(TWO_PI * notes[k] * lt) * env
                }
            }
            out[i] = finalizeSample(s, i, totalSamples, gain = 0.70f, fadeTail = 300)
        }
        return out
    }

    /** Tick cristalino breve al pasar una división de la ruleta bajo la aguja. */
    fun synthesizeRouletteTick(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.024f).toInt()
        val out = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            val env = exp(-t * 155f)
            val click = sin(TWO_PI * 1480f * t) * 0.62f +
                sin(TWO_PI * 2280f * t) * 0.38f
            out[i] = finalizeSample(click * env, i, totalSamples, gain = 0.55f, fadeTail = 80)
        }
        return out
    }

    /** Impacto solemne + acorde dorado al detenerse la ruleta en un castigo. */
    fun synthesizePunishmentLanded(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.56f).toInt()
        val out = ShortArray(totalSamples)
        val notes = floatArrayOf(293.66f, 349.23f, 440f, 587.33f, 659.25f)
        val starts = floatArrayOf(0.0f, 0.05f, 0.105f, 0.165f, 0.22f)
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            var s = 0f
            if (t < 0.15f) {
                val thumpEnv = exp(-t * 17f)
                s += 0.65f * sin(TWO_PI * (102f - 44f * (t / 0.15f)) * t) * thumpEnv
            }
            for (n in notes.indices) {
                val lt = t - starts[n]
                if (lt >= 0f) {
                    val env = min(1f, lt / 0.01f) * exp(-lt * 6.4f)
                    s += 0.36f * sin(TWO_PI * notes[n] * lt) * env
                }
            }
            out[i] = finalizeSample(s, i, totalSamples, gain = 0.80f, fadeTail = 450)
        }
        return out
    }

    /** Fanfarria mística nocturna al coronar al ganador de la partida. */
    fun synthesizeVictoryFanfare(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.82f).toInt()
        val out = ShortArray(totalSamples)
        val notes = floatArrayOf(261.63f, 329.63f, 392.0f, 523.25f, 659.25f, 783.99f)
        val starts = floatArrayOf(0.0f, 0.07f, 0.14f, 0.22f, 0.30f, 0.38f)
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            var s = 0f
            for (k in notes.indices) {
                val lt = t - starts[k]
                if (lt >= 0f) {
                    val env = min(1f, lt / 0.012f) * exp(-lt * 4.2f)
                    val tone = sin(TWO_PI * notes[k] * lt) * 0.60f +
                        sin(TWO_PI * (notes[k] * 1.003f) * lt) * 0.22f +
                        sin(TWO_PI * (notes[k] * 2.0f) * lt) * 0.14f
                    s += tone * env * 0.34f
                }
            }
            out[i] = finalizeSample(s, i, totalSamples, gain = 0.80f, fadeTail = 600)
        }
        return out
    }

    /** Chime nocturno suave y breve (~90 ms) para interacciones entre menús. */
    fun synthesizeMenuTap(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.09f).toInt()
        val out = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            val env = min(1f, t / 0.005f) * exp(-t * 34f)
            val tone = sin(TWO_PI * 660f * t) * 0.62f +
                sin(TWO_PI * 990f * t) * 0.38f
            out[i] = finalizeSample(tone * env, i, totalSamples, gain = 0.48f, fadeTail = 160)
        }
        return out
    }

    private fun finalizeSample(
        rawSignal: Float,
        index: Int,
        totalSamples: Int,
        gain: Float,
        fadeTail: Int
    ): Short {
        val tailStart = (totalSamples - fadeTail).coerceAtLeast(0)
        val tailFade = if (index > tailStart && fadeTail > 0) {
            (totalSamples - index).toFloat() / fadeTail.toFloat()
        } else {
            1f
        }
        val shaped = tanh((rawSignal * 1.15f).toDouble()).toFloat() * tailFade
        return (shaped.coerceIn(-0.98f, 0.98f) * Short.MAX_VALUE * gain).toInt().toShort()
    }
}
