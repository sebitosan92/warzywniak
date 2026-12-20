package com.example.warzywniak.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.warzywniak.data.CozyCatalog
import com.example.warzywniak.data.GameRepository
import com.example.warzywniak.data.ThemeCatalog
import com.example.warzywniak.data.CafeEvening
import com.example.warzywniak.domain.GameEngine
import com.example.warzywniak.domain.MoveOutcome
import com.example.warzywniak.domain.SpawnOutcome
import com.example.warzywniak.feedback.HapticController
import com.example.warzywniak.feedback.SoundPlayer
import com.example.warzywniak.model.AchievementRewardType
import com.example.warzywniak.model.AppSettings
import com.example.warzywniak.model.BoardSaveState
import com.example.warzywniak.model.BoosterType
import com.example.warzywniak.model.CozyProfileState
import com.example.warzywniak.model.ThemeConfig
import com.example.warzywniak.model.TileObstacle
import com.example.warzywniak.model.TileState
import com.example.warzywniak.model.TutorialStep
import com.example.warzywniak.model.UpgradeType
import com.example.warzywniak.model.WheelPrizeType
import com.example.warzywniak.update.AppUpdateStatus
import com.example.warzywniak.update.GitHubUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FloatingLabelState(
    val cellIndex: Int,
    val text: String,
    val isDiscovery: Boolean,
    val nonce: Long
)

data class MergeAnimState(
    val fromIndex: Int,
    val toIndex: Int,
    val mergedLevel: Int,
    val sourceLevel: Int,
    val targetLevel: Int,
    val isNewDiscovery: Boolean,
    val nonce: Long
)

data class LastMove(
    val before: BoardSaveState, val profile: CozyProfileState,
    val after: BoardSaveState, val afterProfile: CozyProfileState
)

