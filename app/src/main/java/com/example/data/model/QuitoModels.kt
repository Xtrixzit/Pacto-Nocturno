package com.example.data.model

import com.example.data.RegionalCatalog
import com.example.data.RegionalProfile
import com.example.data.RegionalStyleId
import java.text.Normalizer

enum class PlayerGender(val label: String, val badge: String) {
    FEMENINO("Mujer", "♀"),
    MASCULINO("Hombre", "♂"),
    NEUTRO("Neutro", "✦")
}

enum class ChallengeTargetGender {
    CUALQUIERA,
    FEMENINO,
    MASCULINO
}

enum class GameMode(
    val label: String,
    val badge: String,
    val subtitle: String
) {
    FIESTA(
        label = "Modo Fiesta",
        badge = "🎉 FIESTA",
        subtitle = "Grupo (2 o más) • 120 cartas"
    ),
    PAREJAS(
        label = "Modo Parejas",
        badge = "💘 PAREJAS",
        subtitle = "Para 2 • Conocerse o reforzar relación"
    )
}

/**
 * Enfoque de la sesión en **Modo Parejas**:
 * - [MIXTO]: combina cartas para atreverse a conocerse antes de ser pareja y cartas para parejas que buscan novedad.
 * - [CONOCIENDOSE]: pensado para quienes se atreven a conocerse a fondo antes de formalizar.
 * - [YA_PAREJA]: pensado para parejas que quieren probar cosas nuevas y reforzar su relación.
 */
enum class CouplesFocus(
    val label: String,
    val badge: String,
    val shortTag: String,
    val subtitle: String
) {
    MIXTO(
        label = "Para ambos",
        badge = "✨ MIXTO",
        shortTag = "CONOCERSE Y REFORZAR",
        subtitle = "Mezcla cartas para conocerse antes de ser pareja y dinámicas para reforzar la relación."
    ),
    CONOCIENDOSE(
        label = "Antes de ser pareja",
        badge = "💫 CONOCIÉNDOSE",
        shortTag = "ANTES DE SER PAREJA",
        subtitle = "Para atreverse a conocerse mejor, descubrir química y cruzar límites antes de formalizar."
    ),
    YA_PAREJA(
        label = "Ya somos pareja",
        badge = "❤️‍🔥 YA PAREJA",
        shortTag = "PROBAR Y REFORZAR",
        subtitle = "Para salir de la rutina, probar cosas nuevas juntos y reforzar la conexión."
    )
}

enum class CouplesCardScope {
    UNIVERSAL,
    PRE_PAREJA,
    PAREJA_ESTABLE;

    fun matches(focus: CouplesFocus): Boolean = when (focus) {
        CouplesFocus.MIXTO -> true
        CouplesFocus.CONOCIENDOSE -> this == UNIVERSAL || this == PRE_PAREJA
        CouplesFocus.YA_PAREJA -> this == UNIVERSAL || this == PAREJA_ESTABLE
    }
}

/**
 * Detector automático de género gramatical a partir del primer nombre del jugador.
 *
 * Mantenimiento en caso de nombres ambiguos o mal clasificados:
 * - Añadir el nombre normalizado (minúsculas y sin tildes) a [femaleNames], [maleNames] o [neutralNames].
 * - Los jugadores también pueden corregir el chip de género manualmente en la sala y en diálogo de edición.
 */
