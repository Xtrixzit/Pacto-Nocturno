package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LocalBar
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.audio.ImmersiveFeedbackManager
import com.example.data.CouplesContentCatalog
import com.example.data.QuitoContentCatalog
import com.example.data.RegionalProfile
import com.example.data.RegionalStyleId
import com.example.data.UpdateCheckResult
import com.example.data.model.ChallengeIntensity
import com.example.data.model.ChallengePartnerSelector
import com.example.data.model.ChallengePointsCalculator
import com.example.data.model.ChallengeType
import com.example.data.model.CouplesFocus
import com.example.data.model.GameMode
import com.example.data.model.NameGenderDetector
import com.example.data.model.Player
import com.example.data.model.PlayerGender
import com.example.data.model.PunishmentSpinOption
import com.example.data.model.QuitoChallenge
import com.example.ui.ChullaVidaUiState
import com.example.ui.GameStage
import com.example.ui.components.AddPlayerDialog
import com.example.ui.components.AnimatedMenuEntrance
import com.example.ui.components.ChullaVidaBoxHeader
import com.example.ui.components.CouplesModeActiveBanner
import com.example.ui.components.DeckSelectionAnimationOverlay
import com.example.ui.components.DieFace
import com.example.ui.components.EditPlayerDialog
import com.example.ui.components.ChallengeDeckCardShell
import com.example.ui.components.ChallengeDeckEmblem
import com.example.ui.components.Extreme18AlertPill
import com.example.ui.components.Extreme18BackdropEffects
import com.example.ui.components.Extreme18CardSheenOverlay
import com.example.ui.components.Extreme18DevilLaughIntro
import com.example.ui.components.GameModeSelectorCard
import com.example.ui.components.MenuSheenGlowOverlay
import com.example.ui.components.NocturnalActionPill
import com.example.ui.components.NocturnalAmbientBackdrop
import com.example.ui.components.NocturnalBadgePill
import com.example.ui.components.NocturnalSelectablePill
import com.example.ui.components.PrivacyPolicyDialog
import com.example.ui.components.PunishmentRouletteDialog
import com.example.ui.components.QuickInstructionsDialog
import com.example.ui.components.QuickTurnInstructionsCard
import com.example.ui.components.RegionStylePickerDialog
import com.example.ui.components.ScoreboardModalSheet
import com.example.ui.components.SpringActionButtonContainer
import com.example.ui.components.StackedDeckCardFrame
import com.example.ui.components.TermsAndConditionsDialog
import com.example.ui.components.UpdateAvailableDialog
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DeckBlue
import com.example.ui.theme.DeckGreen
import com.example.ui.theme.DeckRed
import com.example.ui.theme.DustyRoseText
import com.example.ui.theme.ExitoVerde
import com.example.ui.theme.InkBlack
import com.example.ui.theme.NightObsidian
import com.example.ui.theme.PearlText
import com.example.ui.theme.QuitoGold
import com.example.ui.theme.RoseContainerDark
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.VelvetBorder
import com.example.ui.theme.VelvetBurgundy
import com.example.ui.theme.VelvetWineElevated
import com.example.ui.theme.VelvetWineSurface

/**
 * Pantalla principal de **Pacto Nocturno**.
 *
 * Mantenimiento en caso de fallas de UI / navegación:
 * - Si el botón "Atrás" del sistema permite escapar de una carta revelada: verificar el
 *   `BackHandler` para [GameStage.REVEAL_CARD].
 * - Los `testTag` en botones y tarjetas deben conservarse estables para pruebas Compose/Robolectric.
 */
