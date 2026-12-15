package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.GameViewModel
import com.example.ui.screens.ChullaVidaScreen
import com.example.ui.theme.ChullaVidaTheme
import com.example.ui.theme.NightObsidian

/**
 * Actividad principal de **Pacto Nocturno** (punto de entrada único de la app).
 *
 * Mantenimiento en caso de fallas:
 * - Si la barra de estado o navegación se superponen al contenido: revisar [enableEdgeToEdge]
 *   y `WindowInsets.safeDrawing` en el `Scaffold` de [ChullaVidaApp].
 * - Toda la lógica de estado y navegación de etapas ([com.example.ui.GameStage]) vive en
 *   [GameViewModel]; esta clase únicamente conecta callbacks hacia la UI Compose.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            ChullaVidaTheme {
                ChullaVidaApp()
            }
        }
    }
}

/** Contenedor raíz Compose que observa [GameViewModel.uiState] con ciclo de vida seguro. */
@Composable
fun ChullaVidaApp(
    viewModel: GameViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = NightObsidian,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        ChullaVidaScreen(
            state = state,
            onSetAge18Confirmed = viewModel::setAge18Confirmed,
            onSetTermsAccepted = viewModel::setTermsAccepted,
            onSetPrivacyPolicyAccepted = viewModel::setPrivacyPolicyAccepted,
            onSetMutualConsentConfirmed = viewModel::setMutualConsentConfirmed,
            onSetBirthDayInput = viewModel::setBirthDayInput,
            onSetBirthMonthInput = viewModel::setBirthMonthInput,
            onSetBirthYearInput = viewModel::setBirthYearInput,
            onConfirmBirthDate = { viewModel.confirmBirthDate() },
            onEditBirthDate = viewModel::editBirthDateAgain,
            onReportMinorDetected = viewModel::reportMinorDetected,
            onResetMinorBlock = viewModel::resetMinorBlock,
            onAcceptAllClauses = viewModel::acceptAllConsentClauses,
            onEnterGameAfterConsent = viewModel::enterGameAfterConsent,
            onContinueFromHowToPlay = viewModel::continueFromHowToPlay,
            onOpenHowToPlay = viewModel::openHowToPlay,
            onOpenConsentGate = viewModel::openConsentGate,
            onRollPlayerDice = viewModel::rollDiceForPlayer,
            onRollAllDice = viewModel::rollDiceForAllPlayers,
            onStartCardGame = viewModel::startCardGameWithDiceOrder,
            onSelectGameMode = viewModel::setGameMode,
            onSelectCouplesFocus = viewModel::setCouplesFocus,
            onTrimPlayersToCouple = viewModel::trimPlayersToCouple,
            onOpenDiceLobby = viewModel::openDiceLobby,
            onClearDiceRolls = viewModel::clearDiceRolls,
            onDrawCard = viewModel::drawCardFromDeck,
            onRollChallengePartnerDice = viewModel::rollDiceForChallengePartner,
            onSelectPartner = viewModel::selectPartner,
            onCompleteCardSuccess = viewModel::completeCardSuccess,
            onDeclineAndDrinkShots = viewModel::declineAndDrinkShots,
            onOpenPunishmentRoulette = viewModel::openPunishmentRoulette,
            onDismissPunishmentRoulette = viewModel::dismissPunishmentRoulette,
            onPunishmentSpinLanded = viewModel::recordPunishmentSpinResult,
            onConfirmPunishment = viewModel::confirmPunishmentAndAdvanceTurn,
            onNextPlayer = viewModel::advanceTurn,
            onAddPlayer = viewModel::addPlayer,
            onEditPlayer = viewModel::editPlayer,
            onUpdatePlayerGender = viewModel::updatePlayerGender,
            onRemovePlayer = viewModel::removePlayer,
            onResetScores = viewModel::resetScoresAndShots,
            onSetHaptics = viewModel::setHapticsEnabled,
            onSetSound = viewModel::setSoundEnabled,
            onSetRequireAgeCheckEveryLaunch = viewModel::setRequireAgeCheckEveryLaunch,
            onSaveGithubRepo = viewModel::saveGithubRepoAndCheck,
            onCheckUpdates = { viewModel.checkForAppUpdates() },
            onDismissUpdateNotice = viewModel::dismissUpdateNotice,
            onSetTargetWinnerScore = viewModel::setTargetWinnerScore,
            onFinishGameNow = viewModel::finishGameNow,
            onDismissFinishDisclaimer = viewModel::dismissFinishDisclaimerDialog,
            onPlayAgain = viewModel::playAgainSamePlayers,
            onDetectLocationByGps = viewModel::detectLocationByGps,
            onLocationPermissionResult = viewModel::onLocationPermissionResult,
            onSelectRegionStyle = viewModel::selectRegionStyle,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