object NameGenderDetector {
    private val femaleNames = setOf(
        "abigail", "abril", "adriana", "agustina", "ailyn", "alejandra", "alessandra", "alicia",
        "alison", "allison", "amanda", "amelia", "amparo", "ana", "anabel", "anahi", "andrea",
        "angela", "angelica", "angie", "antonella", "antonia", "ariana", "ashley", "astrid",
        "barbara", "beatriz", "belen", "bertha", "bianca", "blanca", "brenda", "brithany",
        "cami", "camila", "carla", "carmen", "carolina", "catalina", "cecilia", "celeste",
        "celia", "chloe", "cindhy", "cindy", "cinthia", "cintia", "clara", "claudia", "consuelo",
        "constanza", "cristina", "cynthia", "daniela", "danna", "dayana", "debora", "denisse",
        "diana", "dolores", "domenica", "dulce", "edith", "elena", "elizabeth", "emilia",
        "emily", "erika", "esmeralda", "estefania", "estefany", "esther", "evelyn", "fabiola",
        "fatima", "fernanda", "fiorella", "flor", "florencia", "francisca", "gabriela", "gaby",
        "genesis", "georgina", "gisela", "giselle", "gissela", "gloria", "graciela", "guadalupe",
        "heidi", "helen", "iliana", "ines", "ingrid", "irene", "isabel", "isabela", "isabella",
        "ivanna", "ivonne", "jacqueline", "janeth", "jazmin", "jennifer", "jessica", "jimena",
        "joanna", "johanna", "josselyn", "juana", "judith", "julia", "juliana", "julieta",
        "karen", "karina", "karla", "karol", "katherine", "kathy", "katty", "kelly", "kendra",
        "kerly", "keyla", "kiara", "kimberly", "lara", "laura", "leidy", "leslie", "leticia",
        "lia", "lidia", "liliana", "lina", "liseth", "lisseth", "lissette", "liz", "lizbeth",
        "lizeth", "lorena", "lourdes", "lucia", "luciana", "luisa", "luz", "maite", "majo",
        "manuela", "mar", "marcela", "margarita", "maria", "mariana", "maribel", "marilyn",
        "marisol", "marjorie", "marta", "martha", "martina", "maya", "mayra", "melanie",
        "melany", "melissa", "mercedes", "mia", "micaela", "michelle", "milagros", "mireya",
        "miriam", "mishell", "monica", "monserrat", "montserrat", "myriam", "nadia", "natalia",
        "nathaly", "nati", "nayeli", "nicole", "nina", "noelia", "noemi", "nora", "norma",
        "nuria", "olga", "pamela", "paola", "patricia", "paula", "paulette", "paulina",
        "pilar", "priscila", "rachel", "rafaela", "raquel", "rebeca", "regina", "renata",
        "rocio", "romina", "rosa", "rosario", "roxana", "ruby", "ruth", "sabrina", "salome",
        "samanta", "samantha", "sandra", "sara", "sarah", "scarlett", "selena", "sharon",
        "sheila", "silvia", "sofia", "sol", "solange", "soledad", "sonia", "steffany",
        "stephanie", "stephany", "susana", "tamar", "tamara", "tania", "tatiana", "teresa",
        "thalia", "vale", "valentina", "valeria", "vanessa", "veronica", "victoria", "violeta",
        "virginia", "viviana", "wendy", "ximena", "yadira", "yanina", "yasmin", "yesenia",
        "yessenia", "yolanda", "zoe"
    )

    private val maleNames = setOf(
        "aaron", "abel", "abraham", "adrian", "agustin", "alan", "alberto", "alejandro",
        "alejo", "alexander", "alexis", "alfonso", "alfredo", "alonso", "alvaro", "andres",
        "angel", "anibal", "anthony", "antonio", "armando", "arturo", "augusto", "axel",
        "bautista", "benjamin", "bolivar", "borja", "brandon", "brayan", "bruno", "bryan",
        "byron", "camilo", "carlos", "cesar", "christian", "christopher", "claudio", "clemente",
        "cristian", "cristobal", "damian", "daniel", "dante", "dario", "david", "denis",
        "dennis", "diego", "dylan", "edgar", "edison", "eduardo", "edwin", "elias",
        "emiliano", "emilio", "enrique", "erick", "erik", "ernesto", "esteban", "fabian",
        "fabricio", "federico", "felipe", "fernando", "francisco", "franco", "franklin",
        "gabriel", "gael", "geovanny", "gerardo", "german", "giovanny", "gonzalo", "guillermo",
        "gustavo", "hector", "henry", "hernan", "hugo", "humberto", "ian", "ignacio",
        "iker", "isaac", "ismael", "israel", "ivan", "jairo", "jaime", "javier",
        "jean", "jefferson", "jeremy", "jesus", "jhon", "jhonatan", "jhonny", "joaquin",
        "joel", "john", "jonathan", "jorge", "jose", "joshua", "josue", "juan",
        "julian", "julio", "kelvin", "kevin", "kleber", "leandro", "lenin", "leonardo",
        "liam", "lorenzo", "luca", "lucas", "luis", "manuel", "marcelo", "marco",
        "marcos", "mariano", "mario", "marlon", "martin", "mateo", "mati", "matias",
        "mauricio", "max", "maximiliano", "michael", "miguel", "moises", "nelson", "nicolas",
        "noah", "noe", "omar", "oscar", "oswaldo", "pablo", "patricio", "paul",
        "pedro", "rafael", "ramiro", "raul", "renato", "ricardo", "richard", "roberto",
        "rodrigo", "ronald", "ronny", "ruben", "salvador", "samuel", "santi", "santiago",
        "saul", "sebas", "sebastian", "sergio", "simon", "steeven", "steven", "stiven",
        "thiago", "tomas", "valentin", "vicente", "victor", "walter", "wilson", "xavier"
    )

