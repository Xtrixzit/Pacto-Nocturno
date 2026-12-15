package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.AndroidGpsLocationDetector
import com.example.data.CouplesContentCatalog
import com.example.data.GitHubRepoSlugParser
import com.example.data.GitHubUpdateChecker
import com.example.data.PreferencesRepository
import com.example.data.QuitoContentCatalog
import com.example.data.RegionalCatalog
import com.example.data.RegionalProfile
import com.example.data.RegionalStyleId
import com.example.data.UpdateCheckResult
import com.example.data.model.ChallengeDeckSelector
import com.example.data.model.ChallengeIntensity
import com.example.data.model.ChallengePartnerSelector
import com.example.data.model.ChallengePointsCalculator
import com.example.data.model.ChallengeTargetGender
import com.example.data.model.ConsentAgreement
import com.example.data.model.CouplesFocus
import com.example.data.model.GameMode
import com.example.data.model.GamePreferences
import com.example.data.model.NameGenderDetector
import com.example.data.model.Player
import com.example.data.model.PlayerGender
import com.example.data.model.PunishmentSpinOption
import com.example.data.model.QuitoChallenge
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

/**
 * Etapas de la máquina de estados principal de **Pacto Nocturno**.
 *
 * Transiciones válidas:
 * `AGE_CONSENT_GATE` (solo 1er inicio) -> `HOW_TO_PLAY` -> `DICE_ORDER` <-> `PICK_CARD` -> `REVEAL_CARD` -> `PICK_CARD` / `GAME_FINISHED`.
 * Regla crítica: en [REVEAL_CARD] el turno queda bloqueado (`BackHandler` y edición deshabilitados)
 * hasta que el jugador confirme [GameViewModel.completeCardSuccess] o [GameViewModel.declineAndDrinkShots].
 */
enum class GameStage {
    AGE_CONSENT_GATE,
    HOW_TO_PLAY,
    DICE_ORDER,
    PICK_CARD,
    REVEAL_CARD,
    GAME_FINISHED
}

/** Estado inmutable observado por la UI. */
data class ChullaVidaUiState(
    val stage: GameStage = GameStage.AGE_CONSENT_GATE,
    val gameMode: GameMode = GameMode.FIESTA,
    val couplesFocus: CouplesFocus = CouplesFocus.MIXTO,
    val consentAgreement: ConsentAgreement = ConsentAgreement(),
    val hasEnteredSession: Boolean = false,
    val players: List<Player> = emptyList(),
    val activePlayerIndex: Int = 0,
    val targetWinnerScore: Int = 100,
    val winnerPlayerId: String? = null,
    val showFinishDisclaimerDialog: Boolean = false,
    val isRollingDice: Boolean = false,
    val rollingPlayerId: String? = null,
    val currentCard: QuitoChallenge? = null,
    val selectedPartnerId: String? = null,
    val challengeDiceDie1: Int? = null,
    val challengeDiceDie2: Int? = null,
    val challengeDicePartnerId: String? = null,
    val isRollingChallengeDice: Boolean = false,
    val showPunishmentRoulette: Boolean = false,
    val selectedPunishment: PunishmentSpinOption? = null,
    val statusBanner: String? = null,
    val preferences: GamePreferences = GamePreferences(),
    val regionalProfile: RegionalProfile = RegionalCatalog.profileFor(RegionalStyleId.GLOBAL),
    val detectedPlaceLabel: String? = null,
    val isDetectingLocation: Boolean = false,
    val hasLocationPermission: Boolean = false,
    val locationStatusText: String? = null,
    val isCheckingUpdates: Boolean = false,
    val updateCheckResult: UpdateCheckResult = UpdateCheckResult.NotConfigured,
    val updateBannerDismissed: Boolean = false
) {
    val isCouplesMode: Boolean
        get() = gameMode == GameMode.PAREJAS

    val activeCatalog: List<QuitoChallenge>
        get() = if (isCouplesMode) {
            CouplesContentCatalog.challengesFor(couplesFocus)
        } else {
            QuitoContentCatalog.challenges
        }

    val canStartCardGame: Boolean
        get() = if (isCouplesMode) players.size == 2 else players.isNotEmpty()

    val activePlayer: Player
        get() = players.getOrElse(activePlayerIndex) {
            players.firstOrNull() ?: Player("p0", "Jugador", "🔥")
        }

    val otherPlayers: List<Player>
        get() = players.filter { it.id != activePlayer.id }

    val partnerPlayer: Player?
        get() = otherPlayers.firstOrNull()

    val selectedPartner: Player?
        get() = otherPlayers.firstOrNull { it.id == selectedPartnerId }

    val challengeDicePartner: Player?
        get() = otherPlayers.firstOrNull { it.id == challengeDicePartnerId }

    val winnerPlayer: Player?
        get() = players.firstOrNull { it.id == winnerPlayerId }
            ?: players.maxByOrNull { it.score }

    val needsChallengeDiceRoll: Boolean
        get() = currentCard?.requiresDiceRollPartner == true && otherPlayers.isNotEmpty()

    val canConfirmCardCompletion: Boolean
        get() = !needsChallengeDiceRoll || challengeDicePartner != null

    val allPlayersRolledDice: Boolean
        get() = players.isNotEmpty() && players.all { it.diceTotal != null }

    val canEnterGame: Boolean
        get() = consentAgreement.isComplete
}

/**
 * ViewModel principal de **Pacto Nocturno** (arquitectura MVVM con [StateFlow]).
 *
 * Guía rápida de diagnóstico ante fallas:
 * - **Consentimiento +18 no se salta en reingresos**: revisar [PreferencesRepository.preferencesFlow] y `shouldSkipConsent`.
 * - **GPS no cambia el título/jerga**: revisar [detectLocationByGps] y [AndroidGpsLocationDetector].
 * - **Cartas o pareja repetida / género errado**: revisar [drawCardFromDeck], [rollDiceForChallengePartner] y [NameGenderDetector].
 * - **Puntos / shots mal sumados**: revisar [completeCardSuccess] y [declineAndDrinkShots] (shots siempre dan 0 pts).
 * - **Actualizador GitHub**: activo solo en variante `debug` (`BuildConfig.ENABLE_GITHUB_APK_UPDATES`); deshabilitado en `release` por políticas de Google Play.
 */
