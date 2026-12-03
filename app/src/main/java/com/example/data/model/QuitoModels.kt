package com.example.data.model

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

object NameGenderDetector {
    private val femaleNames = setOf(
        "abigail", "adriana", "agustina", "ailyn", "alejandra", "alessandra", "alicia",
        "alison", "allison", "amanda", "amelia", "ana", "anabel", "anahi", "andrea",
        "angela", "angelica", "angie", "antonella", "antonia", "ariana", "ashley",
        "astrid", "barbara", "beatriz", "belen", "bertha", "bianca", "blanca", "brenda",
        "brithany", "camila", "carla", "carmen", "carolina", "catalina", "cecilia",
        "celeste", "chloe", "cintia", "clara", "claudia", "constanza", "cristina",
        "cynthia", "daniela", "dayana", "debora", "denisse", "diana", "domenica",
        "dulce", "edith", "elena", "elizabeth", "emilia", "emily", "erika", "esmeralda",
        "estefania", "estefany", "esther", "evelyn", "fabiola", "fatima", "fernanda",
        "fiorella", "florencia", "flor", "francisca", "gabriela", "gaby", "genesis",
        "georgina", "giselle", "gloria", "graciela", "guadalupe", "helen", "iliana",
        "ines", "ingrid", "irene", "isabel", "isabela", "isabella", "ivanna", "ivonne",
        "jacqueline", "janeth", "jazmin", "jennifer", "jessica", "jimena", "joanna",
        "johanna", "josselyn", "juana", "judith", "julia", "juliana", "julieta", "karen",
        "karina", "karla", "katherine", "katty", "kelly", "kendra", "kerly", "keyla",
        "kimberly", "kiara", "lara", "laura", "leidy", "leslie", "leticia", "lidia",
        "liliana", "lina", "lissette", "liz", "lizbeth", "lorena", "lourdes", "lucia",
        "luciana", "luisa", "luz", "maite", "manuela", "mar", "marcela", "margarita",
        "maria", "mariana", "maribel", "marilyn", "marisol", "marta", "martha",
        "martina", "maya", "mayra", "melanie", "melany", "melissa", "mercedes", "mia",
        "micaela", "michelle", "milagros", "mireya", "miriam", "mishell", "monica",
        "monserrat", "nadia", "natalia", "nathaly", "nayeli", "nicole", "nina", "noelia",
        "noemi", "norma", "nuria", "olga", "pamela", "paola", "patricia", "paula",
        "paulina", "pilar", "priscila", "rachel", "raquel", "rebeca", "regina", "renata",
        "rocio", "romina", "rosa", "rosario", "roxana", "ruby", "ruth", "sabrina",
        "salome", "samanta", "samantha", "sandra", "sara", "sarah", "scarlett", "selena",
        "sharon", "sheila", "silvia", "sofia", "sol", "soledad", "sonia", "stephanie",
        "susana", "tamar", "tamara", "tania", "tatiana", "teresa", "thalia", "valentina",
        "valeria", "vanessa", "veronica", "victoria", "violeta", "virginia", "viviana",
        "wendy", "ximena", "yadira", "yanina", "yasmin", "yesenia", "yessenia", "yolanda",
        "zoe", "vale"
    )

    private val maleNames = setOf(
        "aaron", "abel", "abraham", "adrian", "agustin", "alan", "alberto", "alejandro",
        "alejo", "alexander", "alfonso", "alfredo", "alonso", "alvaro", "andres", "angel",
        "anibal", "anthony", "antonio", "armando", "arturo", "augusto", "axel", "bautista",
        "benjamin", "borja", "brandon", "brayan", "bryan", "bruno", "byron", "camilo",
        "carlos", "cesar", "christian", "christopher", "claudio", "clemente", "cristian",
        "cristobal", "damian", "daniel", "dante", "dario", "david", "dennis", "diego",
        "dylan", "edgar", "edison", "eduardo", "edwin", "elias", "emiliano", "emilio",
        "enrique", "erick", "erik", "ernesto", "esteban", "fabian", "fabricio", "federico",
        "felipe", "fernando", "francisco", "franco", "franklin", "gabriel", "gael",
        "gerardo", "german", "gonzalo", "guillermo", "gustavo", "hector", "henry",
        "hernan", "hugo", "ian", "ignacio", "iker", "isaac", "ismael", "israel", "ivan",
        "jairo", "jaime", "javier", "jean", "jefferson", "jeremy", "jesus", "jhon",
        "jhonatan", "joaquin", "joel", "john", "jonathan", "jorge", "jose", "joshua",
        "josue", "juan", "julian", "julio", "kevin", "kleber", "leandro", "leonardo",
        "liam", "lorenzo", "luca", "lucas", "luis", "manuel", "marco", "marcos",
        "mariano", "mario", "marlon", "martin", "mateo", "matias", "mauricio", "max",
        "maximiliano", "michael", "miguel", "moises", "nelson", "nicolas", "noah", "noe",
        "omar", "oscar", "oswaldo", "pablo", "patricio", "paul", "pedro", "rafael",
        "ramiro", "raul", "renato", "ricardo", "richard", "roberto", "rodrigo", "ronald",
        "ruben", "salvador", "samuel", "santiago", "saul", "sebastian", "sebas", "sergio",
        "simon", "steven", "stiven", "thiago", "tomas", "vicente", "victor", "walter",
        "wilson", "xavier"
    )

    private val neutralNames = setOf(
        "alex", "andi", "andy", "ari", "charlie", "cris", "dani", "fer", "lu", "noa",
        "sam", "sasha"
    )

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
    val requiresDiceRollPartner: Boolean = false
) {
    fun promptFor(gender: PlayerGender): String = when (gender) {
        PlayerGender.FEMENINO -> promptFemale ?: prompt
        PlayerGender.MASCULINO -> promptMale ?: prompt
        PlayerGender.NEUTRO -> prompt
    }
}

data class ConsentAgreement(
    val allPlayersOver18: Boolean = false,
    val termsAccepted: Boolean = false,
    val mutualConsentConfirmed: Boolean = false
) {
    val isComplete: Boolean
        get() = allPlayersOver18 && termsAccepted && mutualConsentConfirmed
}

data class GamePreferences(
    val hapticsEnabled: Boolean = true,
    val hasAcceptedFirstLaunchConsent: Boolean = false,
    val hasSeenFirstLaunchGuide: Boolean = false,
    val githubRepoSlug: String = "",
    val totalRetosDone: Int = 0,
    val totalShotsServed: Int = 0,
    val roundsPlayed: Int = 0
)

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