    private val neutralNames = setOf(
        "alex", "andi", "andy", "ari", "charlie", "cris", "dani", "fer", "lu", "noa",
        "sam", "sasha"
    )

    fun formatDisplayName(rawName: String): String {
        val collapsed = rawName.trim()
            .replace(Regex("\\s+"), " ")
            .take(20)
            .trim()
        if (collapsed.isEmpty()) return ""
        return collapsed.split(" ").joinToString(" ") { word ->
            if (word.isNotEmpty() && word.first().isLowerCase()) {
                word.replaceFirstChar { it.uppercase() }
            } else {
                word
            }
        }
    }

    fun detect(rawName: String): PlayerGender {
        val firstWord = rawName.trim()
            .split(Regex("\\s+"))
            .firstOrNull()
            .orEmpty()
        if (firstWord.isEmpty()) return PlayerGender.NEUTRO

        val normalized = Normalizer.normalize(firstWord.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace(Regex("[^a-z]"), "")

        if (normalized.isEmpty()) return PlayerGender.NEUTRO
        if (normalized in neutralNames) return PlayerGender.NEUTRO
        if (normalized in femaleNames) return PlayerGender.FEMENINO
        if (normalized in maleNames) return PlayerGender.MASCULINO

        return when {
            normalized.endsWith("a") -> PlayerGender.FEMENINO
            normalized.endsWith("o") -> PlayerGender.MASCULINO
            normalized.endsWith("an") ||
                normalized.endsWith("on") ||
                normalized.endsWith("or") ||
                normalized.endsWith("el") ||
                normalized.endsWith("os") -> PlayerGender.MASCULINO
            else -> PlayerGender.NEUTRO
        }
    }
}

/**
 * Selector ponderado de pareja para retos con dados (`requiresDiceRollPartner = true`).
 *
 * Regla de negocio:
 * Cuando existen jugadores del género opuesto (Hombre <-> Mujer) y también del mismo género/neutro,
 * asigna **75% de probabilidad** ([OPPOSITE_GENDER_PROBABILITY]) al grupo de género opuesto y
 * **25%** al resto, evitando partidas repetitivas en mesas mixtas.
 */
object ChallengePartnerSelector {
    private const val OPPOSITE_GENDER_PROBABILITY = 0.75

    fun pickWeightedPartner(
        activeGender: PlayerGender,
        otherPlayers: List<Player>,
        randomRoll: Double = kotlin.random.Random.nextDouble()
    ): Player? {
        if (otherPlayers.isEmpty()) return null
        val preferredPool = when (activeGender) {
            PlayerGender.MASCULINO -> otherPlayers.filter { it.gender == PlayerGender.FEMENINO }
            PlayerGender.FEMENINO -> otherPlayers.filter { it.gender == PlayerGender.MASCULINO }
            PlayerGender.NEUTRO -> emptyList()
        }
        val fallbackPool = otherPlayers.filterNot { it in preferredPool }

        val roll = randomRoll.coerceIn(0.0, 0.999999)
        return when {
            preferredPool.isNotEmpty() && fallbackPool.isNotEmpty() -> {
                if (roll < OPPOSITE_GENDER_PROBABILITY) {
                    val idx = ((roll / OPPOSITE_GENDER_PROBABILITY) * preferredPool.size)
                        .toInt()
                        .coerceIn(0, preferredPool.lastIndex)
                    preferredPool[idx]
                } else {
                    val idx = (((roll - OPPOSITE_GENDER_PROBABILITY) / (1.0 - OPPOSITE_GENDER_PROBABILITY)) * fallbackPool.size)
                        .toInt()
                        .coerceIn(0, fallbackPool.lastIndex)
                    fallbackPool[idx]
                }
            }
            preferredPool.isNotEmpty() -> {
                val idx = (roll * preferredPool.size).toInt().coerceIn(0, preferredPool.lastIndex)
                preferredPool[idx]
            }
            else -> {
                val idx = (roll * otherPlayers.size).toInt().coerceIn(0, otherPlayers.lastIndex)
                otherPlayers[idx]
            }
        }
    }

