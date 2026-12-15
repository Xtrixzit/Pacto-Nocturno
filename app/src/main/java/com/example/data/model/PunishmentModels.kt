package com.example.data.model

import com.example.data.RegionalCatalog
import com.example.data.RegionalProfile
import com.example.data.RegionalStyleId
import kotlin.math.floor
import kotlin.random.Random

enum class PunishmentCategory(val badge: String) {
    PRENDA("PRENDA RÁPIDA"),
    CASTIGO("CASTIGO EXPRESS"),
    REGLA("REGLA EN MESA")
}

/**
 * Opción individual de la ruleta interactiva de castigos / prendas rápidas
 * para jugadores que pasan o fallan una carta extrema (+18).
 */
data class PunishmentSpinOption(
    val id: String,
    val wheelEmoji: String,
    val wheelShortLabel: String,
    val title: String,
    val description: String,
    val category: PunishmentCategory,
    val extraShots: Int = 0
) {
    fun resolvedTitle(
        profile: RegionalProfile = RegionalCatalog.profileFor(RegionalStyleId.GLOBAL),
        partnerName: String? = null
    ): String = interpolate(title, profile, partnerName)

    fun resolvedDescription(
        profile: RegionalProfile = RegionalCatalog.profileFor(RegionalStyleId.GLOBAL),
        partnerName: String? = null
    ): String = interpolate(description, profile, partnerName)

    private fun interpolate(
        text: String,
        profile: RegionalProfile,
        partnerName: String?
    ): String {
        val resolvedPartner = partnerName?.trim()?.takeIf { it.isNotEmpty() } ?: "tu pareja"
        return text
            .replace("{PAREJA}", resolvedPartner)
            .replace("{ZONA}", profile.partyZone)
            .replace("{FIESTA}", profile.partyWord)
            .replace("{AMIGO}", profile.friendTerm)
            .replace("{TRAGO}", profile.drinkWordSingular)
            .replace("{TRAGOS}", profile.drinkWordPlural)
    }
}

/**
 * Catálogo curado de 8 prendas rápidas y castigos intensos para la ruleta +18.
 */
object PunishmentRouletteCatalog {
    val options: List<PunishmentSpinOption> = listOf(
        PunishmentSpinOption(
            id = "pun_prenda_centro",
            wheelEmoji = "🧥",
            wheelShortLabel = "Prenda",
            title = "Prenda al Centro",
            description = "Entrega una prenda o accesorio personal (chaqueta, reloj, pulsera, cinturón o anillo) al centro de la mesa hasta que termine la partida.",
            category = PunishmentCategory.PRENDA,
            extraShots = 0
        ),
        PunishmentSpinOption(
            id = "pun_doble_confesion",
            wheelEmoji = "🥃",
            wheelShortLabel = "2 Tragos",
            title = "2 {TRAGOS} + Confesión",
            description = "Toma 2 {TRAGOS} seguidos y di en menos de 8 segundos cuál es la locura más picante que has hecho en una {FIESTA}.",
            category = PunishmentCategory.CASTIGO,
            extraShots = 2
        ),
        PunishmentSpinOption(
            id = "pun_verdad_sin_filtro",
            wheelEmoji = "🔥",
            wheelShortLabel = "Sin Filtro",
            title = "Verdad Relámpago",
            description = "El grupo elige una pregunta directa sin filtro; tienes 5 segundos para contestarla sin rodeos o pagas 2 {TRAGOS}.",
            category = PunishmentCategory.PRENDA,
            extraShots = 0
        ),
        PunishmentSpinOption(
            id = "pun_ley_silencio",
            wheelEmoji = "🤫",
            wheelShortLabel = "Silencio",
            title = "Ley del Silencio",
            description = "Durante 1 ronda completa no puedes decir 'sí', 'no' ni el nombre de nadie en la mesa. Cada error cuesta 1 {TRAGO}.",
            category = PunishmentCategory.REGLA,
            extraShots = 0
        ),
        PunishmentSpinOption(
            id = "pun_prenda_atrevida",
            wheelEmoji = "💋",
            wheelShortLabel = "Reto 15s",
            title = "Prenda Atrevida 15s",
            description = "La persona de tu derecha te pone un mini reto exprés de 15 segundos (baile corto, mirada intensa o susurro al oído).",
            category = PunishmentCategory.PRENDA,
            extraShots = 0
        ),
        PunishmentSpinOption(
            id = "pun_bartender_vip",
            wheelEmoji = "🍸",
            wheelShortLabel = "Bartender",
            title = "Bartender de Turno",
            description = "Eres el encargado oficial de servir y entregar los {TRAGOS} del grupo durante los próximos 2 turnos de la mesa.",
            category = PunishmentCategory.REGLA,
            extraShots = 0
        ),
        PunishmentSpinOption(
            id = "pun_castigo_casa",
            wheelEmoji = "⚡",
            wheelShortLabel = "Shot Extra",
            title = "Castigo de la Casa",
            description = "El azar no perdona: tómate 2 {TRAGOS} al hilo mientras el grupo hace la cuenta regresiva.",
            category = PunishmentCategory.CASTIGO,
            extraShots = 2
        ),
        PunishmentSpinOption(
            id = "pun_cambio_trono",
            wheelEmoji = "👑",
            wheelShortLabel = "Cambio",
            title = "Trono Intercambiado",
            description = "Cambia de asiento con la persona que elijas de la mesa ahora mismo y brinda con 1 {TRAGO} a su lado.",
            category = PunishmentCategory.REGLA,
            extraShots = 1
        )
    )