@Composable
fun ChullaVidaScreen(
    state: ChullaVidaUiState,
    onSetAge18Confirmed: (Boolean) -> Unit,
    onSetTermsAccepted: (Boolean) -> Unit,
    onSetPrivacyPolicyAccepted: (Boolean) -> Unit = {},
    onSetMutualConsentConfirmed: (Boolean) -> Unit,
    onSetBirthDayInput: (String) -> Unit = {},
    onSetBirthMonthInput: (String) -> Unit = {},
    onSetBirthYearInput: (String) -> Unit = {},
    onConfirmBirthDate: () -> Unit = {},
    onEditBirthDate: () -> Unit = {},
    onReportMinorDetected: () -> Unit = {},
    onResetMinorBlock: () -> Unit = {},
    onAcceptAllClauses: () -> Unit,
    onEnterGameAfterConsent: () -> Unit,
    onContinueFromHowToPlay: () -> Unit,
    onOpenHowToPlay: () -> Unit,
    onOpenConsentGate: () -> Unit,
    onRollPlayerDice: (String) -> Unit,
    onRollAllDice: () -> Unit,
    onStartCardGame: () -> Unit,
    onSelectGameMode: (GameMode) -> Unit = {},
    onSelectCouplesFocus: (CouplesFocus) -> Unit = {},
    onTrimPlayersToCouple: () -> Unit = {},
    onOpenDiceLobby: () -> Unit,
    onClearDiceRolls: () -> Unit,
    onDrawCard: (ChallengeIntensity) -> Unit,
    onRollChallengePartnerDice: () -> Unit,
    onSelectPartner: (String) -> Unit,
    onCompleteCardSuccess: () -> Unit,
    onDeclineAndDrinkShots: () -> Unit,
    onOpenPunishmentRoulette: () -> Unit = {},
    onDismissPunishmentRoulette: () -> Unit = {},
    onPunishmentSpinLanded: (PunishmentSpinOption) -> Unit = {},
    onConfirmPunishment: () -> Unit = {},
    onNextPlayer: () -> Unit,
    onAddPlayer: (String, String, PlayerGender?) -> Unit,
    onEditPlayer: (String, String, PlayerGender) -> Unit,
    onUpdatePlayerGender: (String, PlayerGender) -> Unit,
    onRemovePlayer: (String) -> Unit,
    onResetScores: () -> Unit,
    onSetHaptics: (Boolean) -> Unit,
    onSetSound: (Boolean) -> Unit = {},
    onSetRequireAgeCheckEveryLaunch: (Boolean) -> Unit = {},
    onSaveGithubRepo: (String) -> Unit,
    onCheckUpdates: () -> Unit,
    onDismissUpdateNotice: () -> Unit,
    onSetTargetWinnerScore: (Int) -> Unit,
    onFinishGameNow: () -> Unit,
    onDismissFinishDisclaimer: () -> Unit,
    onPlayAgain: () -> Unit,
    onDetectLocationByGps: () -> Unit,
    onLocationPermissionResult: (Boolean) -> Unit,
    onSelectRegionStyle: (RegionalStyleId?) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    val feedbackManager = remember(context) { ImmersiveFeedbackManager(context.applicationContext) }
    DisposableEffect(feedbackManager) {
        onDispose { feedbackManager.release() }
    }
    var showAddPlayerDialog by remember { mutableStateOf(false) }
    var editingPlayer by remember { mutableStateOf<Player?>(null) }
    var showScoreboardSheet by remember { mutableStateOf(false) }
    var showRegionDialog by remember { mutableStateOf(false) }
    var showPrivacyPolicyDialog by remember { mutableStateOf(false) }
    var showTermsConditionsDialog by remember { mutableStateOf(false) }
    var showQuickInstructionsDialog by remember { mutableStateOf(false) }
    var pendingDrawIntensity by remember { mutableStateOf<ChallengeIntensity?>(null) }
    var hasAutoRequestedLocation by remember { mutableStateOf(false) }
    var lastFeedbackCardKey by rememberSaveable { mutableStateOf<String?>(null) }
    var lastDevilIntroKey by rememberSaveable { mutableStateOf<String?>(null) }
    var completedDevilIntroKey by rememberSaveable { mutableStateOf<String?>(null) }
    var wasRollingDice by remember { mutableStateOf(false) }
    var wasRollingChallengeDice by remember { mutableStateOf(false) }
    var previousStage by remember { mutableStateOf(state.stage) }

    LaunchedEffect(state.stage) {
        if (state.stage != GameStage.PICK_CARD) {
            pendingDrawIntensity = null
        }
        if (previousStage != GameStage.GAME_FINISHED && state.stage == GameStage.GAME_FINISHED) {
            feedbackManager.onGameVictory(
                soundEnabled = state.preferences.soundEnabled,
                hapticsEnabled = state.preferences.hapticsEnabled
            )
        }
        previousStage = state.stage
    }

    LaunchedEffect(state.isRollingDice) {
        if (state.isRollingDice) {
            wasRollingDice = true
            var tickStep = 0
            while (true) {
                kotlinx.coroutines.delay(75L)
                feedbackManager.onDiceTick(
                    stepSeed = tickStep++,
                    soundEnabled = state.preferences.soundEnabled,
                    hapticsEnabled = state.preferences.hapticsEnabled,
                    isPartnerDice = false
                )
            }
        } else if (wasRollingDice) {
            wasRollingDice = false
            if (state.stage == GameStage.DICE_ORDER && state.players.any { it.diceTotal != null }) {
                feedbackManager.onDiceLanded(
                    soundEnabled = state.preferences.soundEnabled,
                    hapticsEnabled = state.preferences.hapticsEnabled,
                    isPartnerDice = false,
                    allPlayersReady = state.allPlayersRolledDice
                )
            }
        }
    }

    LaunchedEffect(state.isRollingChallengeDice) {
        if (state.isRollingChallengeDice) {
            wasRollingChallengeDice = true
            var tickStep = 0
            while (true) {
                kotlinx.coroutines.delay(70L)
                feedbackManager.onDiceTick(
                    stepSeed = tickStep++,
                    soundEnabled = state.preferences.soundEnabled,
                    hapticsEnabled = state.preferences.hapticsEnabled,
                    isPartnerDice = true
                )
            }
        } else if (wasRollingChallengeDice) {
            wasRollingChallengeDice = false
            if (state.stage == GameStage.REVEAL_CARD && state.challengeDicePartnerId != null) {
                feedbackManager.onDiceLanded(
                    soundEnabled = state.preferences.soundEnabled,
                    hapticsEnabled = state.preferences.hapticsEnabled,
                    isPartnerDice = true,
                    allPlayersReady = true
                )
            }
        }
    }

    val activeRevealCard = if (state.stage == GameStage.REVEAL_CARD) state.currentCard else null
    val activeRevealKey = activeRevealCard?.let {
        "${it.id}:${state.activePlayer.id}:${state.preferences.roundsPlayed}"
    }
    val isActiveExtremeDare = activeRevealCard?.let {
        (it.isAdult18 || it.intensity == ChallengeIntensity.PICANTE_18) &&
            it.type == com.example.data.model.ChallengeType.RETO
    } == true
    val showDevilIntro = isActiveExtremeDare && activeRevealKey != null && completedDevilIntroKey != activeRevealKey

    LaunchedEffect(state.stage, activeRevealKey, showDevilIntro) {
        val revealed = activeRevealCard
        val cardKey = activeRevealKey
        if (state.stage == GameStage.REVEAL_CARD && revealed != null && cardKey != null) {
            if (showDevilIntro) {
                if (lastDevilIntroKey != cardKey) {
                    lastDevilIntroKey = cardKey
                    feedbackManager.onExtremeDevilLaugh(
                        soundEnabled = state.preferences.soundEnabled,
                        hapticsEnabled = state.preferences.hapticsEnabled
                    )
                }
                kotlinx.coroutines.delay(1350L)
                completedDevilIntroKey = cardKey
            } else if (lastFeedbackCardKey != cardKey) {
                lastFeedbackCardKey = cardKey
                feedbackManager.onCardRevealed(
                    card = revealed,
                    soundEnabled = state.preferences.soundEnabled,
                    hapticsEnabled = state.preferences.hapticsEnabled,
                    isCouplesMode = state.isCouplesMode
                )
            }
        } else {
            lastFeedbackCardKey = null
            lastDevilIntroKey = null
            completedDevilIntroKey = null
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onLocationPermissionResult(granted)
    }

    val requestGpsOrDetect = {
        if (state.hasLocationPermission) {
            onDetectLocationByGps()
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    // Política Google Play: solo detectar ubicación en segundo/primer plano automáticamente si el
    // usuario ya otorgó el permiso antes; nunca lanzar el diálogo del sistema sin acción del usuario.
    LaunchedEffect(state.stage, state.hasLocationPermission, state.preferences.preferredRegionId) {
        if (state.stage == GameStage.DICE_ORDER &&
            !hasAutoRequestedLocation &&
            state.hasLocationPermission &&
            state.preferences.preferredRegionId.isBlank()
        ) {
            hasAutoRequestedLocation = true
            if (state.detectedPlaceLabel == null && !state.isDetectingLocation) {
                onDetectLocationByGps()
            }
        }
    }

    val availableRelease = if (BuildConfig.ENABLE_GITHUB_APK_UPDATES) {
        (state.updateCheckResult as? UpdateCheckResult.UpdateAvailable)?.release
    } else null
    if (availableRelease != null && !state.updateBannerDismissed) {
        UpdateAvailableDialog(
            release = availableRelease,
            appTitle = state.regionalProfile.displayTitle,
            onDismiss = onDismissUpdateNotice,
            onOpenDownload = { url -> openExternalUrl(context, url) }
        )
    }

    if (showPrivacyPolicyDialog) {
        PrivacyPolicyDialog(
            onDismiss = { showPrivacyPolicyDialog = false }
        )
    }

    if (showTermsConditionsDialog) {
        TermsAndConditionsDialog(
            onDismiss = { showTermsConditionsDialog = false }
        )
    }

    if (showQuickInstructionsDialog) {
        QuickInstructionsDialog(
            regionalProfile = state.regionalProfile,
            isCouplesMode = state.isCouplesMode,
            couplesFocus = state.couplesFocus,
            onDismiss = { showQuickInstructionsDialog = false }
        )
    }

    if (showRegionDialog) {
        RegionStylePickerDialog(
            currentProfile = state.regionalProfile,
            detectedPlaceLabel = state.detectedPlaceLabel,
            isDetectingLocation = state.isDetectingLocation,
            isAutoGpsActive = state.preferences.preferredRegionId.isBlank(),
            onRequestGpsDetect = requestGpsOrDetect,
            onSelectRegion = { selectedId -> onSelectRegionStyle(selectedId) },
            onDismiss = { showRegionDialog = false }
        )
    }

    if (state.showFinishDisclaimerDialog) {
        FinishDisclaimerDialog(
            state = state,
            onDismiss = onDismissFinishDisclaimer
        )
    }

    if (showAddPlayerDialog) {
        AddPlayerDialog(
            onDismiss = { showAddPlayerDialog = false },
            onAddPlayer = onAddPlayer
        )
    }

    editingPlayer?.let { targetPlayer ->
        EditPlayerDialog(
            player = targetPlayer,
            onDismiss = { editingPlayer = null },
            onSave = { updatedName, updatedGender ->
                onEditPlayer(targetPlayer.id, updatedName, updatedGender)
            }
        )
    }

    if (showScoreboardSheet) {
        ScoreboardModalSheet(
            state = state,
            onDismiss = { showScoreboardSheet = false },
            onRemovePlayer = onRemovePlayer,
            onResetScores = onResetScores,
            onSetHaptics = onSetHaptics,
            onSetSound = onSetSound,
            onSetRequireAgeCheckEveryLaunch = onSetRequireAgeCheckEveryLaunch,
            onOpenTermsAndConsent = onOpenConsentGate,
            onOpenPrivacyPolicy = { showPrivacyPolicyDialog = true },
            onOpenTermsAndConditions = { showTermsConditionsDialog = true },
            onSaveGithubRepo = onSaveGithubRepo,
            onCheckUpdates = onCheckUpdates,
            onOpenReleaseUrl = { url -> openExternalUrl(context, url) }
        )
    }

    if (state.showPunishmentRoulette) {
        PunishmentRouletteDialog(
            activePlayer = state.activePlayer,
            regionalProfile = state.regionalProfile,
            selectedPunishment = state.selectedPunishment,
            gameMode = state.gameMode,
            partnerName = state.partnerPlayer?.name,
            onWheelTick = {
                feedbackManager.onRouletteTick(
                    soundEnabled = state.preferences.soundEnabled,
                    hapticsEnabled = state.preferences.hapticsEnabled
                )
            },
            onSpinLanded = { option ->
                feedbackManager.onRouletteLanded(
                    soundEnabled = state.preferences.soundEnabled,
                    hapticsEnabled = state.preferences.hapticsEnabled
                )
                onPunishmentSpinLanded(option)
            },
            onConfirmPunishment = {
                feedbackManager.onCardCompleted(
                    soundEnabled = state.preferences.soundEnabled,
                    hapticsEnabled = state.preferences.hapticsEnabled,
                    intensity = state.currentCard?.intensity ?: ChallengeIntensity.PICANTE_18,
                    isCouplesMode = state.isCouplesMode
                )
                onConfirmPunishment()
            },
            onDismiss = onDismissPunishmentRoulette
        )
    }

    val isMinorLocked = state.consentAgreement.isEffectivelyMinorBlocked()

    when (state.stage) {
        GameStage.AGE_CONSENT_GATE -> {
            if (isMinorLocked) {
                BackHandler(enabled = true) { }
            }
        }
        GameStage.HOW_TO_PLAY -> {
            if (state.players.isNotEmpty()) {
                BackHandler(onBack = onContinueFromHowToPlay)
            }
        }
        GameStage.DICE_ORDER -> {
            BackHandler(onBack = onOpenHowToPlay)
        }
        GameStage.PICK_CARD -> BackHandler(onBack = onOpenDiceLobby)
        // Una vez elegida la carta, el jugador no puede volver atrás a ver el resto de cartas
        GameStage.REVEAL_CARD -> BackHandler(enabled = true) { }
        GameStage.GAME_FINISHED -> BackHandler(onBack = onPlayAgain)
    }

    val sensualNightBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF280814),
                NightObsidian,
                Color(0xFF1A050D)
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(sensualNightBrush),
        contentAlignment = Alignment.TopCenter
    ) {
        NocturnalAmbientBackdrop(
            intenseAccent = state.stage == GameStage.REVEAL_CARD || state.stage == GameStage.GAME_FINISHED,
            couplesAccent = state.isCouplesMode
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
        ) {
            TopUtilityBar(
                stage = state.stage,
                titleText = state.regionalProfile.shortTitle,
                totalShots = state.players.sumOf { it.shotsTaken },
                hasUpdateAvailable = availableRelease != null,
                actionsLocked = state.stage == GameStage.AGE_CONSENT_GATE && isMinorLocked,
                onLeftAction = {
                    feedbackManager.onMenuTap(
                        soundEnabled = state.preferences.soundEnabled,
                        hapticsEnabled = state.preferences.hapticsEnabled
                    )
                    when (state.stage) {
                        GameStage.AGE_CONSENT_GATE -> Unit
                        GameStage.HOW_TO_PLAY -> onContinueFromHowToPlay()
                        GameStage.DICE_ORDER -> onOpenHowToPlay()
                        GameStage.PICK_CARD -> onOpenDiceLobby()
                        GameStage.REVEAL_CARD -> Unit
                        GameStage.GAME_FINISHED -> onPlayAgain()
                    }
                },
                onTitleClick = {
                    if (state.stage != GameStage.REVEAL_CARD && !(state.stage == GameStage.AGE_CONSENT_GATE && isMinorLocked)) {
                        feedbackManager.onMenuTap(
                            soundEnabled = state.preferences.soundEnabled,
                            hapticsEnabled = state.preferences.hapticsEnabled
                        )
                        showRegionDialog = true
                    }
                },
                onOpenScoreboard = {
                    if (!(state.stage == GameStage.AGE_CONSENT_GATE && isMinorLocked)) {
                        feedbackManager.onMenuTap(
                            soundEnabled = state.preferences.soundEnabled,
                            hapticsEnabled = state.preferences.hapticsEnabled
                        )
                        showScoreboardSheet = true
                    }
                }
            )

            AnimatedContent(
                targetState = state.stage,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = {
                    (fadeIn(tween(200)) +
                        slideInVertically(tween(215, easing = FastOutSlowInEasing)) { it / 24 } +
                        scaleIn(initialScale = 0.972f, animationSpec = tween(210))) togetherWith
                        (fadeOut(tween(135)) +
                            scaleOut(targetScale = 0.986f, animationSpec = tween(135)))
                },
                label = "menu_stage_transition"
            ) { targetStage ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (targetStage) {
                        GameStage.AGE_CONSENT_GATE -> {
                            item {
                                AgeConsentGateSection(
                                    state = state,
                                    onSetAge18Confirmed = { checked ->
                                        feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                        onSetAge18Confirmed(checked)
                                    },
                                    onSetTermsAccepted = { checked ->
                                        feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                        onSetTermsAccepted(checked)
                                    },
                                    onSetPrivacyPolicyAccepted = { checked ->
                                        feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                        onSetPrivacyPolicyAccepted(checked)
                                    },
                                    onSetMutualConsentConfirmed = { checked ->
                                        feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                        onSetMutualConsentConfirmed(checked)
                                    },
                                    onSetBirthDayInput = onSetBirthDayInput,
                                    onSetBirthMonthInput = onSetBirthMonthInput,
                                    onSetBirthYearInput = onSetBirthYearInput,
                                    onConfirmBirthDate = {
                                        feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                        onConfirmBirthDate()
                                    },
                                    onEditBirthDate = {
                                        feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                        onEditBirthDate()
                                    },
                                    onReportMinorDetected = {
                                        feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                        onReportMinorDetected()
                                    },
                                    onResetMinorBlock = {
                                        feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                        onResetMinorBlock()
                                    },
                                    onAcceptAllClauses = {
                                        feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                        onAcceptAllClauses()
                                    },
                                    onEnterGame = {
                                        feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                        if (state.preferences.hapticsEnabled) {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        }
                                        onEnterGameAfterConsent()
                                    },
                                    onOpenPrivacyPolicy = {
                                        feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                        showPrivacyPolicyDialog = true
                                    },
                                    onOpenTermsAndConditions = {
                                        feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                        showTermsConditionsDialog = true
                                    }
                                )
                            }
                        }

                        GameStage.HOW_TO_PLAY -> {
                            item {
                                HowToPlaySection(
                                    hasPlayersInRoom = state.players.isNotEmpty(),
                                    regionalProfile = state.regionalProfile,
                                    detectedPlaceLabel = state.detectedPlaceLabel,
                                    onContinueToDice = {
                                        feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                        if (state.preferences.hapticsEnabled) {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        }
                                        onContinueFromHowToPlay()
                                    }
                                )
                            }
                        }

                        GameStage.DICE_ORDER -> {
                            item {
                                AnimatedMenuEntrance(menuKey = GameStage.DICE_ORDER, index = 0) {
                                    ChullaVidaBoxHeader(
                                        regionalProfile = state.regionalProfile,
                                        detectedPlaceLabel = state.detectedPlaceLabel,
                                        onRegionClick = {
                                            feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                            showRegionDialog = true
                                        }
                                    )
                                }
                            }

                            item {
                                AnimatedMenuEntrance(menuKey = GameStage.DICE_ORDER, index = 1) {
                                    RegionalGpsBannerCard(
                                        regionalProfile = state.regionalProfile,
                                        detectedPlaceLabel = state.detectedPlaceLabel,
                                        hasLocationPermission = state.hasLocationPermission,
                                        isDetectingLocation = state.isDetectingLocation,
                                        locationStatusText = state.locationStatusText,
                                        onDetectGps = requestGpsOrDetect,
                                        onOpenRegionPicker = {
                                            feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                            showRegionDialog = true
                                        }
                                    )
                                }
                            }

                            if (availableRelease != null) {
                                item {
                                    AnimatedMenuEntrance(menuKey = GameStage.DICE_ORDER, index = 1) {
                                        UpdateAvailableBannerCard(
                                            release = availableRelease,
                                            onDownloadClick = { openExternalUrl(context, availableRelease.preferredOpenUrl) }
                                        )
                                    }
                                }
                            }

                            item {
                                AnimatedMenuEntrance(menuKey = GameStage.DICE_ORDER, index = 2) {
                                    GameModeSelectorCard(
                                        selectedMode = state.gameMode,
                                        playerCount = state.players.size,
                                        onSelectMode = { mode ->
                                            feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                            onSelectGameMode(mode)
                                        },
                                        onTrimToCouple = {
                                            feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                            onTrimPlayersToCouple()
                                        },
                                        selectedCouplesFocus = state.couplesFocus,
                                        onSelectCouplesFocus = { focus ->
                                            feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                            onSelectCouplesFocus(focus)
                                        }
                                    )
                                }
                            }

                            item {
                                AnimatedMenuEntrance(menuKey = GameStage.DICE_ORDER, index = 3) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = if (state.isCouplesMode) {
                                                "1. Jugadores y turno inicial (${state.players.size}/2)"
                                            } else {
                                                "1. Jugadores y números con dados"
                                            },
                                            style = MaterialTheme.typography.headlineLarge,
                                            color = PearlText
                                        )
                                        Text(
                                            text = if (state.isCouplesMode) {
                                                "Agrega 2 personas (antes de ser pareja o ya en relación). Detectamos el género para adaptar cada pregunta y reto entre ustedes."
                                            } else {
                                                "Reconocemos el género del nombre para adaptar las cartas. Tiren los dados para decidir el número de cada jugador (#1, #2, #3...) y su turno."
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = DustyRoseText
                                        )
                                    }
                                }
                            }

                            item {
                                AnimatedMenuEntrance(menuKey = GameStage.DICE_ORDER, index = 4) {
                                    InlineAddPlayerCard(
                                        isCouplesMode = state.isCouplesMode,
                                        currentPlayerCount = state.players.size,
                                        onAddPlayer = { playerName, emoji, gender ->
                                            feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                            onAddPlayer(playerName, emoji, gender)
                                        }
                                    )
                                }
                            }

                            if (state.players.isNotEmpty()) {
                                item {
                                    AnimatedMenuEntrance(menuKey = GameStage.DICE_ORDER, index = 5) {
                                        SpringActionButtonContainer(
                                            pulseWhenReady = !state.allPlayersRolledDice && !state.isRollingDice,
                                            modifier = Modifier.fillMaxWidth()
                                        ) { interactionSource ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Button(
                                                    onClick = {
                                                        feedbackManager.onDiceRolled(
                                                            soundEnabled = state.preferences.soundEnabled,
                                                            hapticsEnabled = state.preferences.hapticsEnabled
                                                        )
                                                        onRollAllDice()
                                                    },
                                                    enabled = !state.isRollingDice,
                                                    interactionSource = interactionSource,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(52.dp)
                                                        .testTag("roll_all_dice_button"),
                                                    shape = RoundedCornerShape(16.dp),
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = QuitoGold,
                                                        contentColor = InkBlack
                                                    )
                                                ) {
                                                    Icon(Icons.Rounded.Casino, contentDescription = null)
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = if (state.allPlayersRolledDice) "Re-tirar todos" else "Tirar dados por todos",
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                AnimatedVisibility(visible = state.statusBanner != null) {
                                    StatusPillBanner(message = state.statusBanner.orEmpty())
                                }
                            }

                            if (state.players.isEmpty()) {
                                item {
                                    AnimatedMenuEntrance(menuKey = GameStage.DICE_ORDER, index = 5) {
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(18.dp),
                                            color = VelvetWineSurface,
                                            border = BorderStroke(1.dp, VelvetBorder)
                                        ) {
                                            Text(
                                                text = "Aún no hay jugadores en la mesa. Escribe un nombre arriba y toca 'Agregar' para empezar.",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = DustyRoseText,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(18.dp)
                                            )
                                        }
                                    }
                                }
                            } else {
                                itemsIndexed(state.players, key = { _, p -> p.id }) { index, player ->
                                    val isThisRolling = state.isRollingDice &&
                                        (state.rollingPlayerId == null || state.rollingPlayerId == player.id)
                                    val assignedNumber = player.turnOrder ?: (index + 1)

                                    AnimatedMenuEntrance(
                                        menuKey = GameStage.DICE_ORDER,
                                        index = (index + 5).coerceAtMost(8),
                                        slideDp = 14f
                                    ) {
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("dice_player_row_${player.id}"),
                                            shape = RoundedCornerShape(20.dp),
                                            color = VelvetWineSurface,
                                            shadowElevation = 3.dp,
                                            border = BorderStroke(
                                                width = if (assignedNumber == 1 && player.diceTotal != null) 2.dp else 1.dp,
                                                color = if (assignedNumber == 1 && player.diceTotal != null) QuitoGold else VelvetBorder
                                            )
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    val isFirstPlace = assignedNumber == 1 && player.diceTotal != null
                                                    NocturnalBadgePill(
                                                        text = "#$assignedNumber",
                                                        topColor = if (isFirstPlace) QuitoGold else RoseContainerDark,
                                                        bottomColor = if (isFirstPlace) Color(0xFFD9A326) else VelvetBurgundy,
                                                        borderColor = if (isFirstPlace) Color(0xFFFFE59E) else VelvetBorder,
                                                        textColor = if (isFirstPlace) InkBlack else PearlText,
                                                        contentPadding = PaddingValues(horizontal = 9.dp, vertical = 3.dp)
                                                    )
                                                    Text(text = player.avatarEmoji, fontSize = 19.sp)
                                                    Text(
                                                        text = player.name,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = PearlText,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    IconButton(
                                                        onClick = { editingPlayer = player },
                                                        modifier = Modifier
                                                            .minimumInteractiveComponentSize()
                                                            .testTag("edit_player_${player.id}")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Edit,
                                                            contentDescription = "Corregir nombre o género",
                                                            tint = RoseGlow,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                    IconButton(
                                                        onClick = { onRemovePlayer(player.id) },
                                                        modifier = Modifier.minimumInteractiveComponentSize()
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Close,
                                                            contentDescription = "Quitar jugador",
                                                            tint = DustyRoseText,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        NocturnalActionPill(
                                                            onClick = {
                                                                feedbackManager.onMenuTap(
                                                                    state.preferences.soundEnabled,
                                                                    state.preferences.hapticsEnabled
                                                                )
                                                                val nextGender = when (player.gender) {
                                                                    PlayerGender.FEMENINO -> PlayerGender.MASCULINO
                                                                    PlayerGender.MASCULINO -> PlayerGender.NEUTRO
                                                                    PlayerGender.NEUTRO -> PlayerGender.FEMENINO
                                                                }
                                                                onUpdatePlayerGender(player.id, nextGender)
                                                            },
                                                            topGradientColor = VelvetWineElevated,
                                                            bottomGradientColor = VelvetBurgundy,
                                                            accentBorderColor = RoseGlow.copy(alpha = 0.45f),
                                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                                                            shadowElevation = 2.dp
                                                        ) {
                                                            Text(
                                                                text = "${player.gender.badge} ${player.gender.label}",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = RoseGlow,
                                                                fontWeight = FontWeight.SemiBold
                                                            )
                                                        }
                                                        Text(
                                                            text = player.diceTotal?.let { "Dados: $it" } ?: "Falta tirar",
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = DustyRoseText
                                                        )
                                                    }

                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        DieFace(
                                                            value = player.die1,
                                                            isRolling = isThisRolling,
                                                            size = 34.dp,
                                                            accentColor = DeckBlue
                                                        )
                                                        DieFace(
                                                            value = player.die2,
                                                            isRolling = isThisRolling,
                                                            size = 34.dp,
                                                            accentColor = CrimsonPrimary
                                                        )
                                                        NocturnalActionPill(
                                                            onClick = {
                                                                feedbackManager.onDiceRolled(
                                                                    soundEnabled = state.preferences.soundEnabled,
                                                                    hapticsEnabled = state.preferences.hapticsEnabled
                                                                )
                                                                onRollPlayerDice(player.id)
                                                            },
                                                            enabled = !state.isRollingDice,
                                                            topGradientColor = if (player.diceTotal == null) RoseContainerDark else VelvetWineElevated,
                                                            bottomGradientColor = VelvetBurgundy,
                                                            accentBorderColor = if (player.diceTotal == null) {
                                                                QuitoGold.copy(alpha = 0.78f)
                                                            } else {
                                                                VelvetBorder
                                                            },
                                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                                            modifier = Modifier.testTag("roll_player_${player.id}")
                                                        ) {
                                                            Text(
                                                                text = if (player.diceTotal == null) "Tirar" else "Re-tirar",
                                                                style = MaterialTheme.typography.labelLarge,
                                                                color = if (player.diceTotal == null) QuitoGold else PearlText,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                AnimatedMenuEntrance(menuKey = GameStage.DICE_ORDER, index = 6) {
                                    TargetWinnerScoreCard(
                                        selectedScore = state.targetWinnerScore,
                                        onSelectScore = { score ->
                                            feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                            onSetTargetWinnerScore(score)
                                        }
                                    )
                                }
                            }

                            item {
                                AnimatedMenuEntrance(menuKey = GameStage.DICE_ORDER, index = 7) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        SpringActionButtonContainer(
                                            pulseWhenReady = state.canStartCardGame && !state.isRollingDice,
                                            modifier = Modifier.fillMaxWidth()
                                        ) { interactionSource ->
                                            Button(
                                                onClick = {
                                                    feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                                    if (state.preferences.hapticsEnabled) {
                                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    }
                                                    onStartCardGame()
                                                },
                                                enabled = state.canStartCardGame && !state.isRollingDice,
                                                interactionSource = interactionSource,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(56.dp)
                                                    .testTag("confirm_dice_order_button"),
                                                shape = RoundedCornerShape(18.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = CrimsonPrimary,
                                                    contentColor = Color.White,
                                                    disabledContainerColor = VelvetWineSurface,
                                                    disabledContentColor = DustyRoseText.copy(alpha = 0.5f)
                                                )
                                            ) {
                                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = when {
                                                        state.isCouplesMode && state.players.size < 2 ->
                                                            "Agrega ${2 - state.players.size} jugador(es) para Modo Parejas"
                                                        state.isCouplesMode && state.players.size > 2 ->
                                                            "Deja solo 2 jugadores para Modo Parejas"
                                                        state.isCouplesMode && state.allPlayersRolledDice ->
                                                            "💘 ¡Empezar en Pareja!"
                                                        state.isCouplesMode ->
                                                            "💘 Sortear turno y Empezar"
                                                        state.players.isEmpty() -> "Agrega jugadores para empezar"
                                                        state.allPlayersRolledDice -> "¡Empezar con las Cartas!"
                                                        else -> "Sortear números y Empezar"
                                                    },
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                            }
                                        }

                                        if (state.players.any { it.diceTotal != null }) {
                                            TextButton(
                                                onClick = {
                                                    feedbackManager.onDiceCleared(
                                                        soundEnabled = state.preferences.soundEnabled,
                                                        hapticsEnabled = state.preferences.hapticsEnabled
                                                    )
                                                    onClearDiceRolls()
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .minimumInteractiveComponentSize()
                                            ) {
                                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = RoseGlow)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Reiniciar dados", color = RoseGlow)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        GameStage.PICK_CARD -> {
                            val pickMenuKey = "pick_${state.activePlayer.id}_${state.preferences.roundsPlayed}"

                            if (state.isCouplesMode) {
                                item {
                                    AnimatedMenuEntrance(menuKey = pickMenuKey, index = 0) {
                                        CouplesModeActiveBanner(
                                            activePlayer = state.activePlayer,
                                            partner = state.partnerPlayer,
                                            couplesFocus = state.couplesFocus
                                        )
                                    }
                                }
                            }

                            item {
                                AnimatedMenuEntrance(menuKey = pickMenuKey, index = 1) {
                                    ActivePlayerBanner(
                                        player = state.activePlayer,
                                        totalPlayers = state.players.size,
                                        targetWinnerScore = state.targetWinnerScore,
                                        showSkipButton = true,
                                        onNextPlayer = {
                                            feedbackManager.onTurnSkipped(
                                                soundEnabled = state.preferences.soundEnabled,
                                                hapticsEnabled = state.preferences.hapticsEnabled
                                            )
                                            onNextPlayer()
                                        }
                                    )
                                }
                            }

                            item {
                                AnimatedVisibility(visible = state.statusBanner != null) {
                                    StatusPillBanner(message = state.statusBanner.orEmpty())
                                }
                            }

                            item {
                                AnimatedMenuEntrance(menuKey = pickMenuKey, index = 2) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "Escoge tu carta, ${state.activePlayer.name}",
                                            style = MaterialTheme.typography.headlineLarge,
                                            color = PearlText
                                        )
                                        Text(
                                            text = if (state.isCouplesMode) {
                                                when (state.couplesFocus) {
                                                    CouplesFocus.CONOCIENDOSE ->
                                                        "Cartas para atreverse a conocerse mejor antes de ser pareja. Una vez elegida, ¡no hay vuelta atrás!"
                                                    CouplesFocus.YA_PAREJA ->
                                                        "Cartas para probar cosas nuevas y reforzar su relación. Una vez elegida, ¡no hay vuelta atrás!"
                                                    CouplesFocus.MIXTO ->
                                                        "Cartas para conocerse antes de dar el paso o reforzar su relación probando cosas nuevas. ¡Sin vuelta atrás!"
                                                }
                                            } else {
                                                "Toca un mazo para barajar y sacar tu carta. ¡Una vez abierta no hay vuelta atrás!"
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = DustyRoseText
                                        )
                                    }
                                }
                            }

                            item {
                                AnimatedMenuEntrance(menuKey = pickMenuKey, index = 3) {
                                    QuickTurnInstructionsCard(
                                        isCouplesMode = state.isCouplesMode,
                                        couplesFocus = state.couplesFocus,
                                        onOpenFullInstructions = {
                                            feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                            showQuickInstructionsDialog = true
                                        }
                                    )
                                }
                            }

                            item {
                                AnimatedMenuEntrance(menuKey = pickMenuKey, index = 4, initialScale = 0.91f) {
                                    val triggerDeckSelection: (ChallengeIntensity) -> Unit = { intensity ->
                                        if (pendingDrawIntensity == null) {
                                            feedbackManager.onDeckShuffleAndDraw(
                                                intensity = intensity,
                                                soundEnabled = state.preferences.soundEnabled,
                                                hapticsEnabled = state.preferences.hapticsEnabled,
                                                isCouplesMode = state.isCouplesMode
                                            )
                                            pendingDrawIntensity = intensity
                                        }
                                    }
                                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                        val sideBySide = maxWidth >= 310.dp
                                        if (sideBySide) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 6.dp),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                ChallengeIntensity.entries.forEachIndexed { index, intensity ->
                                                    val tilt = when (index) {
                                                        0 -> -2.2f
                                                        2 -> 2.2f
                                                        else -> 0f
                                                    }
                                                    DeckPickerCard(
                                                        intensity = intensity,
                                                        targetWinnerScore = state.targetWinnerScore,
                                                        isCouplesMode = state.isCouplesMode,
                                                        couplesFocus = state.couplesFocus,
                                                        isSelectedPending = pendingDrawIntensity == intensity,
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(254.dp)
                                                            .graphicsLayer { rotationZ = tilt },
                                                        onClick = { triggerDeckSelection(intensity) }
                                                    )
                                                }
                                            }
                                        } else {
                                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                                ChallengeIntensity.entries.forEach { intensity ->
                                                    DeckPickerCard(
                                                        intensity = intensity,
                                                        targetWinnerScore = state.targetWinnerScore,
                                                        isCouplesMode = state.isCouplesMode,
                                                        couplesFocus = state.couplesFocus,
                                                        isSelectedPending = pendingDrawIntensity == intensity,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(206.dp),
                                                        onClick = { triggerDeckSelection(intensity) }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                AnimatedMenuEntrance(menuKey = pickMenuKey, index = 5) {
                                    DeckLegendCard(
                                        targetWinnerScore = state.targetWinnerScore,
                                        regionalProfile = state.regionalProfile,
                                        isCouplesMode = state.isCouplesMode,
                                        couplesFocus = state.couplesFocus
                                    )
                                }
                            }

                            item {
                                AnimatedMenuEntrance(menuKey = pickMenuKey, index = 6) {
                                    SpringActionButtonContainer(modifier = Modifier.fillMaxWidth()) { interactionSource ->
                                        OutlinedButton(
                                            onClick = {
                                                feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                                onFinishGameNow()
                                            },
                                            interactionSource = interactionSource,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(50.dp)
                                                .testTag("finish_game_button"),
                                            shape = RoundedCornerShape(16.dp),
                                            border = BorderStroke(1.2.dp, QuitoGold.copy(alpha = 0.65f))
                                        ) {
                                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = QuitoGold, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Terminar partida", color = PearlText)
                                        }
                                    }
                                }
                            }
                        }

                        GameStage.REVEAL_CARD -> {
                            item {
                                AnimatedMenuEntrance(menuKey = GameStage.REVEAL_CARD, index = 0) {
                                    ActivePlayerBanner(
                                        player = state.activePlayer,
                                        totalPlayers = state.players.size,
                                        targetWinnerScore = state.targetWinnerScore,
                                        showSkipButton = false,
                                        onNextPlayer = onNextPlayer
                                    )
                                }
                            }

                            item {
                                val card = state.currentCard
                                if (card != null) {
                                    RevealedCardSection(
                                        card = card,
                                        state = state,
                                        showDevilIntro = showDevilIntro,
                                        onSkipDevilIntro = {
                                            if (activeRevealKey != null) {
                                                completedDevilIntroKey = activeRevealKey
                                            }
                                        },
                                        onRollChallengePartnerDice = {
                                            feedbackManager.onDiceRolled(
                                                soundEnabled = state.preferences.soundEnabled,
                                                hapticsEnabled = state.preferences.hapticsEnabled,
                                                isPartnerDice = true
                                            )
                                            onRollChallengePartnerDice()
                                        },
                                        onSelectPartner = { partnerId ->
                                            feedbackManager.onPartnerSelected(
                                                soundEnabled = state.preferences.soundEnabled,
                                                hapticsEnabled = state.preferences.hapticsEnabled
                                            )
                                            onSelectPartner(partnerId)
                                        },
                                        onCompleteCardSuccess = {
                                            feedbackManager.onCardCompleted(
                                                soundEnabled = state.preferences.soundEnabled,
                                                hapticsEnabled = state.preferences.hapticsEnabled,
                                                intensity = card.intensity,
                                                isCouplesMode = state.isCouplesMode
                                            )
                                            onCompleteCardSuccess()
                                        },
                                        onDeclineAndDrinkShots = {
                                            feedbackManager.onShotsTaken(
                                                soundEnabled = state.preferences.soundEnabled,
                                                hapticsEnabled = state.preferences.hapticsEnabled,
                                                shotsCount = card.shotsPenalty
                                            )
                                            onDeclineAndDrinkShots()
                                        },
                                        onOpenPunishmentRoulette = {
                                            feedbackManager.onPunishmentRouletteOpened(
                                                soundEnabled = state.preferences.soundEnabled,
                                                hapticsEnabled = state.preferences.hapticsEnabled
                                            )
                                            onOpenPunishmentRoulette()
                                        }
                                    )
                                }
                            }
                        }

                        GameStage.GAME_FINISHED -> {
                            item {
                                GameFinishedSection(
                                    state = state,
                                    onPlayAgain = {
                                        feedbackManager.onMenuTap(state.preferences.soundEnabled, state.preferences.hapticsEnabled)
                                        onPlayAgain()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        val animatingIntensity = pendingDrawIntensity
        if (state.stage == GameStage.PICK_CARD && animatingIntensity != null) {
            DeckSelectionAnimationOverlay(
                intensity = animatingIntensity,
                playerName = state.activePlayer.name,
                isCouplesMode = state.isCouplesMode,
                onAnimationFinished = {
                    val chosen = pendingDrawIntensity
                    if (chosen != null) {
                        pendingDrawIntensity = null
                        onDrawCard(chosen)
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InlineAddPlayerCard(
    isCouplesMode: Boolean = false,
    currentPlayerCount: Int = 0,
    onAddPlayer: (String, String, PlayerGender?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf(QuitoContentCatalog.suggestedAvatars.first()) }
    var manualGender by remember { mutableStateOf<PlayerGender?>(null) }
    val resolvedGender = manualGender ?: NameGenderDetector.detect(name)
    val coupleComplete = isCouplesMode && currentPlayerCount >= 2

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = VelvetWineSurface,
        border = BorderStroke(1.dp, VelvetBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (coupleComplete) {
                Text(
                    text = "💘 Pareja completa (2/2). Pueden editar nombres o género en las tarjetas de abajo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = QuitoGold,
                    fontWeight = FontWeight.SemiBold
                )
            } else {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        manualGender = null
                    },
                    label = {
                        Text(
                            if (isCouplesMode) {
                                "Nombre (${currentPlayerCount + 1} de 2)"
                            } else {
                                "Nombre del jugador"
                            }
                        )
                    },
                    placeholder = {
                        Text(
                            if (isCouplesMode) {
                                if (currentPlayerCount == 0) "Ej: Tu nombre..." else "Ej: Nombre de tu cita o pareja..."
                            } else {
                                "Ej: Camila, Mateo, Sofía..."
                            }
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("inline_player_name_input")
                )

                FlowRow(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Género:",
                        style = MaterialTheme.typography.labelMedium,
                        color = DustyRoseText,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    PlayerGender.entries.forEach { gender ->
                        val selected = resolvedGender == gender
                        NocturnalSelectablePill(
                            label = "${gender.badge} ${gender.label}",
                            selected = selected,
                            onClick = { manualGender = gender },
                            accentColor = CrimsonPrimary,
                            showCheckWhenSelected = false,
                            fontSize = 12.sp,
                            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 7.dp),
                            modifier = Modifier.testTag("gender_chip_${gender.name.lowercase()}")
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuitoContentCatalog.suggestedAvatars.forEach { emoji ->
                        val isSelected = emoji == selectedEmoji
                        val avatarScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.1f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "avatar_select_scale"
                        )
                        Surface(
                            modifier = Modifier
                                .size(40.dp)
                                .graphicsLayer {
                                    scaleX = avatarScale
                                    scaleY = avatarScale
                                }
                                .clip(CircleShape)
                                .clickable { selectedEmoji = emoji },
                            shape = CircleShape,
                            color = if (isSelected) RoseContainerDark else VelvetBurgundy,
                            shadowElevation = if (isSelected) 4.dp else 0.dp,
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) CrimsonPrimary else VelvetBorder
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = emoji, fontSize = 18.sp)
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onAddPlayer(name, selectedEmoji, resolvedGender)
                            name = ""
                            manualGender = null
                        }
                    },
                    enabled = name.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("inline_add_player_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonPrimary,
                        contentColor = Color.White,
                        disabledContainerColor = VelvetBurgundy,
                        disabledContentColor = DustyRoseText.copy(alpha = 0.55f)
                    )
                ) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = "Agregar jugador", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isCouplesMode && currentPlayerCount == 1) "Agregar pareja" else "Agregar jugador",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun RevealedCardSection(
    card: QuitoChallenge,
    state: ChullaVidaUiState,
    showDevilIntro: Boolean = false,
    onSkipDevilIntro: () -> Unit = {},
    onRollChallengePartnerDice: () -> Unit,
    onSelectPartner: (String) -> Unit,
    onCompleteCardSuccess: () -> Unit,
    onDeclineAndDrinkShots: () -> Unit,
    onOpenPunishmentRoulette: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = card to showDevilIntro,
            transitionSpec = {
                (fadeIn(tween(220)) + scaleIn(initialScale = 0.92f)) togetherWith fadeOut(tween(160))
            },
            label = "revealed_challenge_card_anim"
        ) { (current, waitingDevil) ->
            if (waitingDevil) {
                Extreme18DevilLaughIntro(
                    playerName = state.activePlayer.name,
                    isDare = current.type == ChallengeType.RETO,
                    onSkipToReveal = onSkipDevilIntro,
                    isCouplesMode = state.isCouplesMode
                )
            } else {
            val shotWord = if (current.shotsPenalty == 1) {
                state.regionalProfile.drinkWordSingular
            } else {
                state.regionalProfile.drinkWordPlural
            }
            val resolvedPrompt = current.promptFor(
                gender = state.activePlayer.gender,
                profile = state.regionalProfile,
                partnerName = state.partnerPlayer?.name
            )
            val earnedPoints = ChallengePointsCalculator.pointsFor(
                intensity = current.intensity,
                type = current.type,
                targetWinnerScore = state.targetWinnerScore
            )

            val isAdult18Card = current.isAdult18 || current.intensity == ChallengeIntensity.PICANTE_18
            val isExtremeDare = isAdult18Card && current.type == ChallengeType.RETO
            val cardAnimKey = "${current.id}:${state.activePlayer.id}:${state.preferences.roundsPlayed}"

            val shakeX = remember(cardAnimKey) { Animatable(0f) }
            val shakeY = remember(cardAnimKey) { Animatable(0f) }
            val revealScale = remember(cardAnimKey) { Animatable(if (isExtremeDare) 0.78f else 0.86f) }
            val flipY = remember(cardAnimKey) { Animatable(if (isExtremeDare) -76f else -64f) }

            LaunchedEffect(cardAnimKey) {
                flipY.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = if (isExtremeDare) 0.64f else 0.74f,
                        stiffness = if (isExtremeDare) 280f else 330f
                    )
                )
            }
            LaunchedEffect(cardAnimKey) {
                revealScale.animateTo(
                    targetValue = if (isExtremeDare) 1.06f else 1.025f,
                    animationSpec = tween(durationMillis = if (isExtremeDare) 200 else 170, easing = FastOutSlowInEasing)
                )
                revealScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
            LaunchedEffect(cardAnimKey, isExtremeDare) {
                if (isExtremeDare) {
                    kotlinx.coroutines.delay(160L)
                    val tremorOffsets = listOf(
                        -11f to 3f,
                        11f to -3f,
                        -8f to 2.5f,
                        8f to -2.5f,
                        -4.5f to 1.5f,
                        4f to -1f,
                        0f to 0f
                    )
                    tremorOffsets.forEach { (tx, ty) ->
                        shakeX.animateTo(tx, tween(34))
                        shakeY.snapTo(ty)
                    }
                }
            }

            val emblemPulseState = if (isAdult18Card) {
                val infinitePulse = rememberInfiniteTransition(label = "extreme18_card_pulse")
                infinitePulse.animateFloat(
                    initialValue = 1f,
                    targetValue = if (isExtremeDare) 1.10f else 1.05f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = if (isExtremeDare) 680 else 1000, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "extreme18_emblem_scale"
                )
            } else {
                null
            }

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                if (isExtremeDare) {
                    Extreme18BackdropEffects(
                        cardKey = cardAnimKey,
                        modifier = Modifier
                            .matchParentSize()
                            .testTag("extreme_18_backdrop_effects")
                    )
                }

                Column(
                    modifier = Modifier.widthIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isExtremeDare) {
                        Extreme18AlertPill(
                            isDare = true,
                            isCouplesMode = state.isCouplesMode
                        )
                    } else if (state.isCouplesMode) {
                        CouplesModeActiveBanner(
                            activePlayer = state.activePlayer,
                            partner = state.partnerPlayer,
                            couplesFocus = state.couplesFocus
                        )
                    }

                    ChallengeDeckCardShell(
                        intensity = current.intensity,
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                translationX = shakeX.value
                                translationY = shakeY.value
                                scaleX = revealScale.value
                                scaleY = revealScale.value
                                rotationY = flipY.value
                                cameraDistance = 14f * density
                            }
                            .testTag("revealed_challenge_card")
                    ) {
                        if (isAdult18Card) {
                            Extreme18CardSheenOverlay(
                                cardKey = cardAnimKey,
                                modifier = Modifier.matchParentSize()
                            )
                        } else {
                            MenuSheenGlowOverlay(
                                accentColor = if (current.intensity == ChallengeIntensity.SUAVE) DeckBlue else DeckGreen,
                                secondaryColor = QuitoGold,
                                cornerRadius = 22.dp,
                                sweepDurationMs = 3000,
                                borderWidth = 1.2.dp,
                                modifier = Modifier.matchParentSize()
                            )
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = current.type.label,
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.6.sp
                                )
                                if (current.isAdult18) {
                                    NocturnalBadgePill(
                                        text = "+18",
                                        topColor = QuitoGold,
                                        bottomColor = Color(0xFFD9A326),
                                        borderColor = Color(0xFFFFE59E),
                                        textColor = InkBlack,
                                        fontSize = 12.sp,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.graphicsLayer {
                                            val sc = emblemPulseState?.value ?: 1f
                                            scaleX = sc
                                            scaleY = sc
                                        }
                                    )
                                }
                            }

                            ChallengeDeckEmblem(
                                intensity = current.intensity,
                                modifier = Modifier
                                    .size(92.dp)
                                    .graphicsLayer {
                                        val sc = emblemPulseState?.value ?: 1f
                                        scaleX = sc
                                        scaleY = sc
                                    }
                            )

                            Text(
                                text = resolvedPrompt,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )

                            NocturnalBadgePill(
                                text = "Reto o ${current.shotsPenalty} $shotWord",
                                topColor = Color.White,
                                bottomColor = Color(0xFFF3E4E7),
                                borderColor = Color.White.copy(alpha = 0.9f),
                                textColor = InkBlack,
                                leadingIcon = Icons.Rounded.LocalBar,
                                iconTint = DeckRed,
                                fontSize = 13.sp,
                                letterSpacing = 0.2.sp,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }

                if (current.requiresDiceRollPartner) {
                    ChallengeDicePartnerCard(
                        state = state,
                        onRollDice = onRollChallengePartnerDice
                    )
                } else if (current.intensity == ChallengeIntensity.PICANTE_18 &&
                    current.requiresPartnerSelection &&
                    state.otherPlayers.isNotEmpty()
                ) {
                    val orderedPartners = remember(state.activePlayer.gender, state.otherPlayers) {
                        ChallengePartnerSelector.orderPartnersForDisplay(
                            activeGender = state.activePlayer.gender,
                            otherPlayers = state.otherPlayers
                        )
                    }
                    PartnerSelectionCard(
                        otherPlayers = orderedPartners,
                        selectedPartnerId = state.selectedPartnerId,
                        onSelectPartner = onSelectPartner
                    )
                }

                if (state.needsChallengeDiceRoll && state.challengeDicePartner == null) {
                    Text(
                        text = "Tira los dados arriba para saber con qué jugador te toca cumplir este reto.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = RoseGlow,
                        textAlign = TextAlign.Center
                    )
                }

                SpringActionButtonContainer(
                    pulseWhenReady = state.canConfirmCardCompletion,
                    modifier = Modifier.fillMaxWidth()
                ) { interactionSource ->
                    Button(
                        onClick = onCompleteCardSuccess,
                        enabled = state.canConfirmCardCompletion,
                        interactionSource = interactionSource,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("complete_card_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ExitoVerde,
                            contentColor = Color.White,
                            disabledContainerColor = VelvetWineSurface,
                            disabledContentColor = DustyRoseText.copy(alpha = 0.5f)
                        )
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "¡Cumplido! (+$earnedPoints pts)",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                SpringActionButtonContainer(modifier = Modifier.fillMaxWidth()) { interactionSource ->
                    OutlinedButton(
                        onClick = onDeclineAndDrinkShots,
                        interactionSource = interactionSource,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("decline_shots_button"),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(2.dp, CrimsonPrimary),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = RoseContainerDark,
                            contentColor = PearlText
                        )
                    ) {
                        Icon(Icons.Rounded.LocalBar, contentDescription = null, tint = RoseGlow)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Tomo ${current.shotsPenalty} $shotWord (0 pts)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (current.isAdult18 || current.intensity == ChallengeIntensity.PICANTE_18) {
                    SpringActionButtonContainer(modifier = Modifier.fillMaxWidth()) { interactionSource ->
                        OutlinedButton(
                            onClick = onOpenPunishmentRoulette,
                            interactionSource = interactionSource,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("open_punishment_roulette_button"),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.8.dp, QuitoGold),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = VelvetWineSurface,
                                contentColor = QuitoGold
                            )
                        ) {
                            Icon(Icons.Rounded.Casino, contentDescription = null, tint = QuitoGold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Ruleta de Castigos / Prenda Rápida (0 pts)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = QuitoGold
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = DustyRoseText,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (current.isAdult18 || current.intensity == ChallengeIntensity.PICANTE_18) {
                            "Carta +18 fijada: cumple el reto, toma los shots o gira la ruleta de castigos."
                        } else {
                            "Carta fijada: cumple el reto o toma los shots para avanzar."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = DustyRoseText
                    )
                }
                }
            }
            }
        }
    }
}

@Composable
private fun ChallengeDicePartnerCard(
    state: ChullaVidaUiState,
    onRollDice: () -> Unit
) {
    val partner = state.challengeDicePartner
    val partnerNumber = partner?.let { p ->
        p.turnOrder ?: (state.players.indexOfFirst { it.id == p.id } + 1)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("challenge_dice_partner_card"),
        shape = RoundedCornerShape(18.dp),
        color = VelvetWineSurface,
        border = BorderStroke(
            width = 1.4.dp,
            color = if (partner != null) QuitoGold else CrimsonPrimary.copy(alpha = 0.7f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Casino,
                    contentDescription = null,
                    tint = QuitoGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Dados del Reto",
                    style = MaterialTheme.typography.titleMedium,
                    color = PearlText,
                    fontWeight = FontWeight.Bold
                )
            }

            if (state.otherPlayers.isEmpty()) {
                Text(
                    text = "Se necesitan al menos 2 jugadores en la mesa para sortear pareja con los dados.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DustyRoseText,
                    textAlign = TextAlign.Center
                )
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DieFace(
                        value = state.challengeDiceDie1,
                        isRolling = state.isRollingChallengeDice,
                        size = 46.dp,
                        accentColor = QuitoGold
                    )
                    if (state.players.size > 6 || state.challengeDiceDie2 != null) {
                        DieFace(
                            value = state.challengeDiceDie2,
                            isRolling = state.isRollingChallengeDice,
                            size = 46.dp,
                            accentColor = CrimsonPrimary
                        )
                    }
                }

                if (partner != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = RoseContainerDark,
                        border = BorderStroke(1.dp, QuitoGold.copy(alpha = 0.75f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Salió el Jugador #$partnerNumber",
                                style = MaterialTheme.typography.labelLarge,
                                color = QuitoGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Cumples este reto solo con ${partner.avatarEmoji} ${partner.name}",
                                style = MaterialTheme.typography.titleMedium,
                                color = PearlText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    Button(
                        onClick = onRollDice,
                        enabled = !state.isRollingChallengeDice,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("roll_challenge_dice_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = QuitoGold,
                            contentColor = InkBlack
                        )
                    ) {
                        Icon(Icons.Rounded.Casino, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (state.isRollingChallengeDice) "Tirando dados..." else "Tirar dados para elegir jugador",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopUtilityBar(
    stage: GameStage,
    titleText: String,
    totalShots: Int,
    hasUpdateAvailable: Boolean,
    actionsLocked: Boolean = false,
    onLeftAction: () -> Unit,
    onTitleClick: () -> Unit,
    onOpenScoreboard: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (stage) {
            GameStage.AGE_CONSENT_GATE -> {
                Spacer(modifier = Modifier.width(84.dp))
            }
            GameStage.REVEAL_CARD -> {
                NocturnalBadgePill(
                    text = "Fijada",
                    topColor = RoseContainerDark,
                    bottomColor = CrimsonDeep.copy(alpha = 0.85f),
                    borderColor = CrimsonPrimary.copy(alpha = 0.65f),
                    textColor = PearlText,
                    leadingIcon = Icons.Rounded.Lock,
                    iconTint = RoseGlow,
                    fontSize = 12.sp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                )
            }
            else -> {
                val (icon, label, desc) = when (stage) {
                    GameStage.HOW_TO_PLAY -> Triple(Icons.Rounded.Casino, "Jugar", "Ir a los dados")
                    GameStage.DICE_ORDER -> Triple(Icons.AutoMirrored.Rounded.HelpOutline, "Guía", "Ver explicación del juego")
                    GameStage.PICK_CARD -> Triple(Icons.Rounded.Casino, "Dados", "Volver a dados y jugadores")
                    GameStage.GAME_FINISHED -> Triple(Icons.Rounded.Refresh, "Nueva", "Empezar nueva partida")
                    GameStage.AGE_CONSENT_GATE, GameStage.REVEAL_CARD -> Triple(Icons.Rounded.Lock, "", "")
                }
                NocturnalActionPill(
                    onClick = onLeftAction,
                    topGradientColor = VelvetWineElevated,
                    bottomGradientColor = VelvetBurgundy,
                    accentBorderColor = VelvetBorder,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                    modifier = Modifier.testTag("top_left_action_button")
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = desc,
                        tint = RoseGlow,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = PearlText,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Surface(
            onClick = onTitleClick,
            enabled = stage != GameStage.REVEAL_CARD && !actionsLocked,
            shape = RoundedCornerShape(50),
            color = Color.Transparent,
            modifier = Modifier
                .weight(1f, fill = false)
                .padding(horizontal = 6.dp)
                .minimumInteractiveComponentSize()
                .testTag("top_region_title_button")
        ) {
            Text(
                text = titleText,
                style = MaterialTheme.typography.titleLarge,
                color = PearlText,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
            )
        }

        NocturnalActionPill(
            onClick = onOpenScoreboard,
            enabled = !actionsLocked,
            topGradientColor = if (hasUpdateAvailable) RoseContainerDark else VelvetWineElevated,
            bottomGradientColor = VelvetBurgundy,
            accentBorderColor = if (hasUpdateAvailable) QuitoGold else VelvetBorder,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
            modifier = Modifier.testTag("open_scoreboard_button")
        ) {
            Icon(
                imageVector = if (hasUpdateAvailable) Icons.Rounded.SystemUpdate else Icons.Rounded.EmojiEvents,
                contentDescription = if (hasUpdateAvailable) "Actualización disponible y marcador" else "Marcador y shots",
                tint = QuitoGold,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = if (hasUpdateAvailable) "APK • 🥃 $totalShots" else "🥃 $totalShots",
                style = MaterialTheme.typography.labelLarge,
                color = PearlText,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ActivePlayerBanner(
    player: Player,
    totalPlayers: Int,
    targetWinnerScore: Int,
    showSkipButton: Boolean,
    onNextPlayer: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_player_banner"),
        shape = RoundedCornerShape(20.dp),
        color = VelvetWineSurface,
        shadowElevation = 4.dp,
        border = BorderStroke(1.5.dp, CrimsonPrimary.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = player.avatarEmoji, fontSize = 26.sp)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                val orderLabel = player.turnOrder?.let { "Jugador #$it de $totalPlayers" } ?: "Turno actual"
                Text(
                    text = "$orderLabel • ${player.gender.badge} ${player.gender.label}".uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = RoseGlow,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = player.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = PearlText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "🎲 ${player.diceTotal ?: "--"} • ${player.score}/$targetWinnerScore pts • 🥃 ${player.shotsTaken} shots",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DustyRoseText
                )
            }
            if (showSkipButton) {
                NocturnalActionPill(
                    onClick = onNextPlayer,
                    topGradientColor = VelvetWineElevated,
                    bottomGradientColor = VelvetBurgundy,
                    accentBorderColor = RoseGlow.copy(alpha = 0.5f),
                    contentPadding = PaddingValues(horizontal = 13.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("skip_turn_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Siguiente turno",
                        tint = RoseGlow,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "Pasar",
                        style = MaterialTheme.typography.labelLarge,
                        color = PearlText,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusPillBanner(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = RoseContainerDark,
        border = BorderStroke(1.dp, RoseGlow.copy(alpha = 0.65f))
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.labelLarge,
            color = PearlText,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun DeckPickerCard(
    intensity: ChallengeIntensity,
    targetWinnerScore: Int,
    isCouplesMode: Boolean = false,
    couplesFocus: CouplesFocus = CouplesFocus.MIXTO,
    isSelectedPending: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val headerLabel = if (isCouplesMode) {
        when (intensity) {
            ChallengeIntensity.SUAVE -> "CONOCERSE"
            ChallengeIntensity.INTERMEDIO -> "SEDUCCIÓN"
            ChallengeIntensity.PICANTE_18 -> "PASIÓN +18"
        }
    } else {
        when (intensity) {
            ChallengeIntensity.SUAVE -> "SUAVE"
            ChallengeIntensity.INTERMEDIO -> "PICARDÍA"
            ChallengeIntensity.PICANTE_18 -> "+18"
        }
    }
    val deckTagline = if (isCouplesMode) {
        when (intensity) {
            ChallengeIntensity.SUAVE -> "Para conocerse"
            ChallengeIntensity.INTERMEDIO -> "Chispa y novedad"
            ChallengeIntensity.PICANTE_18 -> "Ardiente"
        }
    } else {
        when (intensity) {
            ChallengeIntensity.SUAVE -> "Hielo roto"
            ChallengeIntensity.INTERMEDIO -> "Sin filtros"
            ChallengeIntensity.PICANTE_18 -> "Sin piedad"
        }
    }
    val (questionPts, darePts) = ChallengePointsCalculator.pointsRangeForDeck(
        intensity = intensity,
        targetWinnerScore = targetWinnerScore
    )
    val cardCount = remember(intensity, isCouplesMode, couplesFocus) {
        val source = if (isCouplesMode) {
            CouplesContentCatalog.challengesFor(couplesFocus)
        } else {
            QuitoContentCatalog.challenges
        }
        source.count { it.intensity == intensity }
    }
    val deckEmblemPulseState = if (intensity != ChallengeIntensity.SUAVE) {
        val deckPulseTransition = rememberInfiniteTransition(label = "deck_picker_18_pulse")
        deckPulseTransition.animateFloat(
            initialValue = 1f,
            targetValue = if (intensity == ChallengeIntensity.PICANTE_18) 1.09f else 1.045f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = if (intensity == ChallengeIntensity.PICANTE_18) 780 else 1120,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "deck_picker_emblem_scale"
        )
    } else {
        null
    }

    StackedDeckCardFrame(
        intensity = intensity,
        isSelectedPending = isSelectedPending,
        modifier = modifier,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = headerLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = if (isCouplesMode) 0.4.sp else 1.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = deckTagline,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (intensity == ChallengeIntensity.SUAVE) {
                        Color.White.copy(alpha = 0.85f)
                    } else {
                        QuitoGold
                    },
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }

            ChallengeDeckEmblem(
                intensity = intensity,
                modifier = Modifier
                    .size(54.dp)
                    .graphicsLayer {
                        val sc = deckEmblemPulseState?.value ?: 1f
                        scaleX = sc
                        scaleY = sc
                    }
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                NocturnalBadgePill(
                    text = intensity.shotTag,
                    topColor = Color.White,
                    bottomColor = Color(0xFFEBDCE0),
                    borderColor = Color.White.copy(alpha = 0.88f),
                    textColor = InkBlack,
                    fontSize = 10.sp,
                    contentPadding = PaddingValues(horizontal = 9.dp, vertical = 3.dp)
                )
                NocturnalBadgePill(
                    text = "+$questionPts-$darePts pts",
                    topColor = InkBlack.copy(alpha = 0.58f),
                    bottomColor = InkBlack.copy(alpha = 0.78f),
                    borderColor = QuitoGold.copy(alpha = 0.55f),
                    textColor = QuitoGold,
                    fontSize = 10.sp,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                )
                Text(
                    text = "$cardCount cartas",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun DeckLegendCard(
    targetWinnerScore: Int,
    regionalProfile: RegionalProfile,
    isCouplesMode: Boolean = false,
    couplesFocus: CouplesFocus = CouplesFocus.MIXTO
) {
    val (suaveQ, suaveR) = ChallengePointsCalculator.pointsRangeForDeck(ChallengeIntensity.SUAVE, targetWinnerScore)
    val (interQ, interR) = ChallengePointsCalculator.pointsRangeForDeck(ChallengeIntensity.INTERMEDIO, targetWinnerScore)
    val (picQ, picR) = ChallengePointsCalculator.pointsRangeForDeck(ChallengeIntensity.PICANTE_18, targetWinnerScore)

    val catalog = remember(isCouplesMode, couplesFocus) {
        if (isCouplesMode) {
            CouplesContentCatalog.challengesFor(couplesFocus)
        } else {
            QuitoContentCatalog.challenges
        }
    }
    val suaveCards = remember(catalog) { catalog.filter { it.intensity == ChallengeIntensity.SUAVE } }
    val interCards = remember(catalog) { catalog.filter { it.intensity == ChallengeIntensity.INTERMEDIO } }
    val picCards = remember(catalog) { catalog.filter { it.intensity == ChallengeIntensity.PICANTE_18 } }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = VelvetWineSurface,
        border = BorderStroke(1.dp, VelvetBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (isCouplesMode) {
                    "Reglas Modo Parejas • ${couplesFocus.label} (${catalog.size} cartas)"
                } else {
                    "Reglas: Reto o ${regionalProfile.drinkWordSingular.replaceFirstChar { it.uppercase() }} (${catalog.size} cartas en total)"
                },
                style = MaterialTheme.typography.titleMedium,
                color = PearlText
            )
            LegendRow(
                dotColor = DeckBlue,
                title = if (isCouplesMode) {
                    "Azul (Para conocerse • ${suaveCards.size} cartas)"
                } else {
                    "Azul (Suave • ${suaveCards.size} cartas)"
                },
                detail = "${suaveCards.count { it.type == ChallengeType.PREGUNTA }} preguntas y ${suaveCards.count { it.type == ChallengeType.RETO }} retos • +$suaveQ-$suaveR pts • Si tomas 1 ${regionalProfile.drinkWordSingular}: 0 pts"
            )
            LegendRow(
                dotColor = DeckGreen,
                title = if (isCouplesMode) {
                    "Verde (Seducción • ${interCards.size} cartas)"
                } else {
                    "Verde (Picardía y Tensión • ${interCards.size} cartas)"
                },
                detail = if (isCouplesMode) {
                    "Confesiones directas y cercanía (${interCards.count { it.type == ChallengeType.PREGUNTA }} preguntas y ${interCards.count { it.type == ChallengeType.RETO }} retos) • +$interQ-$interR pts • 2 ${regionalProfile.drinkWordPlural}"
                } else {
                    "Confesiones picantes sobre la mesa y retos con dados (${interCards.count { it.type == ChallengeType.PREGUNTA }} preguntas y ${interCards.count { it.type == ChallengeType.RETO }} retos) • +$interQ-$interR pts • 2 ${regionalProfile.drinkWordPlural}"
                }
            )
            LegendRow(
                dotColor = DeckRed,
                title = if (isCouplesMode) {
                    "Rojo (Pasión +18 • ${picCards.size} cartas)"
                } else {
                    "Rojo (Picante +18 • ${picCards.size} cartas)"
                },
                detail = "Probabilidad 50% pregunta / 50% reto extremo (${picCards.count { it.type == ChallengeType.PREGUNTA }} preguntas y ${picCards.count { it.type == ChallengeType.RETO }} retos) • +$picQ-$picR pts • Si tomas 3-4 ${regionalProfile.drinkWordPlural}: 0 pts"
            )
        }
    }
}

@Composable
private fun RegionalGpsBannerCard(
    regionalProfile: RegionalProfile,
    detectedPlaceLabel: String?,
    hasLocationPermission: Boolean,
    isDetectingLocation: Boolean,
    locationStatusText: String?,
    onDetectGps: () -> Unit,
    onOpenRegionPicker: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("regional_gps_banner_card"),
        shape = RoundedCornerShape(18.dp),
        color = VelvetWineSurface,
        border = BorderStroke(1.dp, QuitoGold.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Public,
                contentDescription = "Región y jerga GPS",
                tint = QuitoGold,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${regionalProfile.styleBadge} • ${detectedPlaceLabel ?: regionalProfile.defaultPlaceLabel}",
                    style = MaterialTheme.typography.titleMedium,
                    color = PearlText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = locationStatusText ?: if (hasLocationPermission) {
                        "Jerga adaptada al lugar (${regionalProfile.partyWord}, ${regionalProfile.friendTerm})."
                    } else {
                        "Toca GPS para adaptar la jerga a tu zona (opcional, solo en primer plano)."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = DustyRoseText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            NocturnalActionPill(
                onClick = onDetectGps,
                enabled = !isDetectingLocation,
                topGradientColor = VelvetWineElevated,
                bottomGradientColor = VelvetBurgundy,
                accentBorderColor = QuitoGold.copy(alpha = 0.65f),
                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 7.dp),
                modifier = Modifier.testTag("gps_refresh_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.MyLocation,
                    contentDescription = "Detectar ubicación por GPS",
                    tint = QuitoGold,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = if (isDetectingLocation) "..." else "GPS",
                    style = MaterialTheme.typography.labelMedium,
                    color = PearlText,
                    fontWeight = FontWeight.Bold
                )
            }
            NocturnalActionPill(
                onClick = onOpenRegionPicker,
                topGradientColor = RoseContainerDark,
                bottomGradientColor = VelvetBurgundy,
                accentBorderColor = RoseGlow.copy(alpha = 0.45f),
                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 7.dp),
                modifier = Modifier.testTag("change_region_button")
            ) {
                Text(
                    text = "Cambiar",
                    style = MaterialTheme.typography.labelMedium,
                    color = RoseGlow,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun UpdateAvailableBannerCard(
    release: com.example.data.GitHubReleaseInfo,
    onDownloadClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("update_available_banner"),
        shape = RoundedCornerShape(18.dp),
        color = RoseContainerDark,
        border = BorderStroke(1.5.dp, QuitoGold)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.SystemUpdate,
                contentDescription = "Nueva actualización disponible",
                tint = QuitoGold,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "¡Nueva versión ${release.tagName} en GitHub!",
                    style = MaterialTheme.typography.titleMedium,
                    color = QuitoGold,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (release.apkDownloadUrl != null) {
                        "Toca Descargar para bajar el APK actualizado."
                    } else {
                        "Hay una nueva actualización lista para ver en GitHub."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = PearlText
                )
            }
            Button(
                onClick = onDownloadClick,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = QuitoGold,
                    contentColor = InkBlack
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("banner_download_update_button")
            ) {
                Text("Descargar", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun LegendRow(
    dotColor: Color,
    title: String,
    detail: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            modifier = Modifier.size(12.dp),
            shape = RoundedCornerShape(50),
            color = dotColor
        ) {}
        Column {
            Text(text = title, style = MaterialTheme.typography.labelLarge, color = PearlText)
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                color = DustyRoseText
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PartnerSelectionCard(
    otherPlayers: List<Player>,
    selectedPartnerId: String?,
    onSelectPartner: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("partner_picker_section"),
        shape = RoundedCornerShape(18.dp),
        color = VelvetWineSurface,
        border = BorderStroke(
            width = 1.2.dp,
            color = if (selectedPartnerId != null) CrimsonPrimary else VelvetBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Group,
                    contentDescription = null,
                    tint = RoseGlow,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Escoge a alguien del grupo (opcional)",
                    style = MaterialTheme.typography.titleMedium,
                    color = PearlText
                )
            }
            Text(
                text = "Marca aquí con quién harás el reto o a quién se lo mostrarás en privado.",
                style = MaterialTheme.typography.bodyMedium,
                color = DustyRoseText
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                otherPlayers.forEach { partner ->
                    val selected = partner.id == selectedPartnerId
                    NocturnalSelectablePill(
                        label = "${partner.avatarEmoji} ${partner.name}",
                        selected = selected,
                        onClick = { onSelectPartner(partner.id) },
                        accentColor = CrimsonPrimary,
                        showCheckWhenSelected = true,
                        modifier = Modifier.testTag("partner_chip_${partner.id}")
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TargetWinnerScoreCard(
    selectedScore: Int,
    onSelectScore: (Int) -> Unit
) {
    val options = listOf(60, 100, 150, 180)
    val (suaveQ, suaveR) = ChallengePointsCalculator.pointsRangeForDeck(ChallengeIntensity.SUAVE, selectedScore)
    val (interQ, interR) = ChallengePointsCalculator.pointsRangeForDeck(ChallengeIntensity.INTERMEDIO, selectedScore)
    val (picQ, picR) = ChallengePointsCalculator.pointsRangeForDeck(ChallengeIntensity.PICANTE_18, selectedScore)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = VelvetWineSurface,
        border = BorderStroke(1.dp, VelvetBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = QuitoGold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Meta para ganar la partida",
                    style = MaterialTheme.typography.titleMedium,
                    color = PearlText
                )
            }
            Text(
                text = "Ajustamos los puntos de cada carta según tu meta para que la partida tenga buen ritmo (~5 a 11 turnos por jugador).",
                style = MaterialTheme.typography.bodyMedium,
                color = DustyRoseText
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                options.forEach { goal ->
                    val selected = goal == selectedScore
                    NocturnalSelectablePill(
                        label = "$goal pts",
                        selected = selected,
                        onClick = { onSelectScore(goal) },
                        accentColor = QuitoGold,
                        selectedTextColor = QuitoGold,
                        showCheckWhenSelected = true,
                        modifier = Modifier.testTag("target_score_chip_$goal")
                    )
                }
            }
            Text(
                text = "Puntos por carta: Azul +$suaveQ-$suaveR · Verde +$interQ-$interR · Roja +$picQ-$picR pts",
                style = MaterialTheme.typography.labelMedium,
                color = QuitoGold
            )
        }
    }
}