    fun orderPartnersForDisplay(
        activeGender: PlayerGender,
        otherPlayers: List<Player>
    ): List<Player> = when (activeGender) {
        PlayerGender.MASCULINO -> otherPlayers.sortedBy {
            when (it.gender) {
                PlayerGender.FEMENINO -> 0
                PlayerGender.NEUTRO -> 1
                PlayerGender.MASCULINO -> 2
            }
        }
        PlayerGender.FEMENINO -> otherPlayers.sortedBy {
            when (it.gender) {
                PlayerGender.MASCULINO -> 0
                PlayerGender.NEUTRO -> 1
                PlayerGender.FEMENINO -> 2
            }
        }
        PlayerGender.NEUTRO -> otherPlayers
    }
}

/**
 * Selector de cartas por mazo y género del jugador.
 *
 * Regla de equilibrio para cartas **+18 (`PICANTE_18`)**:
 * Mantiene una probabilidad exacta de **50% Pregunta +18** y **50% Reto Extremo +18**,
 * reciclando de forma independiente las cartas usadas de cada tipo para que el tamaño desigual
 * de los subconjuntos nunca haga que los retos extremos salgan siempre al agotarse las preguntas.
 */
object ChallengeDeckSelector {
    fun pickChallenge(
        intensity: ChallengeIntensity,
        activeGender: PlayerGender,
        allChallenges: List<QuitoChallenge>,
        usedCardIds: MutableSet<String>,
        typeRoll: Double = kotlin.random.Random.nextDouble(),
        itemPicker: (List<QuitoChallenge>) -> QuitoChallenge? = { it.randomOrNull() }
    ): QuitoChallenge {
        val genderCompatiblePool = allChallenges.filter { card ->
            card.intensity == intensity && when (activeGender) {
                PlayerGender.FEMENINO -> card.targetGender != ChallengeTargetGender.MASCULINO
                PlayerGender.MASCULINO -> card.targetGender != ChallengeTargetGender.FEMENINO
                PlayerGender.NEUTRO -> card.targetGender == ChallengeTargetGender.CUALQUIERA
            }
        }
        val pool = genderCompatiblePool.ifEmpty {
            allChallenges.filter { it.intensity == intensity }
        }.ifEmpty { allChallenges }

        val finalSubPool = if (intensity == ChallengeIntensity.PICANTE_18) {
            val questions = pool.filter { it.type == ChallengeType.PREGUNTA }
            val dares = pool.filter { it.type == ChallengeType.RETO }
            if (questions.isNotEmpty() && dares.isNotEmpty()) {
                if (typeRoll.coerceIn(0.0, 0.999999) < 0.5) questions else dares
            } else {
                pool
            }
        } else {
            pool
        }

        val unused = finalSubPool.filterNot { it.id in usedCardIds }
        val candidates = unused.ifEmpty {
            usedCardIds.removeAll(finalSubPool.map { it.id }.toSet())
            finalSubPool
        }
        val drawn = itemPicker(candidates) ?: finalSubPool.first()
        usedCardIds.add(drawn.id)
        return drawn
    }
}

data class Player(
    val id: String,
    val name: String,
    val avatarEmoji: String,
    val gender: PlayerGender = NameGenderDetector.detect(name),
    val score: Int = 0,
    val shotsTaken: Int = 0,
    val die1: Int? = null,
    val die2: Int? = null,
    val turnOrder: Int? = null,
    val completedRetos: Int = 0,
    val failedRetos: Int = 0
) {
    val diceTotal: Int?
        get() = if (die1 != null && die2 != null) die1 + die2 else null
}

enum class ChallengeType(val label: String) {
    PREGUNTA("PREGUNTA"),
    RETO("RETO")
}

enum class ChallengeIntensity(
    val label: String,
    val deckName: String,
    val subtitle: String,
    val baseShots: Int,
    val rewardPoints: Int,
    val shotTag: String
) {
    SUAVE(
        label = "Suave",
        deckName = "Carta Azul",
        subtitle = "Para romper el hielo • 1 shot",
        baseShots = 1,
        rewardPoints = 10,
        shotTag = "1 SHOT"
    ),
    INTERMEDIO(
        label = "Intermedio",
        deckName = "Carta Verde",
        subtitle = "Temas adultos • 2 shots",
        baseShots = 2,
        rewardPoints = 15,
        shotTag = "2 SHOTS"
    ),
    PICANTE_18(
        label = "Picante +18",
        deckName = "Carta Roja +18",
        subtitle = "Retos intensos +18 • 3-4 shots",
        baseShots = 3,
        rewardPoints = 30,
        shotTag = "3-4 SHOTS"
    )
}

data class QuitoChallenge(
    val id: String,
    val type: ChallengeType,
    val intensity: ChallengeIntensity,
    val prompt: String,
    val promptFemale: String? = null,
    val promptMale: String? = null,
    val targetGender: ChallengeTargetGender = ChallengeTargetGender.CUALQUIERA,
    val shotsPenalty: Int = intensity.baseShots,
    val pointsReward: Int = intensity.rewardPoints,
    val isAdult18: Boolean = intensity == ChallengeIntensity.PICANTE_18,
    val requiresPartnerSelection: Boolean = false,
    val requiresDiceRollPartner: Boolean = false,
    val couplesScope: CouplesCardScope = CouplesCardScope.UNIVERSAL
) {
    /**
     * Construye el texto final de la carta combinando variante de género (`promptFemale` / `promptMale`)
     * e interpolando las expresiones regionales del perfil activo (`{ZONA}`, `{FIESTA}`, `{TRAGO}`, etc.)
     * y el nombre de la pareja (`{PAREJA}`) en Modo Parejas.
     */
    fun promptFor(
        gender: PlayerGender,
        profile: RegionalProfile = RegionalCatalog.profileFor(RegionalStyleId.GLOBAL),
        partnerName: String? = null
    ): String {
        val base = when (gender) {
            PlayerGender.FEMENINO -> promptFemale ?: prompt
            PlayerGender.MASCULINO -> promptMale ?: prompt
            PlayerGender.NEUTRO -> prompt
        }
        val resolvedPartner = partnerName?.trim()?.takeIf { it.isNotEmpty() } ?: "tu pareja"
        return base
            .replace("{PAREJA}", resolvedPartner)
            .replace("{ZONA}", profile.partyZone)
            .replace("{AUDIO_SALIDA}", profile.partyCallout)
            .replace("{ACENTO}", profile.accentChallenge)
            .replace("{FIESTA}", profile.partyWord)
            .replace("{AMIGO}", profile.friendTerm)
            .replace("{TRAGO}", profile.drinkWordSingular)
            .replace("{TRAGOS}", profile.drinkWordPlural)
    }
}

data class ConsentAgreement(
    val allPlayersOver18: Boolean = false,
    val termsAccepted: Boolean = false,
    val privacyPolicyAccepted: Boolean = false,
    val mutualConsentConfirmed: Boolean = false,
    val birthDayInput: String = "",
    val birthMonthInput: String = "",
    val birthYearInput: String = "",
    val isBirthDateConfirmed: Boolean = false,
    val birthDateError: String? = null,
    val minorLockUntilEpochMillis: Long = 0L,
    val isMinorBlocked: Boolean = false
) {
    val parsedBirthDay: Int?
        get() = birthDayInput.toIntOrNull()

    val parsedBirthMonth: Int?
        get() = birthMonthInput.toIntOrNull()

    val parsedBirthYear: Int?
        get() = birthYearInput.takeIf { it.length == 4 }?.toIntOrNull()

    val hasCompleteDateInputs: Boolean
        get() = birthDayInput.isNotBlank() && birthMonthInput.isNotBlank() && birthYearInput.length == 4

    fun exactAgeYears(
        referenceCal: java.util.Calendar = java.util.Calendar.getInstance()
    ): Int? {
        val day = parsedBirthDay ?: return null
        val month = parsedBirthMonth ?: return null
        val year = parsedBirthYear ?: return null

        val refYear = referenceCal.get(java.util.Calendar.YEAR)
        val refMonth = referenceCal.get(java.util.Calendar.MONTH) + 1
        val refDay = referenceCal.get(java.util.Calendar.DAY_OF_MONTH)

        if (year !in 1915..refYear) return null
        if (month !in 1..12) return null

        val isLeap = (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
        val maxDay = when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isLeap) 29 else 28
            else -> return null
        }
        if (day !in 1..maxDay) return null

        if (year == refYear && (month > refMonth || (month == refMonth && day > refDay))) {
            return null
        }

        var age = refYear - year
        if (refMonth < month || (refMonth == month && refDay < day)) {
            age--
        }
        return age.coerceAtLeast(0)
    }

