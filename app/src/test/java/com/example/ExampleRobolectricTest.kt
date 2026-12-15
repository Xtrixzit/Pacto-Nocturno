package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.GitHubUpdateChecker
import com.example.data.UpdateCheckResult
import com.example.data.model.ChallengeIntensity
import com.example.data.model.ChallengePointsCalculator
import com.example.data.model.ChallengeTargetGender
import com.example.data.model.GameMode
import com.example.data.model.PlayerGender
import com.example.ui.GameStage
import com.example.ui.GameViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Pacto Nocturno", appName)
    }

    @Test
    fun `viewmodel covers consent guide gender filtering locked card winner goal and disclaimer`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = GameViewModel(app)

        assertEquals(GameStage.AGE_CONSENT_GATE, vm.uiState.value.stage)
        assertTrue(vm.uiState.value.players.isEmpty())
        assertFalse(vm.uiState.value.canEnterGame)

        vm.acceptAllConsentClauses()
        assertTrue(vm.uiState.value.canEnterGame)
        vm.enterGameAfterConsent()
        assertEquals(GameStage.HOW_TO_PLAY, vm.uiState.value.stage)

        vm.continueFromHowToPlay()
        assertEquals(GameStage.DICE_ORDER, vm.uiState.value.stage)

        // Cannot start card game with zero players
        vm.startCardGameWithDiceOrder()
        assertEquals(GameStage.DICE_ORDER, vm.uiState.value.stage)

        vm.addPlayer("Camila", "🔥")
        vm.addPlayer("Mateo", "🎲")
        assertEquals(2, vm.uiState.value.players.size)
        assertEquals(PlayerGender.FEMENINO, vm.uiState.value.players[0].gender)
        assertEquals(PlayerGender.MASCULINO, vm.uiState.value.players[1].gender)

        // Configure winning goal to 60 pts and start
        vm.setTargetWinnerScore(60)
        assertEquals(60, vm.uiState.value.targetWinnerScore)

        vm.startCardGameWithDiceOrder()
        assertEquals(GameStage.PICK_CARD, vm.uiState.value.stage)

        // Draw card for active player and verify gender compatibility
        vm.drawCardFromDeck(ChallengeIntensity.PICANTE_18)
        assertEquals(GameStage.REVEAL_CARD, vm.uiState.value.stage)
        val drawn = vm.uiState.value.currentCard
        assertNotNull(drawn)
        val activeGender = vm.uiState.value.activePlayer.gender
        if (activeGender == PlayerGender.FEMENINO) {
            assertNotEquals(ChallengeTargetGender.MASCULINO, drawn!!.targetGender)
        } else if (activeGender == PlayerGender.MASCULINO) {
            assertNotEquals(ChallengeTargetGender.FEMENINO, drawn!!.targetGender)
        }

        // Card is locked: cannot jump back to dice, guide, or consent, nor skip turn
        vm.openDiceLobby()
        assertEquals(GameStage.REVEAL_CARD, vm.uiState.value.stage)
        vm.advanceTurn()
        assertEquals(GameStage.REVEAL_CARD, vm.uiState.value.stage)
        vm.openConsentGate()
        assertEquals(GameStage.REVEAL_CARD, vm.uiState.value.stage)

        // Taking shots awards 0 points and advances turn
        val firstPlayerId = vm.uiState.value.activePlayer.id
        vm.declineAndDrinkShots()
        assertEquals(GameStage.PICK_CARD, vm.uiState.value.stage)
        val updatedFirst = vm.uiState.value.players.first { it.id == firstPlayerId }
        assertEquals(drawn!!.shotsPenalty, updatedFirst.shotsTaken)
        assertEquals(0, updatedFirst.score)

        vm.editPlayer(firstPlayerId, "  carlos andres  ", PlayerGender.MASCULINO)
        val edited = vm.uiState.value.players.first { it.id == firstPlayerId }
        assertEquals("Carlos Andres", edited.name)
        assertEquals(PlayerGender.MASCULINO, edited.gender)

        // Next player completes a SUAVE card and receives points scaled to 60-point goal
        val secondPlayerId = vm.uiState.value.activePlayer.id
        vm.drawCardFromDeck(ChallengeIntensity.SUAVE)
        val suaveCard = vm.uiState.value.currentCard!!
        val expectedScaledPts = ChallengePointsCalculator.pointsFor(
            intensity = suaveCard.intensity,
            type = suaveCard.type,
            targetWinnerScore = 60
        )
        vm.completeCardSuccess()
        val updatedSecond = vm.uiState.value.players.first { it.id == secondPlayerId }
        assertEquals(expectedScaledPts, updatedSecond.score)

        // Finishing manually triggers GAME_FINISHED + disclaimer notification
        vm.finishGameNow()
        assertEquals(GameStage.GAME_FINISHED, vm.uiState.value.stage)
        assertTrue(vm.uiState.value.showFinishDisclaimerDialog)
        vm.dismissFinishDisclaimerDialog()
        assertFalse(vm.uiState.value.showFinishDisclaimerDialog)
    }

    @Test
    fun `github release json detects same tag with newer build number`() {
        val checker = GitHubUpdateChecker()
        val json = """
            [
              {
                "tag_name": "v1.4",
                "name": "Pacto Nocturno v1.4",
                "body": "Actualización [build:5]",
                "draft": false,
                "html_url": "https://github.com/franklin/Pacto-Nocturno/releases/tag/v1.4",
                "assets": [
                  {
                    "name": "Pacto-Nocturno-v1.4.apk",
                    "browser_download_url": "https://github.com/franklin/Pacto-Nocturno/releases/download/v1.4/Pacto-Nocturno-v1.4.apk"
                  }
                ]
              }
            ]
        """.trimIndent()
        val res = checker.evaluateReleasesJson(
            bodyStr = json,
            slug = "franklin/Pacto-Nocturno",
            currentVersionName = "1.4",
            currentVersionCode = 4
        ) as? UpdateCheckResult.UpdateAvailable
        assertNotNull(res)
        assertEquals(
            "https://github.com/franklin/Pacto-Nocturno/releases/download/v1.4/Pacto-Nocturno-v1.4.apk",
            res!!.release.apkDownloadUrl
        )
    }

    @Test
    fun `couples mode enforces two players draws couples cards and formats partner name`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = GameViewModel(app)
        vm.acceptAllConsentClauses()
        vm.enterGameAfterConsent()
        vm.continueFromHowToPlay()

        vm.addPlayer("Camila", "🔥")
        vm.addPlayer("Mateo", "🎲")
        vm.addPlayer("Sofía", "💘")
        assertEquals(3, vm.uiState.value.players.size)

        vm.setGameMode(GameMode.PAREJAS)
        assertEquals(GameMode.PAREJAS, vm.uiState.value.gameMode)
        assertFalse(vm.uiState.value.canStartCardGame)

        vm.trimPlayersToCouple()
        assertEquals(2, vm.uiState.value.players.size)
        assertTrue(vm.uiState.value.canStartCardGame)

        // Adding a 3rd player is blocked while in Couples mode
        vm.addPlayer("Diego", "⚡")
        assertEquals(2, vm.uiState.value.players.size)

        vm.startCardGameWithDiceOrder()
        assertEquals(GameStage.PICK_CARD, vm.uiState.value.stage)

        vm.drawCardFromDeck(ChallengeIntensity.PICANTE_18)
        assertEquals(GameStage.REVEAL_CARD, vm.uiState.value.stage)
        val drawn = vm.uiState.value.currentCard
        assertNotNull(drawn)
        assertTrue(drawn!!.id.startsWith("par_p_"))
        val partnerName = vm.uiState.value.partnerPlayer!!.name
        val rendered = drawn.promptFor(
            gender = vm.uiState.value.activePlayer.gender,
            profile = vm.uiState.value.regionalProfile,
            partnerName = partnerName
        )
        assertFalse("Expected {PAREJA} to be interpolated", "{PAREJA}" in rendered)
    }
}
