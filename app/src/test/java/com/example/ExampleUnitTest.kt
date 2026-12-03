package com.example

import com.example.data.GitHubRepoSlugParser
import com.example.data.QuitoContentCatalog
import com.example.data.model.ChallengeIntensity
import com.example.data.model.ChallengePointsCalculator
import com.example.data.model.ChallengeTargetGender
import com.example.data.model.ChallengeType
import com.example.data.model.ConsentAgreement
import com.example.data.model.NameGenderDetector
import com.example.data.model.PlayerGender
import com.example.data.model.QuitoRanks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun catalogHasAllThreeDecksGenderTargetsAndDicePartnerChallenges() {
        ChallengeIntensity.entries.forEach { intensity ->
            val list = QuitoContentCatalog.challenges.filter { it.intensity == intensity }
            val minCount = if (intensity == ChallengeIntensity.PICANTE_18) 18 else 14
            assertTrue("Expected at least $minCount cards for $intensity", list.size >= minCount)
            assertTrue(
                "Expected both PREGUNTA and RETO in $intensity",
                list.any { it.type == ChallengeType.PREGUNTA } && list.any { it.type == ChallengeType.RETO }
            )
            assertTrue(
                "Expected female-targeted card in $intensity",
                list.any { it.targetGender == ChallengeTargetGender.FEMENINO }
            )
            assertTrue(
                "Expected male-targeted card in $intensity",
                list.any { it.targetGender == ChallengeTargetGender.MASCULINO }
            )
            list.forEach { card ->
                when (intensity) {
                    ChallengeIntensity.SUAVE -> assertEquals(1, card.shotsPenalty)
                    ChallengeIntensity.INTERMEDIO -> assertEquals(2, card.shotsPenalty)
                    ChallengeIntensity.PICANTE_18 -> assertTrue(card.shotsPenalty in 3..4 && card.isAdult18)
                }
            }
        }
        val dicePartnerCards = QuitoContentCatalog.challenges.filter { it.requiresDiceRollPartner }
        assertTrue("Expected at least 10 dice-partner cards", dicePartnerCards.size >= 10)
    }

    @Test
    fun nameGenderDetectorRecognizesSpanishNamesAccurately() {
        assertEquals(PlayerGender.FEMENINO, NameGenderDetector.detect("Camila"))
        assertEquals(PlayerGender.FEMENINO, NameGenderDetector.detect("Sofía"))
        assertEquals(PlayerGender.FEMENINO, NameGenderDetector.detect("Belén"))
        assertEquals(PlayerGender.FEMENINO, NameGenderDetector.detect("Andrea"))
        assertEquals(PlayerGender.MASCULINO, NameGenderDetector.detect("Mateo"))
        assertEquals(PlayerGender.MASCULINO, NameGenderDetector.detect("Sebastián"))
        assertEquals(PlayerGender.MASCULINO, NameGenderDetector.detect("Luca"))
        assertEquals(PlayerGender.MASCULINO, NameGenderDetector.detect("Franklin"))
        assertEquals(PlayerGender.NEUTRO, NameGenderDetector.detect("Alex"))
    }

    @Test
    fun consentAgreementRequiresAllThreeConfirmations() {
        assertFalse(ConsentAgreement().isComplete)
        assertFalse(ConsentAgreement(allPlayersOver18 = true, termsAccepted = true).isComplete)
        assertTrue(
            ConsentAgreement(
                allPlayersOver18 = true,
                termsAccepted = true,
                mutualConsentConfirmed = true
            ).isComplete
        )
    }

    @Test
    fun quitoRanksProgressCorrectly() {
        assertEquals("Recién Llegado", QuitoRanks.getRankTitle(0))
        assertEquals("Alma de la Fiesta", QuitoRanks.getRankTitle(75))
        assertEquals("Leyenda de la Noche", QuitoRanks.getRankTitle(185))
    }

    @Test
    fun githubRepoParserNormalizesUrlsAndComparesVersions() {
        assertEquals("franklin/Chulla-vida", GitHubRepoSlugParser.normalize("franklin/Chulla-vida"))
        assertEquals("franklin/Chulla-vida", GitHubRepoSlugParser.normalize("https://github.com/franklin/Chulla-vida.git"))
        assertEquals("", GitHubRepoSlugParser.normalize("invalid"))

        assertTrue(GitHubRepoSlugParser.isNewerVersion("v1.1.0", "1.0"))
        assertTrue(GitHubRepoSlugParser.isNewerVersion("2.0", "1.9.5"))
        assertFalse(GitHubRepoSlugParser.isNewerVersion("v1.0.0", "1.0"))
        assertFalse(GitHubRepoSlugParser.isNewerVersion("0.9.9", "1.0"))
    }

    @Test
    fun challengePointsCalculatorScalesBalancedMatchLengthForAllGoals() {
        val goals = listOf(60, 100, 150, 180)
        goals.forEach { goal ->
            val suaveQ = ChallengePointsCalculator.pointsFor(ChallengeIntensity.SUAVE, ChallengeType.PREGUNTA, goal)
            val suaveR = ChallengePointsCalculator.pointsFor(ChallengeIntensity.SUAVE, ChallengeType.RETO, goal)
            val interQ = ChallengePointsCalculator.pointsFor(ChallengeIntensity.INTERMEDIO, ChallengeType.PREGUNTA, goal)
            val interR = ChallengePointsCalculator.pointsFor(ChallengeIntensity.INTERMEDIO, ChallengeType.RETO, goal)
            val picQ = ChallengePointsCalculator.pointsFor(ChallengeIntensity.PICANTE_18, ChallengeType.PREGUNTA, goal)
            val picR = ChallengePointsCalculator.pointsFor(ChallengeIntensity.PICANTE_18, ChallengeType.RETO, goal)

            assertTrue(suaveQ < suaveR)
            assertTrue(suaveR < interQ || suaveR == interQ)
            assertTrue(interQ < interR)
            assertTrue(interR < picQ)
            assertTrue(picQ < picR)

            // Every card type & intensity should reach the goal in roughly 5 to 11 completed turns
            listOf(suaveQ, suaveR, interQ, interR, picQ, picR).forEach { pts ->
                val turnsNeeded = kotlin.math.ceil(goal.toDouble() / pts.toDouble()).toInt()
                assertTrue(
                    "Expected $turnsNeeded turns for pts=$pts at goal=$goal to be between 4 and 11",
                    turnsNeeded in 4..11
                )
            }
        }

        assertEquals(6 to 7, ChallengePointsCalculator.pointsRangeForDeck(ChallengeIntensity.SUAVE, 60))
        assertEquals(17 to 20, ChallengePointsCalculator.pointsRangeForDeck(ChallengeIntensity.PICANTE_18, 100))
        assertEquals(31 to 37, ChallengePointsCalculator.pointsRangeForDeck(ChallengeIntensity.PICANTE_18, 180))
    }
}