    fun isAdultBirthDate(
        referenceCal: java.util.Calendar = java.util.Calendar.getInstance()
    ): Boolean {
        val age = exactAgeYears(referenceCal) ?: return false
        return age >= 18
    }

    fun isUnderageBirthDate(
        referenceCal: java.util.Calendar = java.util.Calendar.getInstance()
    ): Boolean {
        val age = exactAgeYears(referenceCal) ?: return false
        return age < 18
    }

    fun isAdultBirthYear(referenceYear: Int = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)): Boolean {
        val y = parsedBirthYear ?: return false
        return y in 1915..referenceYear && (referenceYear - y) >= 18
    }

    fun isUnderageBirthYear(referenceYear: Int = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)): Boolean {
        val y = parsedBirthYear ?: return false
        return y in 1915..referenceYear && (referenceYear - y) < 18
    }

    fun isEffectivelyMinorBlocked(nowMillis: Long = System.currentTimeMillis()): Boolean =
        isMinorBlocked || minorLockUntilEpochMillis > nowMillis

    val isComplete: Boolean
        get() = allPlayersOver18 &&
            termsAccepted &&
            privacyPolicyAccepted &&
            mutualConsentConfirmed &&
            !isEffectivelyMinorBlocked()

    companion object {
        const val MINOR_LOCK_DURATION_MS: Long = 24L * 60L * 60L * 1000L
    }
}