class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = PreferencesRepository(application.applicationContext)
    private val updateChecker = GitHubUpdateChecker()
    private val locationDetector = AndroidGpsLocationDetector(application.applicationContext)

    private val _uiState = MutableStateFlow(
        ChullaVidaUiState(hasLocationPermission = locationDetector.hasLocationPermission())
    )
    val uiState: StateFlow<ChullaVidaUiState> = _uiState.asStateFlow()

    private var diceRollJob: Job? = null
    private var challengeDiceRollJob: Job? = null
    private var locationJob: Job? = null
    private val usedCardIds = mutableSetOf<String>()
    private var userManuallyOpenedConsent = false
    private var hasAutoCheckedUpdates = false
    private var hasAutoDetectedLocation = false

    init {
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                val hasPerm = locationDetector.hasLocationPermission()
                val nowMs = System.currentTimeMillis()
                val persistedMinorLock = prefs.minorLockUntilEpochMillis > nowMs
                _uiState.update { state ->
                    val shouldSkipConsent = !persistedMinorLock &&
                        !prefs.requireAgeCheckEveryLaunch &&
                        prefs.hasAcceptedFirstLaunchConsent &&
                        !userManuallyOpenedConsent &&
                        state.stage == GameStage.AGE_CONSENT_GATE
                    val resolvedStage = when {
                        persistedMinorLock -> GameStage.AGE_CONSENT_GATE
                        shouldSkipConsent -> if (prefs.hasSeenFirstLaunchGuide) GameStage.DICE_ORDER else GameStage.HOW_TO_PLAY
                        else -> state.stage
                    }
                    val resolvedProfile = if (prefs.preferredRegionId.isNotBlank()) {
                        RegionalCatalog.profileByName(prefs.preferredRegionId)
                    } else {
                        state.regionalProfile
                    }
                    val updatedConsent = when {
                        persistedMinorLock -> state.consentAgreement.copy(
                            allPlayersOver18 = false,
                            termsAccepted = false,
                            privacyPolicyAccepted = false,
                            mutualConsentConfirmed = false,
                            birthDayInput = "",
                            birthMonthInput = "",
                            birthYearInput = "",
                            isBirthDateConfirmed = false,
                            birthDateError = null,
                            minorLockUntilEpochMillis = prefs.minorLockUntilEpochMillis,
                            isMinorBlocked = true
                        )
                        shouldSkipConsent -> ConsentAgreement(
                            allPlayersOver18 = true,
                            termsAccepted = true,
                            privacyPolicyAccepted = true,
                            mutualConsentConfirmed = true,
                            birthDayInput = state.consentAgreement.birthDayInput,
                            birthMonthInput = state.consentAgreement.birthMonthInput,
                            birthYearInput = state.consentAgreement.birthYearInput,
                            isBirthDateConfirmed = true,
                            minorLockUntilEpochMillis = 0L,
                            isMinorBlocked = false
                        )
                        else -> state.consentAgreement.copy(
                            minorLockUntilEpochMillis = prefs.minorLockUntilEpochMillis,
                            isMinorBlocked = state.consentAgreement.isMinorBlocked && prefs.minorLockUntilEpochMillis > 0L
                        )
                    }
                    state.copy(
                        preferences = prefs,
                        stage = resolvedStage,
                        hasEnteredSession = when {
                            persistedMinorLock -> false
                            shouldSkipConsent -> true
                            else -> state.hasEnteredSession
                        },
                        hasLocationPermission = hasPerm,
                        regionalProfile = resolvedProfile,
                        consentAgreement = updatedConsent
                    )
                }
                if (prefs.preferredRegionId.isBlank() && hasPerm && !hasAutoDetectedLocation) {
                    hasAutoDetectedLocation = true
                    detectLocationByGps()
                }
                if (BuildConfig.ENABLE_GITHUB_APK_UPDATES) {
                    val effectiveRepo = prefs.githubRepoSlug.ifBlank {
                        GitHubRepoSlugParser.normalize(BuildConfig.DEFAULT_GITHUB_REPO)
                    }
                    if (!hasAutoCheckedUpdates && effectiveRepo.isNotBlank()) {
                        hasAutoCheckedUpdates = true
                        checkForAppUpdates(effectiveRepo)
                    }
                }
            }
        }
    }

    // ---- GPS REGIONAL STYLE DETECTION ----

    fun onLocationPermissionResult(granted: Boolean) {
        val hasPerm = granted || locationDetector.hasLocationPermission()
        _uiState.update {
            it.copy(
                hasLocationPermission = hasPerm,
                locationStatusText = if (!hasPerm) {
                    "GPS desactivado: usando ${it.regionalProfile.styleBadge}. Puedes elegir región manualmente."
                } else {
                    it.locationStatusText
                }
            )
        }
        if (hasPerm) {
            hasAutoDetectedLocation = true
            detectLocationByGps()
        }
    }

    fun detectLocationByGps() {
        val hasPerm = locationDetector.hasLocationPermission()
        if (!hasPerm) {
            _uiState.update {
                it.copy(
                    hasLocationPermission = false,
                    isDetectingLocation = false,
                    locationStatusText = "Permite acceso a ubicación para adaptar el título y la jerga por GPS."
                )
            }
            return
        }
        locationJob?.cancel()
        locationJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    hasLocationPermission = true,
                    isDetectingLocation = true,
                    locationStatusText = "Detectando ubicación por GPS..."
                )
            }
            if (_uiState.value.preferences.preferredRegionId.isNotBlank()) {
                preferencesRepository.setPreferredRegionId("")
            }
            val detected = locationDetector.detectRegionalStyle()
            if (detected != null) {
                _uiState.update {
                    it.copy(
                        regionalProfile = detected.profile,
                        detectedPlaceLabel = detected.placeLabel,
                        isDetectingLocation = false,
                        locationStatusText = "📍 ${detected.placeLabel} • ${detected.profile.styleBadge}"
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isDetectingLocation = false,
                        locationStatusText = "No se pudo obtener señal GPS ahora. Puedes elegir tu región manualmente."
                    )
                }
            }
        }
    }

    fun selectRegionStyle(styleId: RegionalStyleId?) {
        if (styleId == null) {
            hasAutoDetectedLocation = true
            detectLocationByGps()
            return
        }
        locationJob?.cancel()
        val profile = RegionalCatalog.profileFor(styleId)
        _uiState.update {
            it.copy(
                regionalProfile = profile,
                detectedPlaceLabel = profile.defaultPlaceLabel,
                isDetectingLocation = false,
                locationStatusText = "Región fijada: ${profile.defaultPlaceLabel} • ${profile.styleBadge}"
            )
        }
        viewModelScope.launch {
            preferencesRepository.setPreferredRegionId(styleId.name)
        }
    }

    // ---- +18 AGE, TERMS & MUTUAL CONSENT (FIRST LAUNCH) ----

    fun setAge18Confirmed(confirmed: Boolean) {
        _uiState.update { state ->
            if (state.consentAgreement.isMinorBlocked) return@update state
            state.copy(consentAgreement = state.consentAgreement.copy(allPlayersOver18 = confirmed))
        }
    }

    fun setTermsAccepted(accepted: Boolean) {
        _uiState.update { state ->
            state.copy(consentAgreement = state.consentAgreement.copy(termsAccepted = accepted))
        }
    }

    fun setPrivacyPolicyAccepted(accepted: Boolean) {
        _uiState.update { state ->
            state.copy(consentAgreement = state.consentAgreement.copy(privacyPolicyAccepted = accepted))
        }
    }

    fun setMutualConsentConfirmed(confirmed: Boolean) {
        _uiState.update { state ->
            state.copy(consentAgreement = state.consentAgreement.copy(mutualConsentConfirmed = confirmed))
        }
    }

    fun setBirthDayInput(rawInput: String) {
        val digitsOnly = rawInput.filter { it.isDigit() }.take(2)
        _uiState.update { state ->
            if (state.consentAgreement.isEffectivelyMinorBlocked()) return@update state
            state.copy(
                consentAgreement = state.consentAgreement.copy(
                    birthDayInput = digitsOnly,
                    isBirthDateConfirmed = false,
                    birthDateError = null
                )
            )
        }
    }

    fun setBirthMonthInput(rawInput: String) {
        val digitsOnly = rawInput.filter { it.isDigit() }.take(2)
        _uiState.update { state ->
            if (state.consentAgreement.isEffectivelyMinorBlocked()) return@update state
            state.copy(
                consentAgreement = state.consentAgreement.copy(
                    birthMonthInput = digitsOnly,
                    isBirthDateConfirmed = false,
                    birthDateError = null
                )
            )
        }
    }

    fun setBirthYearInput(rawInput: String) {
        val digitsOnly = rawInput.filter { it.isDigit() }.take(4)
        _uiState.update { state ->
            if (state.consentAgreement.isEffectivelyMinorBlocked()) return@update state
            state.copy(
                consentAgreement = state.consentAgreement.copy(
                    birthYearInput = digitsOnly,
                    isBirthDateConfirmed = false,
                    birthDateError = null
                )
            )
        }
    }

    fun editBirthDateAgain() {
        _uiState.update { state ->
            if (state.consentAgreement.isEffectivelyMinorBlocked()) return@update state
            state.copy(
                consentAgreement = state.consentAgreement.copy(
                    isBirthDateConfirmed = false,
                    birthDateError = null
                )
            )
        }
    }

    fun confirmBirthDate(referenceCal: java.util.Calendar = java.util.Calendar.getInstance()) {
        val current = _uiState.value
        val agreement = current.consentAgreement
        if (agreement.isEffectivelyMinorBlocked()) return

        if (!agreement.hasCompleteDateInputs) {
            _uiState.update {
                it.copy(
                    consentAgreement = it.consentAgreement.copy(
                        isBirthDateConfirmed = false,
                        birthDateError = "Completa el día (DD), mes (MM) y año (AAAA) para verificar tu edad."
                    )
                )
            }
            return
        }

        val age = agreement.exactAgeYears(referenceCal)
        if (age == null) {
            _uiState.update {
                it.copy(
                    consentAgreement = it.consentAgreement.copy(
                        isBirthDateConfirmed = false,
                        birthDateError = "La fecha ingresada no es válida. Revisa el día, mes y año."
                    )
                )
            }
            return
        }

        if (age < 18) {
            activatePersistentMinorLock()
        } else {
            _uiState.update {
                it.copy(
                    consentAgreement = it.consentAgreement.copy(
                        isBirthDateConfirmed = true,
                        birthDateError = null,
                        isMinorBlocked = false,
                        minorLockUntilEpochMillis = 0L
                    ),
                    statusBanner = null
                )
            }
        }
    }

    fun reportMinorDetected() {
        activatePersistentMinorLock()
    }

    private fun activatePersistentMinorLock() {
        val lockUntil = System.currentTimeMillis() + ConsentAgreement.MINOR_LOCK_DURATION_MS
        _uiState.update { state ->
            state.copy(
                stage = GameStage.AGE_CONSENT_GATE,
                consentAgreement = ConsentAgreement(
                    allPlayersOver18 = false,
                    termsAccepted = false,
                    privacyPolicyAccepted = false,
                    mutualConsentConfirmed = false,
                    birthDayInput = "",
                    birthMonthInput = "",
                    birthYearInput = "",
                    isBirthDateConfirmed = false,
                    birthDateError = null,
                    minorLockUntilEpochMillis = lockUntil,
                    isMinorBlocked = true
                ),
                hasEnteredSession = false,
                statusBanner = "⛔ Acceso bloqueado por 24 horas: Pacto Nocturno es exclusivo para mayores de 18 años."
            )
        }
        viewModelScope.launch {
            preferencesRepository.setMinorLockUntil(lockUntil)
        }
    }

    fun resetMinorBlock() {
        val nowMs = System.currentTimeMillis()
        val lockUntil = _uiState.value.consentAgreement.minorLockUntilEpochMillis
        if (lockUntil > nowMs) return
        _uiState.update { state ->
            state.copy(
                consentAgreement = state.consentAgreement.copy(
                    birthDayInput = "",
                    birthMonthInput = "",
                    birthYearInput = "",
                    isBirthDateConfirmed = false,
                    birthDateError = null,
                    minorLockUntilEpochMillis = 0L,
                    isMinorBlocked = false,
                    allPlayersOver18 = false
                ),
                statusBanner = null
            )
        }
        viewModelScope.launch {
            preferencesRepository.setMinorLockUntil(0L)
        }
    }

    fun acceptAllConsentClauses() {
        _uiState.update { state ->
            if (state.consentAgreement.isEffectivelyMinorBlocked()) return@update state
            state.copy(
                consentAgreement = state.consentAgreement.copy(
                    allPlayersOver18 = true,
                    termsAccepted = true,
                    privacyPolicyAccepted = true,
                    mutualConsentConfirmed = true,
                    isMinorBlocked = false
                )
            )
        }
    }

    fun enterGameAfterConsent() {
        val current = _uiState.value
        if (!current.canEnterGame || current.consentAgreement.isEffectivelyMinorBlocked()) return
        userManuallyOpenedConsent = false
        val nextStage = when {
            current.hasEnteredSession && current.players.isNotEmpty() -> GameStage.DICE_ORDER
            current.preferences.hasSeenFirstLaunchGuide -> GameStage.DICE_ORDER
            else -> GameStage.HOW_TO_PLAY
        }
        _uiState.update {
            it.copy(
                stage = nextStage,
                hasEnteredSession = true,
                statusBanner = null
            )
        }
        viewModelScope.launch {
            preferencesRepository.markFirstLaunchConsentAccepted()
        }
    }

    fun continueFromHowToPlay() {
        _uiState.update {
            it.copy(
                stage = GameStage.DICE_ORDER,
                hasEnteredSession = true,
                statusBanner = if (it.players.isEmpty()) {
                    "Agrega a los jugadores y tiren los dados para definir el número de cada uno."
                } else null
            )
        }
        viewModelScope.launch {
            preferencesRepository.markFirstLaunchGuideSeen()
        }
    }

    fun openHowToPlay() {
        if (_uiState.value.stage == GameStage.REVEAL_CARD) return
        diceRollJob?.cancel()
        _uiState.update {
            it.copy(
                stage = GameStage.HOW_TO_PLAY,
                isRollingDice = false,
                rollingPlayerId = null
            )
        }
    }

    fun openConsentGate() {
        if (_uiState.value.stage == GameStage.REVEAL_CARD) return
        userManuallyOpenedConsent = true
        diceRollJob?.cancel()
        _uiState.update {
            it.copy(
                stage = GameStage.AGE_CONSENT_GATE,
                isRollingDice = false,
                rollingPlayerId = null
            )
        }
    }

    // ---- GAME MODE & PLAYERS MANAGEMENT ----

    fun setGameMode(mode: GameMode) {
        val currentState = _uiState.value
        if (currentState.stage == GameStage.REVEAL_CARD || currentState.isRollingDice) return
        _uiState.update { state ->
            val banner = when {
                mode == GameMode.PAREJAS && state.players.size > 2 ->
                    "💘 Modo Parejas requiere exactamente 2 jugadores (tienes ${state.players.size}). Deja solo 2 o pulsa recortar."
                mode == GameMode.PAREJAS && state.players.size < 2 ->
                    "💘 Modo Parejas activado: agrega ${2 - state.players.size} jugador(es) para jugar a solas."
                mode == GameMode.PAREJAS ->
                    "💘 Modo Parejas listo con ${state.players[0].name} y ${state.players[1].name}."
                else -> null
            }
            state.copy(
                gameMode = mode,
                statusBanner = banner
            )
        }
    }

    fun setCouplesFocus(focus: CouplesFocus) {
        val currentState = _uiState.value
        if (currentState.stage == GameStage.REVEAL_CARD || currentState.isRollingDice) return
        _uiState.update { state ->
            state.copy(
                couplesFocus = focus,
                statusBanner = "${focus.badge}: ${focus.subtitle}"
            )
        }
    }

    fun trimPlayersToCouple() {
        val currentState = _uiState.value
        if (currentState.stage == GameStage.REVEAL_CARD || currentState.players.size <= 2) return
        _uiState.update { state ->
            val couple = state.players.take(2)
            val reindexed = if (couple.all { it.diceTotal != null }) {
                sortAndAssignTurnOrder(couple)
            } else {
                couple.mapIndexed { index, player -> player.copy(turnOrder = index + 1) }
            }
            state.copy(
                players = reindexed,
                activePlayerIndex = 0,
                selectedPartnerId = null,
                challengeDicePartnerId = null,
                statusBanner = "💘 Pareja lista: ${reindexed[0].name} y ${reindexed[1].name}."
            )
        }
    }

    fun addPlayer(
        rawName: String,
        avatarEmoji: String,
        genderOverride: PlayerGender? = null
    ) {
        val currentState = _uiState.value
        if (currentState.isCouplesMode && currentState.players.size >= 2) {
            _uiState.update {
                it.copy(statusBanner = "💘 Modo Parejas admite máximo 2 jugadores. Quita uno o cambia a Modo Fiesta.")
            }
            return
        }
        val formatted = NameGenderDetector.formatDisplayName(rawName)
        if (formatted.isEmpty()) return
        val detectedGender = genderOverride ?: NameGenderDetector.detect(formatted)
        val newPlayer = Player(
            id = UUID.randomUUID().toString(),
            name = formatted,
            avatarEmoji = avatarEmoji,
            gender = detectedGender,
            turnOrder = currentState.players.size + 1
        )
        _uiState.update { state ->
            val updated = state.players + newPlayer
            state.copy(
                players = updated,
                statusBanner = if (state.isCouplesMode && updated.size == 2) {
                    "💘 ¡Pareja completa (${updated[0].name} y ${updated[1].name})! Tiren los dados o comiencen."
                } else null
            )
        }
    }

    fun editPlayer(
        playerId: String,
        rawName: String,
        gender: PlayerGender
    ) {
        val formatted = NameGenderDetector.formatDisplayName(rawName)
        if (formatted.isEmpty()) return
        _uiState.update { state ->
            state.copy(
                players = state.players.map { player ->
                    if (player.id == playerId) {
                        player.copy(name = formatted, gender = gender)
                    } else player
                }
            )
        }
    }

    fun updatePlayerGender(playerId: String, gender: PlayerGender) {
        _uiState.update { state ->
            state.copy(
                players = state.players.map { player ->
                    if (player.id == playerId) player.copy(gender = gender) else player
                }
            )
        }
    }

    fun removePlayer(playerId: String) {
        if (_uiState.value.stage == GameStage.REVEAL_CARD) return
        _uiState.update { state ->
            val updated = state.players.filterNot { it.id == playerId }
            val reindexed = if (updated.isNotEmpty() && updated.all { it.diceTotal != null }) {
                sortAndAssignTurnOrder(updated)
            } else {
                updated.mapIndexed { index, player -> player.copy(turnOrder = index + 1) }
            }
            val safeIndex = if (reindexed.isEmpty()) 0 else state.activePlayerIndex.coerceIn(0, reindexed.lastIndex)
            val safeStage = if (reindexed.isEmpty() && state.stage == GameStage.PICK_CARD) {
                GameStage.DICE_ORDER
            } else {
                state.stage
            }
            state.copy(
                players = reindexed,
                activePlayerIndex = safeIndex,
                stage = safeStage,
                selectedPartnerId = if (state.selectedPartnerId == playerId) null else state.selectedPartnerId,
                challengeDicePartnerId = if (state.challengeDicePartnerId == playerId) null else state.challengeDicePartnerId
            )
        }
    }

    fun advanceTurn() {
        if (_uiState.value.stage == GameStage.REVEAL_CARD) return
        _uiState.update { state ->
            if (state.players.isEmpty()) return@update state
            val nextIndex = (state.activePlayerIndex + 1) % state.players.size
            state.copy(
                activePlayerIndex = nextIndex,
                selectedPartnerId = null,
                challengeDiceDie1 = null,
                challengeDiceDie2 = null,
                challengeDicePartnerId = null
            )
        }
    }

    fun resetScoresAndShots() {
        _uiState.update { state ->
            state.copy(
                players = state.players.map {
                    it.copy(
                        score = 0,
                        shotsTaken = 0,
                        completedRetos = 0,
                        failedRetos = 0
                    )
                },
                activePlayerIndex = 0,
                statusBanner = "Marcador reiniciado."
            )
        }
    }

    // ---- DICE ROLL PLAYER NUMBER & TURN ORDER ----

    fun rollDiceForPlayer(playerId: String) {
        if (_uiState.value.isRollingDice) return
        diceRollJob?.cancel()
        diceRollJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isRollingDice = true,
                    rollingPlayerId = playerId,
                    statusBanner = null
                )
            }
            repeat(5) {
                val p1 = Random.nextInt(1, 7)
                val p2 = Random.nextInt(1, 7)
                _uiState.update { state ->
                    state.copy(
                        players = state.players.map { player ->
                            if (player.id == playerId) player.copy(die1 = p1, die2 = p2) else player
                        }
                    )
                }
                delay(70L)
            }

            val final1 = Random.nextInt(1, 7)
            val final2 = Random.nextInt(1, 7)
            _uiState.update { state ->
                val updated = state.players.map { player ->
                    if (player.id == playerId) player.copy(die1 = final1, die2 = final2) else player
                }
                val allRolled = updated.all { it.diceTotal != null }
                val ordered = if (allRolled) sortAndAssignTurnOrder(updated) else updated
                state.copy(
                    players = ordered,
                    activePlayerIndex = if (allRolled) 0 else state.activePlayerIndex,
                    isRollingDice = false,
                    rollingPlayerId = null,
                    statusBanner = if (allRolled) {
                        "¡Números listos! Jugador #1: ${ordered.firstOrNull()?.name.orEmpty()}."
                    } else null
                )
            }
        }
    }

    fun rollDiceForAllPlayers() {
        val current = _uiState.value
        if (current.isRollingDice || current.players.isEmpty()) return
        diceRollJob?.cancel()
        diceRollJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isRollingDice = true,
                    rollingPlayerId = null,
                    statusBanner = null
                )
            }
            repeat(6) {
                _uiState.update { state ->
                    state.copy(
                        players = state.players.map { player ->
                            player.copy(
                                die1 = Random.nextInt(1, 7),
                                die2 = Random.nextInt(1, 7)
                            )
                        }
                    )
                }
                delay(75L)
            }
            _uiState.update { state ->
                val rolled = state.players.map { player ->
                    player.copy(die1 = Random.nextInt(1, 7), die2 = Random.nextInt(1, 7))
                }
                val ordered = sortAndAssignTurnOrder(rolled)
                state.copy(
                    players = ordered,
                    activePlayerIndex = 0,
                    isRollingDice = false,
                    rollingPlayerId = null,
                    statusBanner = "¡Números asignados! Empieza Jugador #1: ${ordered.firstOrNull()?.name.orEmpty()}."
                )
            }
        }
    }

    private fun sortAndAssignTurnOrder(list: List<Player>): List<Player> {
        return list.sortedWith(
            compareByDescending<Player> { it.diceTotal ?: 0 }
                .thenByDescending { it.die1 ?: 0 }
                .thenBy { it.name }
        ).mapIndexed { index, player ->
            player.copy(turnOrder = index + 1)
        }
    }

    fun startCardGameWithDiceOrder() {
        val currentState = _uiState.value
        if (!currentState.canEnterGame) {
            openConsentGate()
            return
        }
        val currentPlayers = currentState.players
        if (currentPlayers.isEmpty()) return
        if (currentState.isCouplesMode && currentPlayers.size != 2) {
            _uiState.update {
                it.copy(
                    statusBanner = "💘 Modo Parejas es exclusivo para 2 jugadores (ahora hay ${currentPlayers.size})."
                )
            }
            return
        }

        val ordered = if (currentPlayers.all { it.diceTotal != null }) {
            sortAndAssignTurnOrder(currentPlayers)
        } else {
            currentPlayers.map { player ->
                player.copy(
                    die1 = player.die1 ?: Random.nextInt(1, 7),
                    die2 = player.die2 ?: Random.nextInt(1, 7)
                )
            }.let(::sortAndAssignTurnOrder)
        }
        _uiState.update {
            it.copy(
                players = ordered,
                activePlayerIndex = 0,
                stage = GameStage.PICK_CARD,
                currentCard = null,
                selectedPartnerId = null,
                challengeDiceDie1 = null,
                challengeDiceDie2 = null,
                challengeDicePartnerId = null,
                isRollingChallengeDice = false,
                statusBanner = null
            )
        }
    }

    fun openDiceLobby() {
        if (_uiState.value.stage == GameStage.REVEAL_CARD) return
        diceRollJob?.cancel()
        _uiState.update {
            it.copy(
                stage = GameStage.DICE_ORDER,
                isRollingDice = false,
                rollingPlayerId = null,
                selectedPartnerId = null,
                statusBanner = null
            )
        }
    }

    fun clearDiceRolls() {
        diceRollJob?.cancel()
        _uiState.update { state ->
            state.copy(
                players = state.players.mapIndexed { index, player ->
                    player.copy(die1 = null, die2 = null, turnOrder = index + 1)
                },
                activePlayerIndex = 0,
                isRollingDice = false,
                rollingPlayerId = null,
                statusBanner = null
            )
        }
    }

    // ---- CARD PICKING (LOCKED ONCE REVEALED) & DICE PARTNER ROLL ----

    fun drawCardFromDeck(intensity: ChallengeIntensity) {
        val currentState = _uiState.value
        if (currentState.players.isEmpty()) {
            openDiceLobby()
            return
        }
        if (currentState.isCouplesMode && currentState.players.size != 2) {
            openDiceLobby()
            return
        }
        if (currentState.stage == GameStage.REVEAL_CARD) return

        val drawn = ChallengeDeckSelector.pickChallenge(
            intensity = intensity,
            activeGender = currentState.activePlayer.gender,
            allChallenges = currentState.activeCatalog,
            usedCardIds = usedCardIds
        )

        _uiState.update {
            it.copy(
                stage = GameStage.REVEAL_CARD,
                currentCard = drawn,
                selectedPartnerId = null,
                challengeDiceDie1 = null,
                challengeDiceDie2 = null,
                challengeDicePartnerId = null,
                isRollingChallengeDice = false,
                showPunishmentRoulette = false,
                selectedPunishment = null,
                statusBanner = null
            )
        }
    }

    fun rollDiceForChallengePartner() {
        val currentState = _uiState.value
        val card = currentState.currentCard ?: return
        val candidates = currentState.otherPlayers
        if (!card.requiresDiceRollPartner ||
            candidates.isEmpty() ||
            currentState.challengeDicePartnerId != null ||
            currentState.isRollingChallengeDice
        ) {
            return
        }

        challengeDiceRollJob?.cancel()
        challengeDiceRollJob = viewModelScope.launch {
            _uiState.update { it.copy(isRollingChallengeDice = true) }

            val targetPlayer = ChallengePartnerSelector.pickWeightedPartner(
                activeGender = currentState.activePlayer.gender,
                otherPlayers = candidates
            ) ?: candidates.random()
            val targetNumber = targetPlayer.turnOrder ?: (currentState.players.indexOf(targetPlayer) + 1)
            val useTwoDice = currentState.players.size > 6

            repeat(6) {
                _uiState.update { state ->
                    state.copy(
                        challengeDiceDie1 = Random.nextInt(1, 7),
                        challengeDiceDie2 = if (useTwoDice) Random.nextInt(1, 7) else null
                    )
                }
                delay(70L)
            }

            val (finalDie1, finalDie2) = splitNumberAcrossDice(targetNumber, useTwoDice)
            _uiState.update { state ->
                state.copy(
                    challengeDiceDie1 = finalDie1,
                    challengeDiceDie2 = finalDie2,
                    challengeDicePartnerId = targetPlayer.id,
                    isRollingChallengeDice = false
                )
            }
        }
    }

    private fun splitNumberAcrossDice(targetNumber: Int, useTwoDice: Boolean): Pair<Int, Int?> {
        if (!useTwoDice && targetNumber in 1..6) {
            return targetNumber to null
        }
        if (targetNumber in 2..12) {
            val minD1 = (targetNumber - 6).coerceAtLeast(1)
            val maxD1 = (targetNumber - 1).coerceAtMost(6)
            val d1 = if (minD1 <= maxD1) Random.nextInt(minD1, maxD1 + 1) else 1
            val d2 = (targetNumber - d1).coerceIn(1, 6)
            return d1 to d2
        }
        return Random.nextInt(1, 7) to Random.nextInt(1, 7)
    }

    fun selectPartner(partnerId: String) {
        _uiState.update { state ->
            val toggled = if (state.selectedPartnerId == partnerId) null else partnerId
            state.copy(selectedPartnerId = toggled)
        }
    }

    fun setTargetWinnerScore(score: Int) {
        if (score < 30) return
        _uiState.update { it.copy(targetWinnerScore = score) }
    }

    fun completeCardSuccess() {
        val currentState = _uiState.value
        val card = currentState.currentCard ?: return
        if (currentState.players.isEmpty()) return
        if (!currentState.canConfirmCardCompletion) return

        val playerName = currentState.activePlayer.name
        val partnerName = currentState.challengeDicePartner?.name ?: currentState.selectedPartner?.name
        val earnedPoints = ChallengePointsCalculator.pointsFor(
            intensity = card.intensity,
            type = card.type,
            targetWinnerScore = currentState.targetWinnerScore
        )
        _uiState.update { state ->
            var reachedTargetPlayerId: String? = null
            val updatedPlayers = state.players.mapIndexed { idx, p ->
                if (idx == state.activePlayerIndex) {
                    val newScore = p.score + earnedPoints
                    if (newScore >= state.targetWinnerScore) {
                        reachedTargetPlayerId = p.id
                    }
                    p.copy(
                        score = newScore,
                        completedRetos = p.completedRetos + 1
                    )
                } else p
            }

            if (reachedTargetPlayerId != null) {
                state.copy(
                    players = updatedPlayers,
                    stage = GameStage.GAME_FINISHED,
                    winnerPlayerId = reachedTargetPlayerId,
                    showFinishDisclaimerDialog = true,
                    currentCard = null,
                    selectedPartnerId = null,
                    challengeDiceDie1 = null,
                    challengeDiceDie2 = null,
                    challengeDicePartnerId = null,
                    isRollingChallengeDice = false,
                    showPunishmentRoulette = false,
                    selectedPunishment = null,
                    statusBanner = "🏆 ¡$playerName alcanzó la meta de ${state.targetWinnerScore} pts!"
                )
            } else {
                val nextIdx = (state.activePlayerIndex + 1) % updatedPlayers.size
                val nextPlayer = updatedPlayers[nextIdx]
                val nextOrder = nextPlayer.turnOrder ?: (nextIdx + 1)
                val partnerNote = if (partnerName != null) " (con $partnerName)" else ""
                state.copy(
                    players = updatedPlayers,
                    activePlayerIndex = nextIdx,
                    stage = GameStage.PICK_CARD,
                    currentCard = null,
                    selectedPartnerId = null,
                    challengeDiceDie1 = null,
                    challengeDiceDie2 = null,
                    challengeDicePartnerId = null,
                    isRollingChallengeDice = false,
                    showPunishmentRoulette = false,
                    selectedPunishment = null,
                    statusBanner = "¡Cumplido, $playerName$partnerNote! +$earnedPoints pts. Sigue Jugador #$nextOrder (${nextPlayer.name})."
                )
            }
        }
        viewModelScope.launch { preferencesRepository.incrementRetosDone() }
    }

    fun finishGameNow() {
        val currentState = _uiState.value
        if (currentState.stage == GameStage.REVEAL_CARD || currentState.players.isEmpty()) return
        val topPlayer = currentState.players.maxByOrNull { it.score }
        _uiState.update { state ->
            state.copy(
                stage = GameStage.GAME_FINISHED,
                winnerPlayerId = topPlayer?.id,
                showFinishDisclaimerDialog = true,
                currentCard = null,
                selectedPartnerId = null,
                challengeDiceDie1 = null,
                challengeDiceDie2 = null,
                challengeDicePartnerId = null,
                isRollingChallengeDice = false,
                showPunishmentRoulette = false,
                selectedPunishment = null
            )
        }
    }

    fun dismissFinishDisclaimerDialog() {
        _uiState.update { it.copy(showFinishDisclaimerDialog = false) }
    }

    fun playAgainSamePlayers() {
        _uiState.update { state ->
            state.copy(
                players = state.players.map {
                    it.copy(
                        score = 0,
                        shotsTaken = 0,
                        completedRetos = 0,
                        failedRetos = 0,
                        die1 = null,
                        die2 = null
                    )
                },
                activePlayerIndex = 0,
                winnerPlayerId = null,
                showFinishDisclaimerDialog = false,
                showPunishmentRoulette = false,
                selectedPunishment = null,
                stage = GameStage.DICE_ORDER,
                statusBanner = "Nueva partida lista. ¡Tiren los dados para asignar números!"
            )
        }
    }

    fun declineAndDrinkShots() {
        val currentState = _uiState.value
        val card = currentState.currentCard ?: return
        if (currentState.players.isEmpty()) return

        val shots = card.shotsPenalty
        val playerName = currentState.activePlayer.name
        val shotWord = if (shots == 1) {
            currentState.regionalProfile.drinkWordSingular
        } else {
            currentState.regionalProfile.drinkWordPlural
        }

        _uiState.update { state ->
            val updatedPlayers = state.players.mapIndexed { idx, p ->
                if (idx == state.activePlayerIndex) {
                    p.copy(
                        shotsTaken = p.shotsTaken + shots,
                        failedRetos = p.failedRetos + 1
                    )
                } else p
            }
            val nextIdx = (state.activePlayerIndex + 1) % updatedPlayers.size
            val nextPlayer = updatedPlayers[nextIdx]
            val nextOrder = nextPlayer.turnOrder ?: (nextIdx + 1)
            state.copy(
                players = updatedPlayers,
                activePlayerIndex = nextIdx,
                stage = GameStage.PICK_CARD,
                currentCard = null,
                selectedPartnerId = null,
                challengeDiceDie1 = null,
                challengeDiceDie2 = null,
                challengeDicePartnerId = null,
                isRollingChallengeDice = false,
                showPunishmentRoulette = false,
                selectedPunishment = null,
                statusBanner = "🥃 $playerName toma $shots $shotWord (0 pts). Turno de Jugador #$nextOrder (${nextPlayer.name})."
            )
        }
        viewModelScope.launch { preferencesRepository.incrementShotsServed(shots) }
    }

    // ---- RULETA INTERACTIVA DE CASTIGOS / PRENDAS RÁPIDAS (+18) ----

    fun openPunishmentRoulette() {
        val currentState = _uiState.value
        val card = currentState.currentCard ?: return
        if (currentState.stage != GameStage.REVEAL_CARD || currentState.players.isEmpty()) return
        if (!card.isAdult18 && card.intensity != ChallengeIntensity.PICANTE_18) return
        _uiState.update {
            it.copy(
                showPunishmentRoulette = true,
                selectedPunishment = null
            )
        }
    }

    fun dismissPunishmentRoulette() {
        val currentState = _uiState.value
        // Solo se permite cerrar antes de girar; una vez salido un castigo queda fijado.
        if (currentState.selectedPunishment != null) return
        _uiState.update { it.copy(showPunishmentRoulette = false) }
    }

    fun recordPunishmentSpinResult(option: PunishmentSpinOption) {
        val currentState = _uiState.value
        if (!currentState.showPunishmentRoulette) return
        _uiState.update { it.copy(selectedPunishment = option) }
    }

    fun confirmPunishmentAndAdvanceTurn() {
        val currentState = _uiState.value
        val option = currentState.selectedPunishment ?: return
        if (currentState.players.isEmpty()) return

        val extraShots = option.extraShots.coerceAtLeast(0)
        val playerName = currentState.activePlayer.name
        val punishmentTitle = option.resolvedTitle(
            profile = currentState.regionalProfile,
            partnerName = currentState.partnerPlayer?.name
        )

        _uiState.update { state ->
            val updatedPlayers = state.players.mapIndexed { idx, p ->
                if (idx == state.activePlayerIndex) {
                    p.copy(
                        shotsTaken = p.shotsTaken + extraShots,
                        failedRetos = p.failedRetos + 1
                    )
                } else p
            }
            val nextIdx = (state.activePlayerIndex + 1) % updatedPlayers.size
            val nextPlayer = updatedPlayers[nextIdx]
            val nextOrder = nextPlayer.turnOrder ?: (nextIdx + 1)
            val shotsNote = if (extraShots > 0) {
                val word = if (extraShots == 1) {
                    state.regionalProfile.drinkWordSingular
                } else {
                    state.regionalProfile.drinkWordPlural
                }
                " (+$extraShots $word)"
            } else ""
            state.copy(
                players = updatedPlayers,
                activePlayerIndex = nextIdx,
                stage = GameStage.PICK_CARD,
                currentCard = null,
                selectedPartnerId = null,
                challengeDiceDie1 = null,
                challengeDiceDie2 = null,
                challengeDicePartnerId = null,
                isRollingChallengeDice = false,
                showPunishmentRoulette = false,
                selectedPunishment = null,
                statusBanner = "🎡 $playerName cumplió castigo: $punishmentTitle$shotsNote (0 pts). Sigue Jugador #$nextOrder (${nextPlayer.name})."
            )
        }
        if (extraShots > 0) {
            viewModelScope.launch { preferencesRepository.incrementShotsServed(extraShots) }
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setHapticsEnabled(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setSoundEnabled(enabled) }
    }

    fun setRequireAgeCheckEveryLaunch(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setRequireAgeCheckEveryLaunch(enabled) }
    }

    fun saveGithubRepoAndCheck(rawInput: String) {
        if (!BuildConfig.ENABLE_GITHUB_APK_UPDATES) return
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) {
            viewModelScope.launch {
                preferencesRepository.setGithubRepoSlug("")
                _uiState.update {
                    it.copy(
                        isCheckingUpdates = false,
                        updateCheckResult = UpdateCheckResult.NotConfigured,
                        updateBannerDismissed = false
                    )
                }
            }
            return
        }

        val normalized = GitHubRepoSlugParser.normalize(trimmed)
        if (normalized.isEmpty()) {
            _uiState.update {
                it.copy(
                    isCheckingUpdates = false,
                    updateCheckResult = UpdateCheckResult.Error(
                        "Formato inválido. Escribe usuario/repositorio (ej: tu-usuario/Pacto-Nocturno) o pega el enlace de GitHub."
                    ),
                    updateBannerDismissed = false
                )
            }
            return
        }

        viewModelScope.launch {
            preferencesRepository.setGithubRepoSlug(normalized)
            checkForAppUpdates(normalized)
        }
    }

    fun checkForAppUpdates(repoOverride: String? = null) {
        if (!BuildConfig.ENABLE_GITHUB_APK_UPDATES) return
        val rawRepo = repoOverride
            ?: _uiState.value.preferences.githubRepoSlug.ifBlank { BuildConfig.DEFAULT_GITHUB_REPO }
        val slug = GitHubRepoSlugParser.normalize(rawRepo)
        if (slug.isEmpty()) {
            _uiState.update {
                it.copy(
                    isCheckingUpdates = false,
                    updateCheckResult = UpdateCheckResult.NotConfigured
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingUpdates = true, updateBannerDismissed = false) }
            val result = updateChecker.checkLatestRelease(
                rawRepoSlug = slug,
                currentVersionName = BuildConfig.VERSION_NAME,
                currentVersionCode = BuildConfig.VERSION_CODE
            )
            _uiState.update {
                it.copy(
                    isCheckingUpdates = false,
                    updateCheckResult = result
                )
            }
        }
    }

    fun dismissUpdateNotice() {
        _uiState.update { it.copy(updateBannerDismissed = true) }
    }

    override fun onCleared() {
        super.onCleared()
        diceRollJob?.cancel()
        challengeDiceRollJob?.cancel()
        locationJob?.cancel()
    }
}