    val couplesOptions: List<PunishmentSpinOption> = listOf(
        PunishmentSpinOption(
            id = "cup_prenda_intima",
            wheelEmoji = "👙",
            wheelShortLabel = "Prenda",
            title = "Prenda Fuera",
            description = "Quítate una prenda o accesorio que {PAREJA} elija y quédate así durante los próximos 3 turnos.",
            category = PunishmentCategory.PRENDA,
            extraShots = 0
        ),
        PunishmentSpinOption(
            id = "cup_trago_piel",
            wheelEmoji = "🥃",
            wheelShortLabel = "2 Tragos",
            title = "2 {TRAGOS} en Piel",
            description = "Toma 2 {TRAGOS} seguidos mientras {PAREJA} apoya sus labios suavemente en tu cuello.",
            category = PunishmentCategory.CASTIGO,
            extraShots = 2
        ),
        PunishmentSpinOption(
            id = "cup_confesion_oido",
            wheelEmoji = "🔥",
            wheelShortLabel = "Al Oído",
            title = "Confesión Sin Filtro",
            description = "{PAREJA} te hace una pregunta íntima al oído; respóndela sin rodeos o pagas 2 {TRAGOS}.",
            category = PunishmentCategory.PRENDA,
            extraShots = 0
        ),
        PunishmentSpinOption(
            id = "cup_ley_contacto",
            wheelEmoji = "💋",
            wheelShortLabel = "Pegados",
            title = "Sin Soltarse",
            description = "Durante los próximos 2 turnos deben jugar abrazados o con una mano tocando la piel de {PAREJA}.",
            category = PunishmentCategory.REGLA,
            extraShots = 0
        ),
        PunishmentSpinOption(
            id = "cup_masaje_lento",
            wheelEmoji = "✨",
            wheelShortLabel = "Masaje",
            title = "Mimo de 20s",
            description = "Dale a {PAREJA} un masaje lento y sensual de 20 segundos en cuello, espalda o muslos.",
            category = PunishmentCategory.PRENDA,
            extraShots = 0
        ),
        PunishmentSpinOption(
            id = "cup_beso_prolongado",
            wheelEmoji = "❤️‍🔥",
            wheelShortLabel = "Beso 10s",
            title = "Beso de Castigo",
            description = "Dale a {PAREJA} un beso profundo y sin prisa de 10 segundos para sellar el turno.",
            category = PunishmentCategory.PRENDA,
            extraShots = 0
        ),
        PunishmentSpinOption(
            id = "cup_shot_cruzado",
            wheelEmoji = "⚡",
            wheelShortLabel = "2 Tragos",
            title = "2 {TRAGOS} Cruzados",
            description = "Toma 2 {TRAGOS} brindando a centímetros de la boca de {PAREJA} sin romper el contacto visual.",
            category = PunishmentCategory.CASTIGO,
            extraShots = 2
        ),
        PunishmentSpinOption(
            id = "cup_deseo_libre",
            wheelEmoji = "👑",
            wheelShortLabel = "Deseo",
            title = "Deseo de {PAREJA}",
            description = "{PAREJA} elige un mini reto exprés de 15 segundos a solas que debes cumplir ahora mismo.",
            category = PunishmentCategory.REGLA,
            extraShots = 0
        )
    )

    fun optionsFor(gameMode: GameMode): List<PunishmentSpinOption> = when (gameMode) {
        GameMode.FIESTA -> options
        GameMode.PAREJAS -> couplesOptions
    }
}

/**
 * Geometría determinista de la ruleta circular.
 *
 * Convención de ángulos en Canvas Compose:
 * - `0°` está a las 3 en punto, `90°` abajo (6 en punto), `270°` arriba (12 en punto, donde apunta la aguja).
 * - El segmento `i` ocupa `[i * sweep, (i + 1) * sweep)` cuando `rotationDegrees == 0f`.
 */
object PunishmentRouletteGeometry {

    fun normalizeAngle(degrees: Float): Float {
        val mod = degrees % 360f
        return if (mod < 0f) mod + 360f else mod
    }

    /** Devuelve el índice del segmento ubicado exactamente bajo la aguja superior (`270°`). */
    fun sliceIndexAtTopPointer(rotationDegrees: Float, sliceCount: Int): Int {
        if (sliceCount <= 0) return 0
        val sweep = 360f / sliceCount
        val pointerRelativeAngle = normalizeAngle(270f - rotationDegrees)
        return floor(pointerRelativeAngle / sweep).toInt().coerceIn(0, sliceCount - 1)
    }

    /**
     * Calcula el ángulo final acumulado a partir de [currentRotation] para detenerse dentro del
     * segmento [targetSliceIndex] después de [extraFullSpins] vueltas completas en el sentido elegido.
     */
    fun computeTargetRotation(
        currentRotation: Float,
        targetSliceIndex: Int,
        sliceCount: Int,
        clockwise: Boolean = true,
        extraFullSpins: Int = 5,
        subSliceFraction: Float = Random.nextDouble(0.22, 0.78).toFloat()
    ): Float {
        require(sliceCount > 0) { "sliceCount must be positive" }
        val safeIndex = targetSliceIndex.coerceIn(0, sliceCount - 1)
        val safeFraction = subSliceFraction.coerceIn(0.15f, 0.85f)
        val sweep = 360f / sliceCount
        val targetRelativeAngle = (safeIndex + safeFraction) * sweep
        val desiredMod = normalizeAngle(270f - targetRelativeAngle)
        val currentMod = normalizeAngle(currentRotation)

        return if (clockwise) {
            val deltaToDesired = normalizeAngle(desiredMod - currentMod)
            currentRotation + (extraFullSpins.coerceAtLeast(3) * 360f) + deltaToDesired
        } else {
            val deltaBack = normalizeAngle(currentMod - desiredMod)
            currentRotation - (extraFullSpins.coerceAtLeast(3) * 360f) - deltaBack
        }
    }
}