data class GameUiState(
    val activeTheme: ThemeConfig,
    val boardState: BoardSaveState,
    val settings: AppSettings,
    val lastMove: LastMove? = null,
    val selectedCellIndex: Int? = null,
    val highlightedPair: Pair<Int, Int>? = null,
    val isDeleteMode: Boolean = false,
    val activeBooster: BoosterType? = null,
    val pendingDeleteIndex: Int? = null,
    val floatingLabel: FloatingLabelState? = null,
    val mergeAnim: MergeAnimState? = null,
    val spawnPopIndex: Int? = null,
    val spawnNonce: Long = 0L,
    val unlockedCellIndex: Int? = null,
    val unlockNonce: Long = 0L,
    val coinPopupCell: Int? = null,
    val coinPopupAmount: Int = 0,
    val coinPopupNonce: Long = 0L,
    val comboCount: Int = 0,
    val statusBanner: String? = null,
    val showThemePicker: Boolean = false,
    val showShopDialog: Boolean = false,
    val shopInitialTab: Int = 0,
    val showWheelDialog: Boolean = false,
    val showEnergyDialog: Boolean = false,
    val lastWheelPrize: WheelPrizeType? = null,
    val lastWheelSliceIndex: Int? = null,
    val wheelSpinNonce: Long = 0L,
    val showFinalOrderCompletedDialog: Boolean = false,
    val themeCompletions: Map<String, Boolean> = emptyMap(),
    val showBackpackDialog: Boolean = false,
    val showInfoDialog: Boolean = false,
    val inspectedItemLevel: Int? = null,
    val showStageRewardDialog: Boolean = false,
    val completedStageNumber: Int = 1,
    val carriedOverItemsCount: Int = 0,
    val lastCoinsEarned: Int = 0,
    val lastStageStarsEarned: Int = 3,
    val lastStageGemsEarned: Int = 0,
    val lastStageBonusBooster: BoosterType? = null,
    val particleBurstCell: Int? = null,
    val particleBurstNonce: Long = 0L,
    val particleBurstIsIce: Boolean = false,
    val revealedIndices: List<Int> = emptyList(),
    val cozyProfile: CozyProfileState = CozyProfileState(),
    val showAchievementsDialog: Boolean = false,
    val showStageMapDialog: Boolean = false,
    val showBubbleDialog: Boolean = false,
    val activeLoveNoteText: String? = null,
    val appVersionName: String = "1.0.0",
    val githubRepoSlug: String = GitHubUpdater.DEFAULT_GITHUB_REPO,
    val updateStatus: AppUpdateStatus = AppUpdateStatus.Idle
) {
    val canUndo: Boolean get() = lastMove != null &&
        lastMove.after === boardState && lastMove.afterProfile === cozyProfile

    val isShovelMode: Boolean
        get() = activeBooster == BoosterType.SHOVEL

    val unclaimedAchievementsCount: Int
        get() = cozyProfile.unlockedAchievements.count { it !in cozyProfile.claimedAchievements }

    val nextUnlockIndex: Int?
        get() = GameEngine.nextCellToUnlock(boardState)

    val orderProgressCount: Int
        get() = orderProgressFor(0)

    val canDeliverOrder: Boolean
        get() = canDeliverOrderAt(0)

    val canDeliverAnyOrder: Boolean
        get() = boardState.orders.indices.any { GameEngine.canDeliverOrder(boardState, it) }

    fun canDeliverOrderAt(index: Int): Boolean =
        GameEngine.canDeliverOrder(boardState, index)

    fun orderProgressFor(index: Int): Int {
        val order = boardState.orders.getOrNull(index) ?: return 0
        return GameEngine.countItemsOfLevel(boardState, order.targetLevel)
    }

    val isBoardFull: Boolean
        get() = GameEngine.isBoardFull(boardState)

    val canClaimStageReward: Boolean
        get() = GameEngine.canClaimStageReward(boardState)

    val projectedStars: Int
        get() = GameEngine.starsForMoves(boardState.stageMovesUsed, boardState.stageParMoves)

    val remainingParMoves: Int
        get() = (boardState.stageParMoves - boardState.stageMovesUsed).coerceAtLeast(0)

    val canClaimDailyChest: Boolean
        get() = boardState.dailyHarvestProgress >= boardState.dailyHarvestTarget

    val chapterName: String
        get() = GameEngine.chapterNameForStage(boardState.stageIndex)

    val isGreenhouseStage: Boolean
        get() = GameEngine.isGreenhouseStage(boardState.stageIndex)
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(application)
    private val soundPlayer = SoundPlayer(application)
    private val haptics = HapticController(application)

    private var labelClearJob: Job? = null
    private var bannerClearJob: Job? = null
    private var mergeClearJob: Job? = null
    private var effectClearJob: Job? = null
    private var coinPopupClearJob: Job? = null
    private var comboResetJob: Job? = null
    private var updateJob: Job? = null

    private var lastMergeWallMs: Long = 0L
    private var currentCombo: Int = 0

    private val _uiState: MutableStateFlow<GameUiState>
    val uiState: StateFlow<GameUiState>

    init {
        val initialThemeId = repository.loadActiveThemeId()
        val initialTheme = ThemeCatalog.byId(initialThemeId)
        val rawInitialBoard = repository.loadOrCreateBoardState(initialTheme)
        val initialBoard = GameEngine.syncOfflineEnergyAndDaily(
            state = rawInitialBoard,
            nowEpochMs = System.currentTimeMillis(),
            currentEpochDay = LocalDate.now().toEpochDay()
        )
        if (initialBoard != rawInitialBoard) {
            repository.saveBoardState(initialBoard)
        }
        val initialSettings = repository.loadSettings()
        val completions = loadAllCompletions()
        val initialCozy = repository.loadCozyProfile()
        val installedVersion = GitHubUpdater.getInstalledVersionName(application)
        val savedRepo = repository.loadGitHubRepo()

        _uiState = MutableStateFlow(
            GameUiState(
                activeTheme = initialTheme,
                boardState = initialBoard,
                settings = initialSettings,
                themeCompletions = completions,
                cozyProfile = initialCozy,
                appVersionName = installedVersion,
                githubRepoSlug = savedRepo
            )
        )
        uiState = _uiState.asStateFlow()
        evaluateAndUnlockAchievements(initialBoard, initialCozy)

        viewModelScope.launch(Dispatchers.IO) {
            GitHubUpdater.cleanupStaleApks(application)
        }

        // Okresowa synchronizacja energii (+1 co 20s) i resetu dziennego w trakcie gry
        viewModelScope.launch {
            while (true) {
                delay(GameEngine.ENERGY_REGEN_INTERVAL_MS)
                var updatedBoardToSave: BoardSaveState? = null
                _uiState.update { state ->
                    val synced = GameEngine.syncOfflineEnergyAndDaily(
                        state = state.boardState,
                        nowEpochMs = System.currentTimeMillis(),
                        currentEpochDay = LocalDate.now().toEpochDay()
                    )
                    if (synced !== state.boardState && synced != state.boardState) {
                        updatedBoardToSave = synced
                        state.copy(boardState = synced,
                            lastMove = if (state.canUndo && synced.dailyEpochDay == state.boardState.dailyEpochDay)
                                state.lastMove?.copy(after = synced) else null)
                    } else {
                        state
                    }
                }
                updatedBoardToSave?.let { repository.saveBoardState(it) }
            }
        }
    }

    private fun evaluateAndUnlockAchievements(
        board: BoardSaveState,
        profile: CozyProfileState,
        announce: Boolean = true
    ): CozyProfileState {
        val evaluated = CozyCatalog.evaluateUnlockedAchievements(
            board = board,
            profile = profile,
            allHighestLevels = repository.loadAllHighestDiscovered()
        )
        val newlyUnlocked = evaluated.size > profile.unlockedAchievements.size
        val updated = if (evaluated != profile.unlockedAchievements) {
            profile.copy(unlockedAchievements = evaluated)
        } else {
            profile
        }
        if (updated != _uiState.value.cozyProfile) {
            repository.saveCozyProfile(updated)
            _uiState.update { it.copy(cozyProfile = updated) }
        }
        if (newlyUnlocked && announce) {
            showBanner("Nowe osiągnięcie w Albumie! 🏆")
        }
        return updated
    }

    private fun loadAllCompletions(): Map<String, Boolean> =
        ThemeCatalog.allThemes.associate { theme ->
            theme.id to repository.isThemeFinalCompleted(theme.id)
        }

    fun onCellTapped(index: Int) {
        val current = _uiState.value
        val board = current.boardState
        val cellCount = board.cellCount

        val activeBooster = current.activeBooster
        if (activeBooster != null) {
            if (index !in 0 until cellCount) return
            val outcome = GameEngine.applyBooster(board, activeBooster, index, current.activeTheme)
            if (outcome == null) {
                soundPlayer.playError(current.settings.soundEnabled)
                haptics.warning(current.settings.vibrationEnabled)
                val reasonMsg = when (activeBooster) {
                    BoosterType.SHOVEL -> "Dotknij przeszkody lub zakrytego/karmelowego pola!"
                    BoosterType.WATERING_CAN -> "Dotknij otwartego lub karmelowego pola (nie zakrytego)!"
                    BoosterType.FERTILIZER -> "Dotknij otwartego warzywa poniżej maks. poziomu!"
                }
                showBanner(reasonMsg)
                return
            }

            repository.saveBoardState(outcome.newState)
            if (outcome.unlockedCell || activeBooster == BoosterType.SHOVEL) {
                soundPlayer.playTileUnlock(current.settings.soundEnabled)
            } else {
                soundPlayer.playDiscovery(current.settings.soundEnabled)
            }
            haptics.discovery(current.settings.vibrationEnabled)

            val now = System.nanoTime()
            val hasCoins = outcome.coinsEarned > 0
            val dugWithShovel = activeBooster == BoosterType.SHOVEL
            var updatedProfile = current.cozyProfile
            if (dugWithShovel) {
                updatedProfile = updatedProfile.copy(
                    totalTreasuresDug = updatedProfile.totalTreasuresDug + 1
                )
            }
            val evaluated = CozyCatalog.evaluateUnlockedAchievements(
                board = outcome.newState,
                profile = updatedProfile,
                allHighestLevels = repository.loadAllHighestDiscovered()
            )
            val unlockedNewAch = evaluated.size > current.cozyProfile.unlockedAchievements.size
            updatedProfile = updatedProfile.copy(unlockedAchievements = evaluated)
            if (updatedProfile != current.cozyProfile) {
                repository.saveCozyProfile(updatedProfile)
            }

            val newlyRevealed = outcome.affectedIndices.filter { it != index }
            _uiState.update {
                it.copy(
                    boardState = outcome.newState,
                    cozyProfile = updatedProfile,
                    activeBooster = null,
                    selectedCellIndex = null,
                    highlightedPair = null,
                    unlockedCellIndex = if (outcome.unlockedCell) index else it.unlockedCellIndex,
                    unlockNonce = if (outcome.unlockedCell) now else it.unlockNonce,
                    revealedIndices = if (outcome.unlockedCell) newlyRevealed else emptyList(),
                    spawnPopIndex = if (activeBooster == BoosterType.FERTILIZER) index else it.spawnPopIndex,
                    spawnNonce = if (activeBooster == BoosterType.FERTILIZER) now else it.spawnNonce,
                    particleBurstCell = index,
                    particleBurstNonce = now,
                    particleBurstIsIce = false,
                    coinPopupCell = if (hasCoins) index else it.coinPopupCell,
                    coinPopupAmount = if (hasCoins) outcome.coinsEarned else it.coinPopupAmount,
                    coinPopupNonce = if (hasCoins) now else it.coinPopupNonce,
                    lastCoinsEarned = if (hasCoins) outcome.coinsEarned else it.lastCoinsEarned
                )
            }
            scheduleEffectClear(now)
            if (hasCoins) {
                scheduleCoinPopupClear(now)
            }

            val baseBanner = when (activeBooster) {
                BoosterType.SHOVEL -> when {
                    outcome.unlockedCell && hasCoins -> "Odkopano pole ze skarbem! +${outcome.coinsEarned} monet"
                    outcome.unlockedCell -> "Odkopano nowe pole na planszy!"
                    hasCoins -> "Usunięto przeszkodę! +${outcome.coinsEarned} monet"
                    else -> "Użyto Łopatki!"
                }
                BoosterType.WATERING_CAN -> when {
                    hasCoins -> "Podlano ogród! +${outcome.coinsEarned} monet"
                    else -> "Podlano ogród i wyrosły nowe pędy!"
                }
                BoosterType.FERTILIZER -> {
                    val upgradedLevel = outcome.newState.grid.getOrNull(index)
                    val upgradedName = upgradedLevel?.let { current.activeTheme.itemForLevel(it)?.name }
                    if (upgradedName != null) "Nawóz zadziałał: $upgradedName!" else "Nawóz ulepszył warzywo!"
                }
            }
            val finalBanner = if (unlockedNewAch) {
                "$baseBanner • Nowe osiągnięcie w Albumie! 🏆"
            } else {
                baseBanner
            }
            showBanner(finalBanner)
            return
        }

        if (index == board.bubbleIndex) {
            haptics.tap(current.settings.vibrationEnabled)
            _uiState.update {
                it.copy(
                    selectedCellIndex = null,
                    isDeleteMode = false,
                    showBubbleDialog = true
                )
            }
            return
        }

        if (current.isDeleteMode) {
            if (GameEngine.canDragFromCell(board, index)) {
                haptics.tap(current.settings.vibrationEnabled)
                _uiState.update { it.copy(pendingDeleteIndex = index) }
            }
            return
        }

        val obstacle = board.tileObstacles.getOrElse(index) { TileObstacle.NONE }
        val selected = current.selectedCellIndex
        if (selected == null) {
            if (obstacle != TileObstacle.NONE) {
                haptics.tap(current.settings.vibrationEnabled)
                showBanner(obstacleHintMessage(obstacle))
                return
            }
            if (GameEngine.canDragFromCell(board, index)) {
                haptics.tap(current.settings.vibrationEnabled)
                _uiState.update {
                    it.copy(
                        selectedCellIndex = index,
                        highlightedPair = null
                    )
                }
            }
            return
        }

        if (selected == index) {
            _uiState.update { it.copy(selectedCellIndex = null) }
            return
        }

        val outcome = GameEngine.moveOrMerge(board, selected, index, current.activeTheme)
        when (outcome) {
            is MoveOutcome.Merged, is MoveOutcome.Moved -> {
                handleMoveOutcome(outcome)
            }
            MoveOutcome.Rejected -> {
                if (obstacle != TileObstacle.NONE) {
                    haptics.warning(current.settings.vibrationEnabled)
                    _uiState.update { it.copy(selectedCellIndex = null) }
                    showBanner(obstacleHintMessage(obstacle))
                } else if (GameEngine.canDragFromCell(board, index)) {
                    haptics.tap(current.settings.vibrationEnabled)
                    _uiState.update { it.copy(selectedCellIndex = index) }
                } else {
                    soundPlayer.playError(current.settings.soundEnabled)
                    haptics.warning(current.settings.vibrationEnabled)
                    _uiState.update { it.copy(selectedCellIndex = null) }
                }
            }
        }
    }

    private fun obstacleHintMessage(obstacle: TileObstacle): String = when (obstacle) {
        TileObstacle.FROZEN_ICE -> "Lód: połącz takie samo warzywo z lodem, aby go skruszyć!"
        TileObstacle.CATERPILLAR -> "Gąsienica: połącz parę obok lub użyj Łopatki/Konewki!"
        TileObstacle.STONE_BOULDER,
        TileObstacle.STONE_CRACKED -> "Głaz: połącz pary obok (2×) lub rozbij go Łopatką!"
        TileObstacle.WEEDS -> "Chwasty: połącz parę obok lub użyj Konewki/Łopatki!"
        TileObstacle.CRACKED_CRATE -> "Skrzynka: połącz parę obok lub rozbij ją Łopatką!"
        TileObstacle.NONE -> ""
    }

    fun onCellDragCompleted(fromIndex: Int, toIndex: Int?) {
        val current = _uiState.value
        val cellCount = current.boardState.cellCount
        if (current.activeBooster != null || current.isDeleteMode) return
        if (toIndex == null ||
            toIndex == fromIndex ||
            fromIndex !in 0 until cellCount ||
            toIndex !in 0 until cellCount
        ) {
            _uiState.update { it.copy(selectedCellIndex = null) }
            return
        }
        val outcome = GameEngine.moveOrMerge(current.boardState, fromIndex, toIndex, current.activeTheme)
        if (outcome == MoveOutcome.Rejected) {
            soundPlayer.playError(current.settings.soundEnabled)
            haptics.warning(current.settings.vibrationEnabled)
            _uiState.update { it.copy(selectedCellIndex = null) }
        } else {
            handleMoveOutcome(outcome)
        }
    }

    private fun handleMoveOutcome(outcome: MoveOutcome) {
        val before = _uiState.value
        applyMove(outcome)
        rememberMove(before)
    }

    private fun rememberMove(before: GameUiState) {
        _uiState.update { after ->
            if (before.boardState === after.boardState) after
            else after.copy(lastMove = LastMove(before.boardState, before.cozyProfile,
                after.boardState, after.cozyProfile))
        }
    }

    fun undo() {
        val current = _uiState.value
        val move = current.lastMove ?: return
        if (!current.canUndo) return
        val board = move.before.copy(energy = current.boardState.energy,
            lastEnergyTimestampMs = current.boardState.lastEnergyTimestampMs)
        currentCombo = 0
        lastMergeWallMs = 0
        repository.saveBoardState(board)
        repository.saveCozyProfile(move.profile)
        _uiState.value = current.copy(boardState = board, cozyProfile = move.profile,
            lastMove = null, comboCount = 0, selectedCellIndex = null, highlightedPair = null,
            activeBooster = null, isDeleteMode = false, mergeAnim = null, floatingLabel = null,
            particleBurstCell = null, unlockedCellIndex = null, revealedIndices = emptyList(),
            coinPopupCell = null, statusBanner = null)
    }

    fun updatePreferences(settings: AppSettings) {
        repository.saveSettings(settings)
        _uiState.update { it.copy(settings = settings) }
    }

    fun exportGame() = repository.exportGame()

    fun importGame(raw: String) {
        repository.importGame(raw)
        val theme = ThemeCatalog.byId(repository.loadActiveThemeId())
        val board = GameEngine.syncOfflineEnergyAndDaily(repository.loadOrCreateBoardState(theme),
            System.currentTimeMillis(), LocalDate.now().toEpochDay())
        val old = _uiState.value
        currentCombo = 0
        lastMergeWallMs = 0
        _uiState.value = GameUiState(theme, board, old.settings, cozyProfile = repository.loadCozyProfile(),
            themeCompletions = loadAllCompletions(), appVersionName = old.appVersionName,
            githubRepoSlug = old.githubRepoSlug, updateStatus = old.updateStatus)
        showBanner("Wczytano zapis gry")
    }

    fun finishReplay(replay: BoardSaveState) {
        val current = _uiState.value
        val board = GameEngine.recordReplay(current.boardState, replay)
        repository.saveBoardState(board)
        _uiState.update { it.copy(boardState = board, lastMove = null) }
    }

    private fun applyMove(outcome: MoveOutcome) {
        val current = _uiState.value
        when (outcome) {
            is MoveOutcome.Moved -> {
                repository.saveBoardState(outcome.newState)
                haptics.tap(current.settings.vibrationEnabled)
                _uiState.update {
                    it.copy(
                        boardState = outcome.newState,
                        selectedCellIndex = null,
                        highlightedPair = null,
                        activeBooster = null,
                        statusBanner = null
                    )
                }
            }
            is MoveOutcome.Merged -> {
                val prevFromLevel = current.boardState.grid.getOrNull(outcome.fromIndex) ?: (outcome.newLevel - 1)
                val prevToLevel = current.boardState.grid.getOrNull(outcome.toIndex) ?: (outcome.newLevel - 1)

                val nowWall = System.currentTimeMillis()
                currentCombo = if (nowWall - lastMergeWallMs <= 3500L) {
                    currentCombo + 1
                } else {
                    1
                }
                lastMergeWallMs = nowWall

                val comboBonus = if (currentCombo >= 2) currentCombo else 0
                val finalBoardState = if (comboBonus > 0) {
                    outcome.newState.copy(coins = outcome.newState.coins + comboBonus)
                } else {
                    outcome.newState
                }
                val totalCoinsEarned = outcome.coinsEarned + comboBonus
                repository.saveBoardState(finalBoardState)

                val mergedItem = current.activeTheme.itemForLevel(outcome.newLevel)
                val now = System.nanoTime()

                when {
                    outcome.isSpecialDiscovery -> {
                        soundPlayer.playSleighBells(current.settings.soundEnabled)
                        haptics.discovery(current.settings.vibrationEnabled)
                    }
                    outcome.isNewDiscovery || outcome.caughtLadybug -> {
                        soundPlayer.playDiscovery(current.settings.soundEnabled)
                        haptics.discovery(current.settings.vibrationEnabled)
                    }
                    outcome.unlockedSemiLocked || outcome.clearedObstacleCount > 0 -> {
                        soundPlayer.playTileUnlock(current.settings.soundEnabled)
                        haptics.discovery(current.settings.vibrationEnabled)
                    }
                    else -> {
                        soundPlayer.playMerge(current.settings.soundEnabled, outcome.newLevel)
                        haptics.merge(current.settings.vibrationEnabled)
                    }
                }

                val itemName = mergedItem?.name ?: ""
                val discoveryPart = when {
                    itemName.isNotEmpty() && outcome.isNewDiscovery && current.boardState.tutorialStep == TutorialStep.DONE ->
                        "Nowość: $itemName!"
                    itemName.isNotEmpty() && current.boardState.tutorialStep == TutorialStep.DRAG_MERGE ->
                        itemName
                    else -> null
                }
                val luckyPart = if (outcome.wasLuckyJump) "Szczęśliwy skok! +2" else null
                val comboPart = if (currentCombo >= 2) "Combo x$currentCombo! +$comboBonus" else null
                val gemsPart = if (outcome.gemsEarned > 0) "+${outcome.gemsEarned} 💎" else null
                val combinedParts = listOfNotNull(discoveryPart, luckyPart, comboPart, gemsPart)
                val finalLabelText = combinedParts.joinToString(" • ")
                val showLabel = finalLabelText.isNotEmpty()

                val treasureMessage = when {
                    outcome.treasureWildFound && outcome.treasureCoinsFound > 0 ->
                        "Skarb! Karta WILD i +${outcome.treasureCoinsFound} monet!"
                    outcome.treasureWildFound ->
                        "Skarb! Znaleziono kartę WILD!"
                    outcome.treasureCoinsFound > 0 ->
                        "Skarb! Znaleziono +${outcome.treasureCoinsFound} monet!"
                    else -> null
                }

                val prevProfile = current.cozyProfile
                val foundTreasure = outcome.treasureCoinsFound > 0 || outcome.treasureWildFound
                val nextProfileBase = prevProfile.copy(
                    totalLadybugsCaught = prevProfile.totalLadybugsCaught + if (outcome.caughtLadybug) 1 else 0,
                    totalBubblesPopped = prevProfile.totalBubblesPopped + if (outcome.autoPoppedBubbleCoins > 0) 1 else 0,
                    totalTreasuresDug = prevProfile.totalTreasuresDug + if (foundTreasure) 1 else 0,
                    highestComboEver = maxOf(prevProfile.highestComboEver, currentCombo)
                )
                val evaluatedUnlocked = CozyCatalog.evaluateUnlockedAchievements(
                    board = finalBoardState,
                    profile = nextProfileBase,
                    allHighestLevels = repository.loadAllHighestDiscovered()
                )
                val unlockedNewAch = evaluatedUnlocked.size > prevProfile.unlockedAchievements.size
                val finalProfile = nextProfileBase.copy(unlockedAchievements = evaluatedUnlocked)
                if (finalProfile != prevProfile) {
                    repository.saveCozyProfile(finalProfile)
                }

                val ladybugMessage = if (outcome.caughtLadybug) {
                    "Złapano biedronkę! +${GameEngine.LADYBUG_COIN_BONUS} monet i +1 rzut x3!"
                } else {
                    null
                }
                val obstacleMessage = when {
                    outcome.gemsEarned > 0 && outcome.clearedObstacleCount > 0 ->
                        "Rozbito przeszkodę! +${outcome.gemsEarned} 💎"
                    outcome.shatteredIce -> "Skruszono lód!"
                    outcome.clearedObstacleCount > 0 -> "Usunięto przeszkodę!"
                    else -> null
                }
                val achMessage = if (unlockedNewAch) "Nowe osiągnięcie w Albumie! 🏆" else null
                val combinedBanner = listOfNotNull(treasureMessage, ladybugMessage, obstacleMessage, achMessage)
                    .joinToString(" • ")
                    .takeIf { it.isNotEmpty() }
                    ?: if (outcome.autoPoppedBubbleCoins > 0) {
                        "Bańka pękła! +${outcome.autoPoppedBubbleCoins} monet"
                    } else {
                        null
                    }

                _uiState.update {
                    it.copy(
                        boardState = finalBoardState,
                        cozyProfile = finalProfile,
                        selectedCellIndex = null,
                        highlightedPair = null,
                        isDeleteMode = false,
                        activeBooster = null,
                        statusBanner = combinedBanner,
                        lastCoinsEarned = totalCoinsEarned,
                        comboCount = if (currentCombo >= 2) currentCombo else 0,
                        coinPopupCell = if (totalCoinsEarned > 0) outcome.toIndex else it.coinPopupCell,
                        coinPopupAmount = if (totalCoinsEarned > 0) totalCoinsEarned else it.coinPopupAmount,
                        coinPopupNonce = if (totalCoinsEarned > 0) now else it.coinPopupNonce,
                        particleBurstCell = outcome.toIndex,
                        particleBurstNonce = now,
                        particleBurstIsIce = outcome.shatteredIce,
                        unlockedCellIndex = if (outcome.unlockedSemiLocked) outcome.toIndex else it.unlockedCellIndex,
                        unlockNonce = if (outcome.unlockedSemiLocked) now else it.unlockNonce,
                        revealedIndices = outcome.revealedIndices,
                        mergeAnim = MergeAnimState(
                            fromIndex = outcome.fromIndex,
                            toIndex = outcome.toIndex,
                            mergedLevel = outcome.newLevel,
                            sourceLevel = prevFromLevel,
                            targetLevel = prevToLevel,
                            isNewDiscovery = outcome.isNewDiscovery || outcome.wasLuckyJump,
                            nonce = now
                        ),
                        floatingLabel = if (showLabel) {
                            FloatingLabelState(
                                cellIndex = outcome.toIndex,
                                text = finalLabelText,
                                isDiscovery = outcome.isNewDiscovery || outcome.wasLuckyJump,
                                nonce = now
                            )
                        } else {
                            it.floatingLabel
                        }
                    )
                }

                if (combinedBanner != null) {
                    showBanner(combinedBanner)
                }

                mergeClearJob?.cancel()
                mergeClearJob = viewModelScope.launch {
                    delay(320L)
                    _uiState.update { state ->
                        if (state.mergeAnim?.nonce == now) state.copy(mergeAnim = null) else state
                    }
                }

                if (totalCoinsEarned > 0) {
                    scheduleCoinPopupClear(now)
                }

                scheduleEffectClear(now)

                comboResetJob?.cancel()
                comboResetJob = viewModelScope.launch {
                    delay(3600L)
                    _uiState.update { it.copy(comboCount = 0) }
                }

                if (showLabel) {
                    labelClearJob?.cancel()
                    labelClearJob = viewModelScope.launch {
                        delay(1800L)
                        _uiState.update { state ->
                            if (state.floatingLabel?.nonce == now) state.copy(floatingLabel = null) else state
                        }
                    }
                }
            }
            MoveOutcome.Rejected -> Unit
        }
    }

    fun onGeneratorClicked() {
        val current = _uiState.value
        val outcome = GameEngine.spawnFromGenerator(current.boardState, current.activeTheme, zen = current.settings.zen)

        when (outcome) {
            is SpawnOutcome.Spawned -> {
                val updatedBoard = if (
                    current.boardState.energy >= current.boardState.maxEnergy &&
                    outcome.newState.energy < outcome.newState.maxEnergy
                ) {
                    outcome.newState.copy(lastEnergyTimestampMs = System.currentTimeMillis())
                } else {
                    outcome.newState
                }
                repository.saveBoardState(updatedBoard)
                soundPlayer.playSpawn(current.settings.soundEnabled)
                haptics.tap(current.settings.vibrationEnabled)
                val now = System.nanoTime()

                val prevProfile = current.cozyProfile
                val nextProfileBase = if (outcome.autoPoppedBubbleCoins > 0) {
                    prevProfile.copy(totalBubblesPopped = prevProfile.totalBubblesPopped + 1)
                } else {
                    prevProfile
                }
                val evaluatedUnlocked = CozyCatalog.evaluateUnlockedAchievements(
                    board = updatedBoard,
                    profile = nextProfileBase,
                    allHighestLevels = repository.loadAllHighestDiscovered()
                )
                val unlockedNewAch = evaluatedUnlocked.size > prevProfile.unlockedAchievements.size
                val finalProfile = nextProfileBase.copy(unlockedAchievements = evaluatedUnlocked)
                if (finalProfile != prevProfile) {
                    repository.saveCozyProfile(finalProfile)
                }

                _uiState.update {
                    it.copy(
                        boardState = updatedBoard,
                        cozyProfile = finalProfile,
                        selectedCellIndex = null,
                        highlightedPair = null,
                        isDeleteMode = false,
                        activeBooster = null,
                        spawnPopIndex = outcome.index,
                        spawnNonce = now,
                        statusBanner = null
                    )
                }
                when {
                    unlockedNewAch -> showBanner("Nowe osiągnięcie w Albumie! 🏆")
                    outcome.spawnedLadybugIndex != null -> showBanner("Pojawiła się biedronka! Połącz ją po bonus!")
                    outcome.autoPoppedBubbleCoins > 0 -> showBanner("Bańka pękła! +${outcome.autoPoppedBubbleCoins} monet")
                }
            }
            is SpawnOutcome.BoardFullWithPair -> {
                soundPlayer.playError(current.settings.soundEnabled)
                haptics.warning(current.settings.vibrationEnabled)
                _uiState.update {
                    it.copy(
                        selectedCellIndex = null,
                        highlightedPair = outcome.pairIndices,
                        isDeleteMode = false,
                        activeBooster = null
                    )
                }
                showBanner("Plansza pełna! Połącz podświetloną parę.")
            }
            is SpawnOutcome.BoardFullNoPairs -> {
                soundPlayer.playError(current.settings.soundEnabled)
                haptics.warning(current.settings.vibrationEnabled)
                val msg = if (outcome.orderReady) {
                    "Brak wolnych pól i par! Dostarcz gotowe zamówienie lub schowaj przedmiot."
                } else {
                    "Brak wolnych pól i par! Wybierz przedmiot na planszy, aby go usunąć."
                }
                _uiState.update {
                    it.copy(
                        selectedCellIndex = null,
                        highlightedPair = null,
                        isDeleteMode = true,
                        activeBooster = null
                    )
                }
                showBanner(msg, durationMs = 4200L)
            }
            SpawnOutcome.OutOfEnergy -> {
                soundPlayer.playError(current.settings.soundEnabled)
                haptics.warning(current.settings.vibrationEnabled)
                _uiState.update { it.copy(showEnergyDialog = true) }
                showBanner("Brak energii! Odnów ją za monety lub w Kole Fortuny.")
            }
        }
    }

    fun onDeliverOrderClicked(orderIndex: Int = 0) {
        val current = _uiState.value
        val result = GameEngine.deliverOrder(current.boardState, current.activeTheme, orderIndex) ?: return

        if (current.boardState.tutorialStep == TutorialStep.DELIVER_ORDER) {
            repository.markTutorialCompleted()
        }


        soundPlayer.playOrderDelivered(current.settings.soundEnabled)
        if (result.unlockedCellIndex != null) {
            soundPlayer.playTileUnlock(current.settings.soundEnabled)
        }
        haptics.discovery(current.settings.vibrationEnabled)

        val updatedCompletions = current.themeCompletions.toMutableMap()
        if (result.newState.finalOrderCompleted) {
            updatedCompletions[current.activeTheme.id] = true
        }

        val now = System.nanoTime()
        val popupCell = result.consumedIndices.firstOrNull() ?: result.unlockedCellIndex
        val hasCoinsPopup = result.coinsEarned > 0 && popupCell != null
        val burstCell = result.unlockedCellIndex ?: result.consumedIndices.firstOrNull()

        val prevProfile = current.cozyProfile
        var loveNoteToShow: String? = null
        var nextProfileBase = if (current.activeTheme.id == ThemeCatalog.KAWIARNIA_ID) CafeEvening.delivered(prevProfile) else prevProfile
        if (result.completedLoveOrder) {
            val pickedNote = CozyCatalog.pickNextLoveNote(
                seenNotes = prevProfile.unlockedLoveNotes,
                customNote = prevProfile.customLoveNote,
                extraCustomNotes = prevProfile.customLoveNotes,
                lastShownNote = current.activeLoveNoteText
            )
            loveNoteToShow = pickedNote
            val nextUnlockedNotes = if (pickedNote.isNotBlank() && pickedNote !in prevProfile.unlockedLoveNotes) {
                prevProfile.unlockedLoveNotes + pickedNote
            } else {
                prevProfile.unlockedLoveNotes
            }
            nextProfileBase = nextProfileBase.copy(
                totalLoveNotesRead = prevProfile.totalLoveNotesRead + 1,
                unlockedLoveNotes = nextUnlockedNotes
            )
        }
        if (result.treasureCoinsFound > 0 || result.treasureWildFound) {
            nextProfileBase = nextProfileBase.copy(totalTreasuresDug = nextProfileBase.totalTreasuresDug + 1)
        }
        val evaluatedUnlocked = CozyCatalog.evaluateUnlockedAchievements(
            board = result.newState,
            profile = nextProfileBase,
            allHighestLevels = repository.loadAllHighestDiscovered()
        )
        val unlockedNewAch = evaluatedUnlocked.size > prevProfile.unlockedAchievements.size
        val finalProfile = nextProfileBase.copy(unlockedAchievements = evaluatedUnlocked)
        repository.saveBoardState(result.newState,finalProfile.takeIf { it != prevProfile })

        _uiState.update {
            it.copy(
                boardState = result.newState,
                cozyProfile = finalProfile,
                selectedCellIndex = null,
                highlightedPair = null,
                isDeleteMode = false,
                activeBooster = null,
                unlockedCellIndex = result.unlockedCellIndex,
                unlockNonce = if (result.unlockedCellIndex != null) now else it.unlockNonce,
                revealedIndices = result.revealedIndices,
                lastCoinsEarned = result.coinsEarned,
                coinPopupCell = if (hasCoinsPopup) popupCell else it.coinPopupCell,
                coinPopupAmount = if (hasCoinsPopup) result.coinsEarned else it.coinPopupAmount,
                coinPopupNonce = if (hasCoinsPopup) now else it.coinPopupNonce,
                particleBurstCell = burstCell,
                particleBurstNonce = if (burstCell != null) now else it.particleBurstNonce,
                particleBurstIsIce = false,
                showFinalOrderCompletedDialog = result.completedFinalOrderNow,
                activeLoveNoteText = loveNoteToShow ?: it.activeLoveNoteText,
                themeCompletions = updatedCompletions
            )
        }

        if (hasCoinsPopup) {
            scheduleCoinPopupClear(now)
        }
        if (burstCell != null) {
            scheduleEffectClear(now)
        }

        val orderBanner = when {
            result.treasureWildFound && result.treasureCoinsFound > 0 ->
                "Odblokowano pole ze skarbem: karta WILD i +${result.treasureCoinsFound} monet!"
            result.treasureWildFound ->
                "Odblokowano pole ze skarbem: karta WILD!"
            result.treasureCoinsFound > 0 ->
                "Odblokowano pole ze skarbem: +${result.treasureCoinsFound} monet!"
            result.unlockedCellIndex != null ->
                "Odblokowano nowe pole na planszy!"
            else -> null
        }
        val gemBonusBanner = if (result.gemsEarned > 0) "+${result.gemsEarned} 💎!" else null
        val combinedOrderBanner = listOfNotNull(
            orderBanner,
            gemBonusBanner,
            if (unlockedNewAch) "Nowe osiągnięcie w Albumie! 🏆" else null
        ).joinToString(" • ").takeIf { it.isNotEmpty() }
        if (combinedOrderBanner != null) {
            showBanner(combinedOrderBanner)
        }
    }

    fun onStoreSelectedInBackpack() {
        val selected = _uiState.value.selectedCellIndex ?: return
        onStoreCellInBackpack(selected)
    }

    fun onStoreCellInBackpack(index: Int) {
        val current = _uiState.value
        val capacity = current.boardState.shopUpgrades.backpackCapacity
        if (current.boardState.backpack.size >= capacity) {
            soundPlayer.playError(current.settings.soundEnabled)
            haptics.warning(current.settings.vibrationEnabled)
            showBanner("Plecak jest pełny (maks. $capacity)!")
            return
        }
        val updated = GameEngine.storeInBackpack(current.boardState, index)
        if (updated == current.boardState) return

        repository.saveBoardState(updated)
        soundPlayer.playSpawn(current.settings.soundEnabled)
        haptics.tap(current.settings.vibrationEnabled)
        _uiState.update {
            it.copy(
                boardState = updated,
                selectedCellIndex = null,
                highlightedPair = null,
                isDeleteMode = false,
                statusBanner = null
            )
        }
    }

    fun onRetrieveFromBackpack(slotIndex: Int) {
        val current = _uiState.value
        if (slotIndex !in current.boardState.backpack.indices) return
        val updated = GameEngine.retrieveFromBackpack(current.boardState, slotIndex)
        if (updated == current.boardState) {
            soundPlayer.playError(current.settings.soundEnabled)
            haptics.warning(current.settings.vibrationEnabled)
            showBanner("Brak wolnego pola na planszy!")
            return
        }

        val cellCount = current.boardState.cellCount
        val placedCell = (0 until cellCount).firstOrNull { idx ->
            current.boardState.grid[idx] == null && updated.grid[idx] != null
        }

        repository.saveBoardState(updated)
        soundPlayer.playSpawn(current.settings.soundEnabled)
        haptics.tap(current.settings.vibrationEnabled)
        val now = System.nanoTime()
        _uiState.update {
            it.copy(
                boardState = updated,
                selectedCellIndex = null,
                highlightedPair = null,
                spawnPopIndex = placedCell,
                spawnNonce = now,
                showBackpackDialog = if (updated.backpack.isEmpty()) false else it.showBackpackDialog,
                statusBanner = null
            )
        }
    }

    fun onToggleMultiplier() {
        val current = _uiState.value
        if (current.boardState.spawnMultiplier == 1 && current.boardState.coins < GameEngine.MULTIPLIER_X2_COST) {
            soundPlayer.playError(current.settings.soundEnabled)
            haptics.warning(current.settings.vibrationEnabled)
            showBanner("Potrzebujesz ${GameEngine.MULTIPLIER_X2_COST} monet, aby włączyć x2!")
            return
        }
        val updated = GameEngine.toggleMultiplier(current.boardState)
        if (updated == current.boardState) return
        repository.saveBoardState(updated)
        haptics.tap(current.settings.vibrationEnabled)
        _uiState.update { it.copy(boardState = updated) }
    }

    fun onClaimStageReward() {
        val current = _uiState.value
        val outcome = GameEngine.claimStageReward(current.boardState, current.activeTheme) ?: return

        repository.saveBoardState(outcome.newState)
        soundPlayer.playStageComplete(current.settings.soundEnabled)
        haptics.discovery(current.settings.vibrationEnabled)

        currentCombo = 0
        lastMergeWallMs = 0L
        comboResetJob?.cancel()

        _uiState.update {
            it.copy(
                boardState = outcome.newState,
                selectedCellIndex = null,
                highlightedPair = null,
                isDeleteMode = false,
                activeBooster = null,
                floatingLabel = null,
                mergeAnim = null,
                unlockedCellIndex = null,
                revealedIndices = emptyList(),
                particleBurstCell = null,
                coinPopupCell = null,
                comboCount = 0,
                completedStageNumber = outcome.completedStageNumber,
                carriedOverItemsCount = outcome.carriedItemsCount,
                lastCoinsEarned = outcome.bonusCoins,
                lastStageStarsEarned = outcome.starsEarned,
                lastStageGemsEarned = outcome.gemsEarned,
                lastStageBonusBooster = outcome.bonusBooster,
                showStageRewardDialog = true,
                statusBanner = null
            )
        }
    }

    fun onClaimDailyChest() {
        val current = _uiState.value
        val outcome = GameEngine.claimDailyHarvestChest(current.boardState)
        if (outcome == null) {
            val remaining = (current.boardState.dailyHarvestTarget - current.boardState.dailyHarvestProgress).coerceAtLeast(1)
            haptics.tap(current.settings.vibrationEnabled)
            showBanner("Dzienny Grind: połącz jeszcze $remaining plonów, aby otworzyć skrzynię!")
            return
        }
        repository.saveBoardState(outcome.newState)
        soundPlayer.playStageComplete(current.settings.soundEnabled)
        haptics.discovery(current.settings.vibrationEnabled)
        _uiState.update {
            it.copy(
                boardState = outcome.newState,
                lastCoinsEarned = outcome.coinsEarned
            )
        }
        showBanner("+${outcome.coinsEarned} 🪙 +${outcome.gemsEarned} 💎 +1 ${boosterPolishName(outcome.bonusBooster)}!")
    }

    fun openShopDialog(initialTab: Int = 0) {
        _uiState.update {
            it.copy(
                showShopDialog = true,
                shopInitialTab = initialTab.coerceIn(0, 2),
                statusBanner = null
            )
        }
    }

    fun closeShopDialog() {
        _uiState.update { it.copy(showShopDialog = false) }
    }

    fun onBuyBooster(type: BoosterType, useGems: Boolean) {
        val current = _uiState.value
        val updated = GameEngine.buyBooster(current.boardState, type, useGems)
        if (updated == null) {
            soundPlayer.playError(current.settings.soundEnabled)
            haptics.warning(current.settings.vibrationEnabled)
            showBanner(if (useGems) "Za mało diamentów!" else "Za mało monet!")
            return
        }
        repository.saveBoardState(updated)
        soundPlayer.playDiscovery(current.settings.soundEnabled)
        haptics.discovery(current.settings.vibrationEnabled)
        _uiState.update { it.copy(boardState = updated) }
        showBanner("Kupiono booster: ${boosterPolishName(type)}!")
    }

    fun onToggleBooster(type: BoosterType) {
        val current = _uiState.value
        if (current.activeBooster == type) {
            onCancelBooster()
            return
        }
        val board = current.boardState
        val count = when (type) {
            BoosterType.SHOVEL -> board.shovelBoosterCount
            BoosterType.WATERING_CAN -> board.wateringBoosterCount
            BoosterType.FERTILIZER -> board.fertilizerBoosterCount
        }
        if (count <= 0) {
            soundPlayer.playError(current.settings.soundEnabled)
            haptics.warning(current.settings.vibrationEnabled)
            _uiState.update {
                it.copy(
                    showShopDialog = true,
                    shopInitialTab = 0
                )
            }
            showBanner("Brak tego boostera — kup go w Sklepie!")
            return
        }
        haptics.tap(current.settings.vibrationEnabled)
        _uiState.update {
            it.copy(
                activeBooster = type,
                isDeleteMode = false,
                selectedCellIndex = null,
                pendingDeleteIndex = null,
                highlightedPair = null
            )
        }
        val promptMsg = when (type) {
            BoosterType.SHOVEL -> "Dotknij pola, aby użyć: Łopatka"
            BoosterType.WATERING_CAN -> "Dotknij pola, aby użyć: Konewka"
            BoosterType.FERTILIZER -> "Dotknij pola, aby użyć: Nawóz"
        }
        showBanner(promptMsg, durationMs = 5000L)
    }

    fun onCancelBooster() {
        bannerClearJob?.cancel()
        _uiState.update {
            it.copy(
                activeBooster = null,
                statusBanner = null
            )
        }
    }

    fun openWheelDialog() {
        _uiState.update {
            it.copy(
                showWheelDialog = true,
                showEnergyDialog = false,
                lastWheelPrize = null,
                lastWheelSliceIndex = null,
                statusBanner = null
            )
        }
    }

    fun closeWheelDialog() {
        _uiState.update { it.copy(showWheelDialog = false) }
    }

    fun onSpinWheel(payWithCoins: Boolean = false, payWithGems: Boolean = false) {
        val current = _uiState.value
        val outcome = GameEngine.spinWheel(
            state = current.boardState,
            payWithCoins = payWithCoins,
            payWithGems = payWithGems
        )
        if (outcome == null) {
            soundPlayer.playError(current.settings.soundEnabled)
            haptics.warning(current.settings.vibrationEnabled)
            val errMsg = when {
                payWithCoins -> "Za mało monet (${GameEngine.WHEEL_COIN_COST}) na obrót!"
                payWithGems -> "Za mało diamentów (${GameEngine.WHEEL_GEM_COST}) na obrót!"
                else -> "Brak darmowych obrotów!"
            }
            showBanner(errMsg)
            return
        }

        repository.saveBoardState(outcome.newState)
        if (outcome.prize == WheelPrizeType.COINS_250_JACKPOT || outcome.prize == WheelPrizeType.WILD_CARD) {
            soundPlayer.playStageComplete(current.settings.soundEnabled)
        } else {
            soundPlayer.playDiscovery(current.settings.soundEnabled)
        }
        haptics.discovery(current.settings.vibrationEnabled)

        _uiState.update {
            it.copy(
                boardState = outcome.newState,
                lastWheelPrize = outcome.prize,
                lastWheelSliceIndex = outcome.sliceIndex,
                wheelSpinNonce = System.nanoTime(),
                statusBanner = null
            )
        }
        evaluateAndUnlockAchievements(outcome.newState, current.cozyProfile, announce = false)
    }

    fun openEnergyDialog() {
        _uiState.update { it.copy(showEnergyDialog = true, statusBanner = null) }
    }

    fun closeEnergyDialog() {
        _uiState.update { it.copy(showEnergyDialog = false) }
    }

    fun onRefillEnergyCoins() {
        val current = _uiState.value
        val updated = GameEngine.refillEnergyWithCoins(current.boardState)
        if (updated == null) {
            soundPlayer.playError(current.settings.soundEnabled)
            haptics.warning(current.settings.vibrationEnabled)
            val msg = if (current.boardState.energy >= current.boardState.maxEnergy) {
                "Energia jest już pełna!"
            } else {
                "Potrzebujesz ${GameEngine.ENERGY_REFILL_COINS_COST} monet!"
            }
            showBanner(msg)
            return
        }
        repository.saveBoardState(updated)
        soundPlayer.playDiscovery(current.settings.soundEnabled)
        haptics.discovery(current.settings.vibrationEnabled)
        _uiState.update {
            it.copy(
                boardState = updated,
                showEnergyDialog = false
            )
        }
        showBanner("+25 Energii! ⚡")
    }

    fun onRefillEnergyGems() {
        val current = _uiState.value
        val updated = GameEngine.refillEnergyWithGems(current.boardState)
        if (updated == null) {
            soundPlayer.playError(current.settings.soundEnabled)
            haptics.warning(current.settings.vibrationEnabled)
            val msg = if (current.boardState.energy >= 100) {
                "Energia jest już maksymalna!"
            } else {
                "Potrzebujesz ${GameEngine.ENERGY_REFILL_GEMS_COST} diamentów!"
            }
            showBanner(msg)
            return
        }
        repository.saveBoardState(updated)
        soundPlayer.playDiscovery(current.settings.soundEnabled)
        haptics.discovery(current.settings.vibrationEnabled)
        _uiState.update {
            it.copy(
                boardState = updated,
                showEnergyDialog = false
            )
        }
        showBanner("Energia odnowiona! ⚡")
    }

    private fun boosterPolishName(type: BoosterType): String = when (type) {
        BoosterType.SHOVEL -> "Łopatka"
        BoosterType.WATERING_CAN -> "Konewka"
        BoosterType.FERTILIZER -> "Nawóz"
    }

    fun onBuyWildCard() {
        val current = _uiState.value
        val updated = GameEngine.buyWildCard(current.boardState)
        if (updated == null) {
            soundPlayer.playError(current.settings.soundEnabled)
            haptics.warning(current.settings.vibrationEnabled)
            showBanner("Brak miejsca lub za mało monet!")
            return
        }
        val placedCell = findNewlyPlacedCell(current.boardState, updated)
        val now = System.nanoTime()
        repository.saveBoardState(updated)
        soundPlayer.playDiscovery(current.settings.soundEnabled)
        haptics.discovery(current.settings.vibrationEnabled)
        _uiState.update {
            it.copy(
                boardState = updated,
                showShopDialog = false,
                selectedCellIndex = null,
                spawnPopIndex = placedCell,
                spawnNonce = if (placedCell != null) now else it.spawnNonce
            )
        }
        showBanner("Dodano kartę WILD!")
    }

    fun onBuySupply(level: Int, cost: Int) {
        val current = _uiState.value
        val updated = GameEngine.buySupplyItem(current.boardState, level, cost)
        if (updated == null) {
            soundPlayer.playError(current.settings.soundEnabled)
            haptics.warning(current.settings.vibrationEnabled)
            showBanner("Brak miejsca lub za mało monet!")
            return
        }
        val placedCell = findNewlyPlacedCell(current.boardState, updated)
        val now = System.nanoTime()
        val itemName = current.activeTheme.itemForLevel(level)?.name ?: "Poziom $level"
        repository.saveBoardState(updated)
        soundPlayer.playSpawn(current.settings.soundEnabled)
        haptics.discovery(current.settings.vibrationEnabled)
        _uiState.update {
            it.copy(
                boardState = updated,
                showShopDialog = false,
                selectedCellIndex = null,
                spawnPopIndex = placedCell,
                spawnNonce = if (placedCell != null) now else it.spawnNonce
            )
        }
        showBanner("Kupiono: $itemName!")
    }

    fun onBuyX3Pack() {
        val current = _uiState.value
        val updated = GameEngine.buyX3Pack(current.boardState)
        if (updated == null) {
            soundPlayer.playError(current.settings.soundEnabled)
            haptics.warning(current.settings.vibrationEnabled)
            showBanner("Za mało monet na Super-Koszyk x3!")
            return
        }
        repository.saveBoardState(updated)
        soundPlayer.playDiscovery(current.settings.soundEnabled)
        haptics.discovery(current.settings.vibrationEnabled)
        _uiState.update {
            it.copy(
                boardState = updated,
                showShopDialog = false
            )
        }
        showBanner("Aktywowano Super-Koszyk x3 (${updated.x3SpawnsLeft} rzutów)!")
    }

    fun onBuyUpgrade(type: UpgradeType) {
        val current = _uiState.value
        val updated = GameEngine.buyPermanentUpgrade(current.boardState, type)
        if (updated == null) {
            soundPlayer.playError(current.settings.soundEnabled)
            haptics.warning(current.settings.vibrationEnabled)
            showBanner("Za mało monet lub maksymalny poziom!")
            return
        }
        repository.saveBoardState(updated)
        soundPlayer.playDiscovery(current.settings.soundEnabled)
        haptics.discovery(current.settings.vibrationEnabled)
        _uiState.update { it.copy(boardState = updated) }
        val upgradeName = when (type) {
            UpgradeType.BACKPACK -> "Większy Plecak"
            UpgradeType.BASKET -> "Lepszy Koszyk"
            UpgradeType.PRICING -> "Lepszy Cennik"
            UpgradeType.LUCKY -> "Szczęśliwy Zbiór"
        }
        showBanner("Ulepszono: $upgradeName!")
    }

    fun onResetCurrentBoard() {
        val current = _uiState.value
        val freshRaw = repository.resetBoardState(current.activeTheme)
        val fresh = GameEngine.syncOfflineEnergyAndDaily(
            state = freshRaw,
            nowEpochMs = System.currentTimeMillis(),
            currentEpochDay = LocalDate.now().toEpochDay()
        )
        if (fresh != freshRaw) {
            repository.saveBoardState(fresh)
        }
        currentCombo = 0
        lastMergeWallMs = 0L
        comboResetJob?.cancel()
        coinPopupClearJob?.cancel()
        haptics.tap(current.settings.vibrationEnabled)
        _uiState.update {
            it.copy(
                boardState = fresh,
                selectedCellIndex = null,
                highlightedPair = null,
                isDeleteMode = false,
                activeBooster = null,
                pendingDeleteIndex = null,
                floatingLabel = null,
                mergeAnim = null,
                unlockedCellIndex = null,
                revealedIndices = emptyList(),
                particleBurstCell = null,
                coinPopupCell = null,
                coinPopupAmount = 0,
                comboCount = 0,
                completedStageNumber = 1,
                carriedOverItemsCount = 0,
                lastCoinsEarned = 0,
                lastStageStarsEarned = 3,
                lastStageGemsEarned = 0,
                lastStageBonusBooster = null,
                showShopDialog = false,
                shopInitialTab = 0,
                showWheelDialog = false,
                showEnergyDialog = false,
                lastWheelPrize = null,
                lastWheelSliceIndex = null,
                wheelSpinNonce = 0L,
                showStageRewardDialog = false,
                showBackpackDialog = false,
                showInfoDialog = false,
                showAchievementsDialog = false,
                showStageMapDialog = false,
                showBubbleDialog = false,
                activeLoveNoteText = null,
                inspectedItemLevel = null,
                statusBanner = null
            )
        }
    }

    fun onBuyMagicBubble() {
        val current = _uiState.value
        val bubbleIdx = current.boardState.bubbleIndex
        val updated = GameEngine.buyMagicBubble(current.boardState)
        if (updated == null) {
            soundPlayer.playError(current.settings.soundEnabled)
            haptics.warning(current.settings.vibrationEnabled)
            showBanner("Za mało monet na otwarcie bańki!")
            return
        }
        repository.saveBoardState(updated)
        soundPlayer.playDiscovery(current.settings.soundEnabled)
        haptics.discovery(current.settings.vibrationEnabled)

        val now = System.nanoTime()
        val nextProfile = current.cozyProfile.copy(
            totalBubblesPopped = current.cozyProfile.totalBubblesPopped + 1
        )
        repository.saveCozyProfile(nextProfile)

        _uiState.update {
            it.copy(
                boardState = updated,
                cozyProfile = nextProfile,
                showBubbleDialog = false,
                spawnPopIndex = bubbleIdx,
                spawnNonce = if (bubbleIdx != null) now else it.spawnNonce
            )
        }
        val finalProfile = evaluateAndUnlockAchievements(updated, nextProfile, announce = false)
        val unlockedNewAch = finalProfile.unlockedAchievements.size > nextProfile.unlockedAchievements.size
        val itemName = current.activeTheme.itemForLevel(current.boardState.bubbleLevel)?.name ?: "przedmiot"
        val msg = if (unlockedNewAch) {
            "Zatrzymano: $itemName! • Nowe osiągnięcie w Albumie! 🏆"
        } else {
            "Zatrzymano: $itemName!"
        }
        showBanner(msg)
    }

    fun onPopMagicBubbleFree() {
        val current = _uiState.value
        val bubbleIdx = current.boardState.bubbleIndex
        val updated = GameEngine.popMagicBubbleForCoins(current.boardState) ?: return
        repository.saveBoardState(updated)
        soundPlayer.playSpawn(current.settings.soundEnabled)
        haptics.tap(current.settings.vibrationEnabled)

        val now = System.nanoTime()
        val nextProfile = current.cozyProfile.copy(
            totalBubblesPopped = current.cozyProfile.totalBubblesPopped + 1
        )
        repository.saveCozyProfile(nextProfile)

        _uiState.update {
            it.copy(
                boardState = updated,
                cozyProfile = nextProfile,
                showBubbleDialog = false,
                coinPopupCell = bubbleIdx ?: it.coinPopupCell,
                coinPopupAmount = if (bubbleIdx != null) GameEngine.BUBBLE_FREE_POP_COINS else it.coinPopupAmount,
                coinPopupNonce = if (bubbleIdx != null) now else it.coinPopupNonce
            )
        }
        if (bubbleIdx != null) {
            scheduleCoinPopupClear(now)
        }
        val finalProfile = evaluateAndUnlockAchievements(updated, nextProfile, announce = false)
        val unlockedNewAch = finalProfile.unlockedAchievements.size > nextProfile.unlockedAchievements.size
        val msg = if (unlockedNewAch) {
            "+15 monet z bańki! • Nowe osiągnięcie w Albumie! 🏆"
        } else {
            "+15 monet z bańki!"
        }
        showBanner(msg)
    }

    fun dismissBubbleDialog() {
        _uiState.update { it.copy(showBubbleDialog = false) }
    }

    fun dismissLoveNoteDialog() {
        _uiState.update { it.copy(activeLoveNoteText = null) }
    }

    fun openAchievementsDialog() {
        _uiState.update { it.copy(showAchievementsDialog = true, statusBanner = null) }
    }

    fun closeAchievementsDialog() {
        _uiState.update { it.copy(showAchievementsDialog = false) }
    }

    fun openStageMapDialog() {
        _uiState.update { it.copy(showStageMapDialog = true, statusBanner = null) }
    }

    fun closeStageMapDialog() {
        _uiState.update { it.copy(showStageMapDialog = false) }
    }

    fun onDecorationTapped(decorId: String) {
        val current = _uiState.value
        if (decorId !in current.cozyProfile.activeDecorations) return
        soundPlayer.playCozyChime(current.settings.soundEnabled)
        haptics.tap(current.settings.vibrationEnabled)
        val msg = when (decorId) {
            "decor_cat" -> "Mruczek mruczy z zadowolenia! 🐾"
            "decor_gramophone" -> "Złota pozytywka wygrywa spokojną melodię 🎶"
            "decor_flowers" -> "Świeże kwiaty pachną w całym straganie 🌸"
            else -> "Przytulny detal poprawia nastrój! ✨"
        }
        showBanner(msg)
    }

    fun onClaimAchievement(achId: String) {
        val current = _uiState.value
        val ach = CozyCatalog.achievementById(achId) ?: return
        val profile = current.cozyProfile
        if (achId !in profile.unlockedAchievements || achId in profile.claimedAchievements) return

        val board = current.boardState
        var placedCell: Int? = null
        val updatedBoard = when (ach.rewardType) {
            AchievementRewardType.COINS -> {
                soundPlayer.playOrderDelivered(current.settings.soundEnabled)
                haptics.discovery(current.settings.vibrationEnabled)
                board.copy(coins = board.coins + ach.rewardCoins)
            }
            AchievementRewardType.WILD_CARD -> {
                soundPlayer.playDiscovery(current.settings.soundEnabled)
                haptics.discovery(current.settings.vibrationEnabled)
                val emptyOpen = (0 until board.cellCount).firstOrNull { idx ->
                    GameEngine.isEmptyOpenCell(board, idx)
                }
                when {
                    emptyOpen != null -> {
                        placedCell = emptyOpen
                        val updatedGrid = board.grid.toMutableList()
                        updatedGrid[emptyOpen] = GameEngine.WILD_CARD_LEVEL
                        board.copy(grid = updatedGrid)
                    }
                    board.backpack.size < board.shopUpgrades.backpackCapacity -> {
                        board.copy(backpack = board.backpack + GameEngine.WILD_CARD_LEVEL)
                    }
                    else -> {
                        board.copy(coins = board.coins + GameEngine.PRICE_WILD_CARD)
                    }
                }
            }
        }

        repository.saveBoardState(updatedBoard)
        val updatedProfile = profile.copy(
            claimedAchievements = profile.claimedAchievements + achId
        )
        repository.saveCozyProfile(updatedProfile)

        val now = System.nanoTime()
        _uiState.update {
            it.copy(
                boardState = updatedBoard,
                cozyProfile = updatedProfile,
                spawnPopIndex = placedCell ?: it.spawnPopIndex,
                spawnNonce = if (placedCell != null) now else it.spawnNonce
            )
        }
    }

    fun manageTown(action: com.example.warzywniak.domain.TownAction): String {
        val current = _uiState.value
        val result = com.example.warzywniak.domain.Town.apply(current.boardState,
            current.cozyProfile.town,action,System.currentTimeMillis())
        if (result.town != current.cozyProfile.town || result.board != current.boardState) {
            val profile = current.cozyProfile.copy(town=result.town)
            repository.saveBoardState(result.board,profile)
            _uiState.update { it.copy(boardState=result.board,cozyProfile=profile,lastMove=null,
                selectedCellIndex=null,highlightedPair=null,activeBooster=null,isDeleteMode=false) }
        }
        return result.message
    }

    fun startCafeEvening() {
        val current = _uiState.value
        if (current.activeTheme.id != ThemeCatalog.KAWIARNIA_ID ||
            !CafeEvening.available(current.boardState.coins,current.cozyProfile.cafeRemaining)) return
        val coins = current.boardState.coins - CafeEvening.cost
        val board = current.boardState.copy(coins=coins,spawnMultiplier =
            if (coins >= GameEngine.MULTIPLIER_X2_COST) current.boardState.spawnMultiplier else 1)
        val profile = current.cozyProfile.copy(cafeRemaining=CafeEvening.duration)
        repository.saveBoardState(board,profile)
        _uiState.update { it.copy(boardState=board,cozyProfile=profile,lastMove=null) }
    }

    fun onBuyOrToggleDecoration(decorId: String) {
        val current = _uiState.value
        val profile = current.cozyProfile

        val catalog = if (decorId.startsWith("cafe_")) com.example.warzywniak.data.CafeRoom
            else if (decorId.startsWith("market_")) com.example.warzywniak.data.MarketRoom
            else com.example.warzywniak.data.FlowerRoom
        val slot = catalog.slotFor(decorId)
        if (decorId in profile.ownedDecorations || slot?.first()?.id == decorId) {
            val nextActive = if (slot != null) {
                catalog.select(profile.activeDecorations, decorId)
            } else if (decorId in profile.activeDecorations) {
                profile.activeDecorations - decorId
            } else {
                profile.activeDecorations + decorId
            }
            val updatedProfile = profile.copy(activeDecorations = nextActive)
            repository.saveCozyProfile(updatedProfile)
            haptics.tap(current.settings.vibrationEnabled)
            _uiState.update { it.copy(cozyProfile = updatedProfile) }
            return
        }

        val decor = CozyCatalog.decorationById(decorId) ?: return
        val board = current.boardState
        if (board.coins < decor.cost) {
            soundPlayer.playError(current.settings.soundEnabled)
            haptics.warning(current.settings.vibrationEnabled)
            showBanner("Potrzebujesz ${decor.cost} monet na „${decor.name}”!")
            return
        }

        val newCoins = board.coins - decor.cost
        val updatedBoard = board.copy(
            coins = newCoins,
            spawnMultiplier = if (newCoins >= GameEngine.MULTIPLIER_X2_COST) board.spawnMultiplier else 1
        )

        val updatedProfile = profile.copy(
            ownedDecorations = profile.ownedDecorations + decorId,
            activeDecorations = catalog.select(profile.activeDecorations, decorId)
        )
        repository.saveBoardState(updatedBoard,updatedProfile)
        soundPlayer.playDiscovery(current.settings.soundEnabled)
        haptics.discovery(current.settings.vibrationEnabled)

        _uiState.update {
            it.copy(
                boardState = updatedBoard,
                cozyProfile = updatedProfile
            )
        }
        val finalProfile = evaluateAndUnlockAchievements(updatedBoard, updatedProfile, announce = false)
        val unlockedNewAch = finalProfile.unlockedAchievements.size > updatedProfile.unlockedAchievements.size
        val msg = if (unlockedNewAch) {
            "Kupiono: ${decor.name}! • Nowe osiągnięcie w Albumie! 🏆"
        } else {
            "Kupiono dekorację: ${decor.name}!"
        }
        showBanner(msg)
    }

    fun onSaveCustomLoveNote(text: String) {
        val trimmed = text.trim()
        val prev = _uiState.value.cozyProfile
        val updatedCustomList = if (trimmed.isNotEmpty() && trimmed !in prev.customLoveNotes) {
            prev.customLoveNotes + trimmed
        } else {
            prev.customLoveNotes
        }
        val updatedUnlockedList = if (trimmed.isNotEmpty() && trimmed !in prev.unlockedLoveNotes) {
            prev.unlockedLoveNotes + trimmed
        } else {
            prev.unlockedLoveNotes
        }
        val updatedProfile = prev.copy(
            customLoveNote = trimmed,
            customLoveNotes = updatedCustomList,
            unlockedLoveNotes = updatedUnlockedList
        )
        repository.saveCozyProfile(updatedProfile)
        haptics.tap(_uiState.value.settings.vibrationEnabled)
        _uiState.update { it.copy(cozyProfile = updatedProfile) }
        showBanner("Zapisano osobisty liścik ❤️")
    }

    fun onSaveGitHubRepo(slug: String) {
        val clean = slug.trim().ifBlank { GitHubUpdater.DEFAULT_GITHUB_REPO }
        repository.saveGitHubRepo(clean)
        updateJob?.cancel()
        haptics.tap(_uiState.value.settings.vibrationEnabled)
        _uiState.update {
            it.copy(
                githubRepoSlug = clean,
                updateStatus = AppUpdateStatus.Idle
            )
        }
        showBanner("Zapisano repozytorium GitHub")
    }

    fun onCheckForUpdates() {
        val current = _uiState.value
        if (current.updateStatus is AppUpdateStatus.Checking ||
            current.updateStatus is AppUpdateStatus.Downloading
        ) {
            return
        }
        updateJob?.cancel()
        _uiState.update { it.copy(updateStatus = AppUpdateStatus.Checking) }
        updateJob = viewModelScope.launch {
            val result = GitHubUpdater.checkLatestRelease(
                repoSlug = _uiState.value.githubRepoSlug,
                currentVersion = _uiState.value.appVersionName
            )
            _uiState.update { it.copy(updateStatus = result) }
        }
    }

    fun onDownloadAndInstallUpdate() {
        val current = _uiState.value
        val available = current.updateStatus as? AppUpdateStatus.UpdateAvailable ?: return
        val release = available.release
        val app = getApplication<Application>()

        if (release.apkDownloadUrl == null) {
            GitHubUpdater.openReleasePageInBrowser(app, release.htmlReleaseUrl)
            return
        }

        updateJob?.cancel()
        _uiState.update { it.copy(updateStatus = AppUpdateStatus.Downloading(release, 0)) }
        updateJob = viewModelScope.launch {
            val downloadResult = GitHubUpdater.downloadReleaseApk(app, release) { pct ->
                _uiState.update { state ->
                    if (state.updateStatus is AppUpdateStatus.Downloading) {
                        state.copy(updateStatus = AppUpdateStatus.Downloading(release, pct))
                    } else {
                        state
                    }
                }
            }
            downloadResult.fold(
                onSuccess = { apkFile ->
                    val canInstall = GitHubUpdater.canInstallPackages(app)
                    _uiState.update {
                        it.copy(
                            updateStatus = AppUpdateStatus.ReadyToInstall(
                                release = release,
                                apkPath = apkFile.absolutePath,
                                needsInstallPermission = !canInstall
                            )
                        )
                    }
                    if (canInstall) {
                        GitHubUpdater.launchApkInstaller(app, apkFile).onFailure { err ->
                            _uiState.update {
                                it.copy(
                                    updateStatus = AppUpdateStatus.Error(
                                        "Nie udało się uruchomić instalatora: ${err.message ?: "błąd"}"
                                    )
                                )
                            }
                        }
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            updateStatus = AppUpdateStatus.Error(
                                err.message ?: "Nie udało się pobrać pliku APK."
                            )
                        )
                    }
                }
            )
        }
    }

    fun onInstallDownloadedUpdate() {
        val status = _uiState.value.updateStatus as? AppUpdateStatus.ReadyToInstall ?: return
        val app = getApplication<Application>()
        val file = File(status.apkPath)
        if (!file.exists()) {
            _uiState.update {
                it.copy(updateStatus = AppUpdateStatus.Error("Plik aktualizacji wygasł. Pobierz go ponownie."))
            }
            return
        }
        val canInstall = GitHubUpdater.canInstallPackages(app)
        if (!canInstall) {
            _uiState.update { it.copy(updateStatus = status.copy(needsInstallPermission = true)) }
            GitHubUpdater.openUnknownSourcesSettings(app)
            return
        }
        _uiState.update { it.copy(updateStatus = status.copy(needsInstallPermission = false)) }
        GitHubUpdater.launchApkInstaller(app, file).onFailure { err ->
            _uiState.update {
                it.copy(
                    updateStatus = AppUpdateStatus.Error(
                        "Nie udało się uruchomić instalatora: ${err.message ?: "błąd"}"
                    )
                )
            }
        }
    }

    fun onOpenUnknownSourcesSettings() {
        GitHubUpdater.openUnknownSourcesSettings(getApplication())
    }

    fun openBackpackDialog() {
        _uiState.update { it.copy(showBackpackDialog = true) }
    }

    fun closeBackpackDialog() {
        _uiState.update { it.copy(showBackpackDialog = false) }
    }

    fun openInfoDialog() {
        _uiState.update { it.copy(showInfoDialog = true) }
    }

    fun closeInfoDialog() {
        _uiState.update { it.copy(showInfoDialog = false) }
    }

    fun onInspectItem(level: Int?) {
        _uiState.update { it.copy(inspectedItemLevel = level) }
    }

    fun dismissStageRewardDialog() {
        _uiState.update { it.copy(showStageRewardDialog = false) }
    }

    fun toggleDeleteMode() {
        _uiState.update {
            it.copy(
                isDeleteMode = !it.isDeleteMode,
                activeBooster = null,
                selectedCellIndex = null,
                pendingDeleteIndex = null
            )
        }
    }

    fun confirmDeleteItem() {
        val current = _uiState.value
        val targetIdx = current.pendingDeleteIndex ?: return
        val updatedBoard = GameEngine.deleteItem(current.boardState, targetIdx)
        val salvageCoins = (updatedBoard.coins - current.boardState.coins).coerceAtLeast(0)
        repository.saveBoardState(updatedBoard)
        haptics.tap(current.settings.vibrationEnabled)
        _uiState.update {
            it.copy(
                boardState = updatedBoard,
                pendingDeleteIndex = null,
                isDeleteMode = false,
                statusBanner = null
            )
        }
        rememberMove(current)
        if (salvageCoins > 0) {
            showBanner("Usunięto przedmiot (+$salvageCoins 🪙 zwrotu)")
        }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(pendingDeleteIndex = null) }
    }

    fun openThemePicker() {
        _uiState.update { it.copy(showThemePicker = true) }
    }

    fun closeThemePicker() {
        _uiState.update { it.copy(showThemePicker = false) }
    }

    fun selectTheme(themeId: String) {
        val theme = ThemeCatalog.byId(themeId)
        repository.saveActiveThemeId(theme.id)
        val rawBoardState = repository.loadOrCreateBoardState(theme)
        val boardState = GameEngine.syncOfflineEnergyAndDaily(
            state = rawBoardState,
            nowEpochMs = System.currentTimeMillis(),
            currentEpochDay = LocalDate.now().toEpochDay()
        )
        if (boardState != rawBoardState) {
            repository.saveBoardState(boardState)
        }
        currentCombo = 0
        lastMergeWallMs = 0L
        comboResetJob?.cancel()
        coinPopupClearJob?.cancel()
        haptics.tap(_uiState.value.settings.vibrationEnabled)

        _uiState.update {
            it.copy(
                activeTheme = theme,
                boardState = boardState,
                selectedCellIndex = null,
                highlightedPair = null,
                isDeleteMode = false,
                activeBooster = null,
                pendingDeleteIndex = null,
                floatingLabel = null,
                mergeAnim = null,
                unlockedCellIndex = null,
                revealedIndices = emptyList(),
                particleBurstCell = null,
                coinPopupCell = null,
                coinPopupAmount = 0,
                comboCount = 0,
                completedStageNumber = 1,
                carriedOverItemsCount = 0,
                lastCoinsEarned = 0,
                lastStageStarsEarned = 3,
                lastStageGemsEarned = 0,
                lastStageBonusBooster = null,
                showThemePicker = false,
                showShopDialog = false,
                shopInitialTab = 0,
                showWheelDialog = false,
                showEnergyDialog = false,
                lastWheelPrize = null,
                lastWheelSliceIndex = null,
                wheelSpinNonce = 0L,
                showBackpackDialog = false,
                showInfoDialog = false,
                showAchievementsDialog = false,
                showStageMapDialog = false,
                showBubbleDialog = false,
                activeLoveNoteText = null,
                inspectedItemLevel = null,
                showStageRewardDialog = false,
                statusBanner = null,
                themeCompletions = loadAllCompletions()
            )
        }
        evaluateAndUnlockAchievements(boardState, _uiState.value.cozyProfile, announce = false)
    }

    fun toggleSound() {
        val current = _uiState.value
        val updated = current.settings.copy(soundEnabled = !current.settings.soundEnabled)
        repository.saveSettings(updated)
        if (updated.soundEnabled) {
            soundPlayer.playSpawn(true)
        }
        _uiState.update { it.copy(settings = updated) }
    }

    fun toggleVibration() {
        val current = _uiState.value
        val updated = current.settings.copy(vibrationEnabled = !current.settings.vibrationEnabled)
        repository.saveSettings(updated)
        if (updated.vibrationEnabled) {
            haptics.tap(true)
        }
        _uiState.update { it.copy(settings = updated) }
    }

    fun dismissFinalOrderDialog() {
        _uiState.update { it.copy(showFinalOrderCompletedDialog = false) }
    }

    private fun findNewlyPlacedCell(before: BoardSaveState, after: BoardSaveState): Int? =
        (0 until minOf(before.cellCount, after.cellCount)).firstOrNull { idx ->
            before.grid[idx] == null && after.grid[idx] != null
        }

    private fun scheduleCoinPopupClear(nonce: Long) {
        coinPopupClearJob?.cancel()
        coinPopupClearJob = viewModelScope.launch {
            delay(950L)
            _uiState.update { state ->
                if (state.coinPopupNonce == nonce) state.copy(coinPopupCell = null) else state
            }
        }
    }

    private fun scheduleEffectClear(nonce: Long) {
        effectClearJob?.cancel()
        effectClearJob = viewModelScope.launch {
            delay(850L)
            _uiState.update { state ->
                if (state.particleBurstNonce == nonce) {
                    state.copy(particleBurstCell = null, revealedIndices = emptyList())
                } else {
                    state
                }
            }
        }
    }

    private fun showBanner(message: String, durationMs: Long = 2600L) {
        _uiState.update { it.copy(statusBanner = message) }
        bannerClearJob?.cancel()
        bannerClearJob = viewModelScope.launch {
            delay(durationMs)
            _uiState.update { state ->
                if (state.statusBanner == message) state.copy(statusBanner = null) else state
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundPlayer.release()
    }
}