data class GamePreferences(
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val hasAcceptedFirstLaunchConsent: Boolean = false,
    val requireAgeCheckEveryLaunch: Boolean = false,
    val minorLockUntilEpochMillis: Long = 0L,
    val hasSeenFirstLaunchGuide: Boolean = false,
    val githubRepoSlug: String = "",
    val preferredRegionId: String = "",
    val totalRetosDone: Int = 0,
    val totalShotsServed: Int = 0,
    val roundsPlayed: Int = 0
)

/**
 * Calculadora de puntos escalados a la meta elegida (`60`, `100`, `150`, `180` pts).
 * Mantiene la duración equilibrada (~5 a 11 turnos completados por jugador) sin importar la meta.
 * Nota: Tomar shots (`declineAndDrinkShots`) siempre suma **0 puntos** por regla oficial del juego.
 */
object ChallengePointsCalculator {
    fun pointsFor(
        intensity: ChallengeIntensity,
        type: ChallengeType,
        targetWinnerScore: Int
    ): Int {
        val baseFraction = when (intensity) {
            ChallengeIntensity.SUAVE -> when (type) {
                ChallengeType.PREGUNTA -> 0.095f
                ChallengeType.RETO -> 0.115f
            }
            ChallengeIntensity.INTERMEDIO -> when (type) {
                ChallengeType.PREGUNTA -> 0.125f
                ChallengeType.RETO -> 0.155f
            }
            ChallengeIntensity.PICANTE_18 -> when (type) {
                ChallengeType.PREGUNTA -> 0.17f
                ChallengeType.RETO -> 0.205f
            }
        }
        return kotlin.math.round(targetWinnerScore * baseFraction).toInt().coerceAtLeast(3)
    }

    fun pointsRangeForDeck(
        intensity: ChallengeIntensity,
        targetWinnerScore: Int
    ): Pair<Int, Int> {
        val questionPts = pointsFor(intensity, ChallengeType.PREGUNTA, targetWinnerScore)
        val darePts = pointsFor(intensity, ChallengeType.RETO, targetWinnerScore)
        return questionPts to darePts
    }
}

object QuitoRanks {
    fun getRankTitle(score: Int): String = when {
        score >= 180 -> "Leyenda de la Noche"
        score >= 120 -> "Sin Miedo"
        score >= 70 -> "Alma de la Fiesta"
        score >= 30 -> "Buen Jugador"
        score > 0 -> "En Racha"
        else -> "Recién Llegado"
    }
}
