package com.example.warzywniak.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.warzywniak.data.CozyCatalog
import com.example.warzywniak.data.ThemeCatalog
import com.example.warzywniak.domain.GameEngine
import com.example.warzywniak.model.BoardSaveState
import com.example.warzywniak.model.BoosterType
import com.example.warzywniak.model.OrderState
import com.example.warzywniak.model.ThemeConfig
import com.example.warzywniak.model.TileObstacle
import com.example.warzywniak.model.TileState
import com.example.warzywniak.model.TutorialStep
import com.example.warzywniak.ui.artwork.BackpackIllustration
import com.example.warzywniak.ui.artwork.BoosterIconIllustration
import com.example.warzywniak.ui.artwork.ChestIconIllustration
import com.example.warzywniak.ui.artwork.CoinIllustration
import com.example.warzywniak.ui.artwork.CustomerAvatarIllustration
import com.example.warzywniak.ui.artwork.DecorationIconIllustration
import com.example.warzywniak.ui.artwork.EnergyBoltIllustration
import com.example.warzywniak.ui.artwork.FortuneWheelIconIllustration
import com.example.warzywniak.ui.artwork.GemIllustration
import com.example.warzywniak.ui.artwork.GeneratorIllustration
import com.example.warzywniak.ui.artwork.ItemIllustration
import com.example.warzywniak.ui.artwork.ShopIconIllustration
import com.example.warzywniak.ui.artwork.ThemeSceneBackground
import com.example.warzywniak.ui.artwork.TrophyIconIllustration
import com.example.warzywniak.ui.components.AchievementsDialog
import com.example.warzywniak.ui.components.BackpackDialog
import com.example.warzywniak.ui.components.BubbleOfferDialog
import com.example.warzywniak.ui.components.CasualColors
import com.example.warzywniak.ui.components.CasualShadowText
import com.example.warzywniak.ui.components.DeleteConfirmDialog
import com.example.warzywniak.ui.components.EnergyRefillDialog
import com.example.warzywniak.ui.components.FinalOrderCompletedDialog
import com.example.warzywniak.ui.components.GlossyCircleButton
import com.example.warzywniak.ui.components.GlossyPillButton
import com.example.warzywniak.ui.components.InfoEncyclopediaDialog
import com.example.warzywniak.ui.components.ItemInspectDialog
import com.example.warzywniak.ui.components.LoveNoteDialog
import com.example.warzywniak.ui.components.MergeBoard
import com.example.warzywniak.ui.components.ShopDialog
import com.example.warzywniak.ui.components.StageChapterMapDialog
import com.example.warzywniak.ui.components.StageRewardDialog
import com.example.warzywniak.ui.components.ThemePickerDialog
import com.example.warzywniak.ui.components.WheelOfFortuneDialog
import com.example.warzywniak.ui.components.WoodGoldPanel
import com.example.warzywniak.viewmodel.GameUiState
import com.example.warzywniak.viewmodel.GameViewModel
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun GameScreen(viewModel: GameViewModel) {
    val state by viewModel.uiState.collectAsState()
    val theme = state.activeTheme
    Music(state.settings.musicVolume)
    var replay by remember { mutableStateOf<Int?>(null) }
    replay?.let { index ->
        ReplayScreen(state, index, viewModel::finishReplay) { replay = null }
        return
    }
    val board = state.boardState
    val allowHint = state.settings.hints && board.tutorialStep == TutorialStep.DONE &&
        state.selectedCellIndex == null && state.activeBooster == null && !state.isDeleteMode &&
        !state.showInfoDialog && !state.showShopDialog && !state.showStageMapDialog &&
        !state.showThemePicker && !state.showBackpackDialog && !state.showStageRewardDialog &&
        !state.showAchievementsDialog && !state.showWheelDialog && !state.showEnergyDialog &&
        !state.showBubbleDialog && state.activeLoveNoteText == null && state.inspectedItemLevel == null
    val idlePair by produceState<Pair<Int, Int>?>(null, board.grid, board.orders, allowHint) {
        value = null
        if (allowHint) {
            kotlinx.coroutines.delay(10_000)
            value = GameEngine.findAnyValidPair(board, theme.maxLevel)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ThemeSceneBackground(
            themeId = theme.id,
            activeDecorations = state.cozyProfile.activeDecorations,
            isGreenhouseStage = state.isGreenhouseStage,
            onDecorationTap = viewModel::onDecorationTapped
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Dwuwierszowy górny nagłówek: przyciski i waluty + wstęga etapu i rozdziału
            TopHeaderBar(
                onUndo = viewModel::undo,
                state = state,
                onOpenInfo = viewModel::openInfoDialog,
                onOpenAchievements = viewModel::openAchievementsDialog,
                onOpenThemePicker = viewModel::openThemePicker,
                onOpenStageMap = viewModel::openStageMapDialog,
                onToggleSound = viewModel::toggleSound,
                onOpenShop = { viewModel.openShopDialog(0) },
                onClaimReward = viewModel::onClaimStageReward
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 2. Dwa równoległe zamówienia klientów (obsługa zamówień wieloskładnikowych)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val order0 = state.boardState.orders.getOrNull(0)
                val order1 = state.boardState.orders.getOrNull(1)

                if (order0 != null) {
                    val label0 = when {
                        order0.isFinalOrder -> "Finał"
                        order0.isSpecialOrder -> "Specjalne"
                        else -> "Szybkie"
                    }
                    OrderCard(
                        theme = theme,
                        boardState = state.boardState,
                        order = order0,
                        label = label0,
                        ready = state.canDeliverOrderAt(0),
                        onDeliver = { viewModel.onDeliverOrderClicked(0) },
                        onInspectLevel = { lvl -> viewModel.onInspectItem(lvl) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }

                if (order1 != null) {
                    val label1 = when {
                        order1.isFinalOrder -> "Finał"
                        order1.isSpecialOrder -> "Specjalne ★"
                        else -> "Specjalne"
                    }
                    OrderCard(
                        theme = theme,
                        boardState = state.boardState,
                        order = order1,
                        label = label1,
                        ready = state.canDeliverOrderAt(1),
                        onDeliver = { viewModel.onDeliverOrderClicked(1) },
                        onInspectLevel = { lvl -> viewModel.onInspectItem(lvl) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 3. Smukły pasek Dziennego Grindu ze skrzynią nagród
            DailyGrindStrip(
                progress = state.boardState.dailyHarvestProgress,
                target = state.boardState.dailyHarvestTarget,
                canClaim = state.canClaimDailyChest,
                onClick = viewModel::onClaimDailyChest
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 4. Wyśrodkowana sekcja planszy: pasek odkryć + dynamiczna plansza
            val hintText = when {
                state.statusBanner != null -> state.statusBanner
                state.boardState.tutorialStep == TutorialStep.DRAG_MERGE ->
                    "Przeciągnij przedmiot na drugi taki sam"
                state.boardState.tutorialStep == TutorialStep.DELIVER_ORDER ->
                    "Naciśnij „DOSTARCZ!”, aby zrealizować zamówienie"
                else -> null
            }

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f, fill = true)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val boardSide = minOf(maxWidth, (maxHeight - 40.dp).coerceAtLeast(180.dp))
                val orderTargetLevels = state.boardState.orders
                    .flatMap { it.allRequirements }
                    .map { it.targetLevel }
                    .toSet()

                Column(
                    modifier = Modifier.width(boardSide),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    DiscoveryProgressStrip(
                        theme = theme,
                        highestDiscovered = state.boardState.highestDiscoveredLevel,
                        orderTargetLevels = orderTargetLevels,
                        onInspectItem = viewModel::onInspectItem,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    MergeBoard(
                        theme = theme,
                        boardState = state.boardState,
                        selectedCellIndex = state.selectedCellIndex,
                        highlightedPair = state.highlightedPair ?: idlePair,
                        isDeleteMode = state.isDeleteMode,
                        activeBooster = state.activeBooster,
                        nextUnlockIndex = state.nextUnlockIndex,
                        mergeAnim = state.mergeAnim,
                        spawnPopIndex = state.spawnPopIndex,
                        spawnNonce = state.spawnNonce,
                        unlockedCellIndex = state.unlockedCellIndex,
                        unlockNonce = state.unlockNonce,
                        revealedIndices = state.revealedIndices,
                        particleBurstCell = state.particleBurstCell,
                        particleBurstNonce = state.particleBurstNonce,
                        particleBurstIsIce = state.particleBurstIsIce,
                        coinPopupCell = state.coinPopupCell,
                        coinPopupAmount = state.coinPopupAmount,
                        coinPopupNonce = state.coinPopupNonce,
                        floatingLabel = state.floatingLabel,
                        onCellTap = viewModel::onCellTapped,
                        onCellDragComplete = viewModel::onCellDragCompleted,
                        modifier = Modifier.size(boardSide)
                    )
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = hintText != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 2.dp)
                        .zIndex(10f)
                ) {
                    if (hintText != null) {
                        Box(
                            modifier = Modifier
                                .shadow(5.dp, RoundedCornerShape(14.dp))
                                .clip(RoundedCornerShape(14.dp))
                                .background(CasualColors.DarkWoodOutline)
                                .padding(1.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(if (state.activeBooster != null) CasualColors.GoldLight else CasualColors.GoldMain)
                                .padding(1.2.dp)
                                .clip(RoundedCornerShape(11.8.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(CasualColors.WoodMedium, CasualColors.WoodDeep)
                                    )
                                )
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            CasualShadowText(
                                text = hintText,
                                color = CasualColors.CreamLight,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (state.activeBooster != null || state.isBoardFull || state.isDeleteMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 3.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (state.activeBooster != null) {
                        GlossyPillButton(
                            onClick = viewModel::onCancelBooster,
                            topColor = CasualColors.AmberTop,
                            bottomColor = CasualColors.AmberBottom,
                            borderColor = CasualColors.GoldLight,
                            cornerRadius = 9.dp,
                            contentPadding = PaddingValues(horizontal = 9.dp, vertical = 2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                CasualShadowText(text = "Anuluj booster", fontSize = 9.5.sp)
                            }
                        }
                    } else {
                        GlossyPillButton(
                            onClick = viewModel::toggleDeleteMode,
                            topColor = CasualColors.RedTop,
                            bottomColor = CasualColors.RedBottom,
                            borderColor = CasualColors.GoldLight,
                            cornerRadius = 9.dp,
                            contentPadding = PaddingValues(horizontal = 9.dp, vertical = 2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                CasualShadowText(
                                    text = if (state.isDeleteMode) "Anuluj" else "Usuń",
                                    fontSize = 9.5.sp
                                )
                            }
                        }
                    }
                }
            }

            // 5. Pasek akcji: Energia | Mnożnik x1/x2 | 3 Boostery (Łopatka, Konewka, Nawóz)
            ActionBoosterBar(
                state = state,
                onOpenEnergy = if (state.settings.zen) viewModel::openInfoDialog else viewModel::openEnergyDialog,
                onToggleMultiplier = viewModel::onToggleMultiplier,
                onToggleBooster = viewModel::onToggleBooster
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 6. Dolny 5-elementowy dok sterowania: Plecak | Sklep | Generator | Wystrój | Koło
            GeneratorFooter(
                state = state,
                onGeneratorClick = viewModel::onGeneratorClicked,
                onOpenBackpack = viewModel::openBackpackDialog,
                onStoreSelected = viewModel::onStoreSelectedInBackpack,
                onOpenShop = { tab -> viewModel.openShopDialog(tab) },
                onOpenWheel = viewModel::openWheelDialog
            )
        }

        if (state.showThemePicker) {
            ThemePickerDialog(
                activeThemeId = theme.id,
                completions = state.themeCompletions,
                onSelectTheme = viewModel::selectTheme,
                onDismiss = viewModel::closeThemePicker
            )
        }

        if (state.showShopDialog) {
            ShopDialog(
                theme = theme,
                boardState = state.boardState,
                cozyProfile = state.cozyProfile,
                feedbackMessage = state.statusBanner,
                initialTab = state.shopInitialTab,
                onBuyWildCard = viewModel::onBuyWildCard,
                onBuyBooster = viewModel::onBuyBooster,
                onBuyX3Pack = viewModel::onBuyX3Pack,
                onBuySupply = viewModel::onBuySupply,
                onBuyUpgrade = viewModel::onBuyUpgrade,
                onBuyOrToggleDecoration = viewModel::onBuyOrToggleDecoration,
                onDismiss = viewModel::closeShopDialog
            )
        }

        if (state.showWheelDialog) {
            WheelOfFortuneDialog(
                coins = state.boardState.coins,
                gems = state.boardState.gems,
                freeWheelSpins = state.boardState.freeWheelSpins,
                lastPrize = state.lastWheelPrize,
                lastSliceIndex = state.lastWheelSliceIndex,
                spinNonce = state.wheelSpinNonce,
                onSpinFree = { viewModel.onSpinWheel() },
                onSpinCoins = { viewModel.onSpinWheel(payWithCoins = true) },
                onSpinGems = { viewModel.onSpinWheel(payWithGems = true) },
                onDismiss = viewModel::closeWheelDialog
            )
        }

        if (state.showEnergyDialog) {
            EnergyRefillDialog(
                energy = state.boardState.energy,
                maxEnergy = state.boardState.maxEnergy,
                coins = state.boardState.coins,
                gems = state.boardState.gems,
                freeWheelSpins = state.boardState.freeWheelSpins,
                lastEnergyTimestampMs = state.boardState.lastEnergyTimestampMs,
                onRefillCoins = viewModel::onRefillEnergyCoins,
                onRefillGems = viewModel::onRefillEnergyGems,
                onOpenWheel = viewModel::openWheelDialog,
                onDismiss = viewModel::closeEnergyDialog
            )
        }

        if (state.showBackpackDialog) {
            val selectedItemLevel = state.selectedCellIndex?.let { idx ->
                if (state.boardState.tileStates.getOrNull(idx) == TileState.OPEN) {
                    state.boardState.grid.getOrNull(idx)
                } else {
                    null
                }
            }
            BackpackDialog(
                theme = theme,
                backpack = state.boardState.backpack,
                backpackCapacity = state.boardState.shopUpgrades.backpackCapacity,
                selectedBoardItemLevel = selectedItemLevel,
                onStoreSelected = viewModel::onStoreSelectedInBackpack,
                onRetrieve = viewModel::onRetrieveFromBackpack,
                onDismiss = viewModel::closeBackpackDialog
            )
        }

        if (state.showInfoDialog) {
            InfoEncyclopediaDialog(
                mergeCounts = board.mergeCounts,
                preferences = { GamePreferences(viewModel, state.settings) },
                theme = theme,
                highestDiscoveredLevel = state.boardState.highestDiscoveredLevel,
                soundEnabled = state.settings.soundEnabled,
                vibrationEnabled = state.settings.vibrationEnabled,
                customLoveNote = state.cozyProfile.customLoveNote,
                appVersionName = state.appVersionName,
                githubRepoSlug = state.githubRepoSlug,
                updateStatus = state.updateStatus,
                onToggleSound = viewModel::toggleSound,
                onToggleVibration = viewModel::toggleVibration,
                onSaveCustomLoveNote = viewModel::onSaveCustomLoveNote,
                onSaveGitHubRepo = viewModel::onSaveGitHubRepo,
                onCheckForUpdates = viewModel::onCheckForUpdates,
                onDownloadAndInstallUpdate = viewModel::onDownloadAndInstallUpdate,
                onInstallDownloadedUpdate = viewModel::onInstallDownloadedUpdate,
                onOpenUnknownSourcesSettings = viewModel::onOpenUnknownSourcesSettings,
                onResetBoard = viewModel::onResetCurrentBoard,
                onDismiss = viewModel::closeInfoDialog
            )
        }

        if (state.showAchievementsDialog) {
            AchievementsDialog(
                cozyProfile = state.cozyProfile,
                onClaimAchievement = viewModel::onClaimAchievement,
                onSaveCustomLoveNote = viewModel::onSaveCustomLoveNote,
                onDismiss = viewModel::closeAchievementsDialog
            )
        }

        if (state.showStageMapDialog) {
            StageChapterMapDialog(
                onReplay = { replay = it },
                currentStageIndex = state.boardState.stageIndex,
                stageStars = state.boardState.stageStars,
                totalStarsEarned = state.boardState.totalStarsEarned,
                onOpenThemePicker = {
                    viewModel.closeStageMapDialog()
                    viewModel.openThemePicker()
                },
                onDismiss = viewModel::closeStageMapDialog
            )
        }

        if (state.showBubbleDialog && state.boardState.bubbleIndex != null) {
            BubbleOfferDialog(
                theme = theme,
                bubbleLevel = state.boardState.bubbleLevel,
                movesLeft = state.boardState.bubbleMovesLeft,
                coins = state.boardState.coins,
                onBuyBubble = viewModel::onBuyMagicBubble,
                onPopFree = viewModel::onPopMagicBubbleFree,
                onDismiss = viewModel::dismissBubbleDialog
            )
        }

        val loveNote = state.activeLoveNoteText
        if (loveNote != null) {
            LoveNoteDialog(
                noteText = loveNote,
                onDismiss = viewModel::dismissLoveNoteDialog
            )
        }

        val inspectedLevel = state.inspectedItemLevel
        if (inspectedLevel != null) {
            ItemInspectDialog(
                theme = theme,
                itemLevel = inspectedLevel,
                highestDiscoveredLevel = state.boardState.highestDiscoveredLevel,
                activeOrders = state.boardState.orders,
                boardState = state.boardState,
                onDismiss = { viewModel.onInspectItem(null) }
            )
        }

        if (state.showStageRewardDialog) {
            StageRewardDialog(
                completedStageNumber = state.completedStageNumber,
                nextStageIndex = state.boardState.stageIndex,
                nextBoardSize = state.boardState.boardSize,
                bonusCoins = state.lastCoinsEarned,
                starsEarned = state.lastStageStarsEarned,
                gemsEarned = state.lastStageGemsEarned,
                bonusBooster = state.lastStageBonusBooster,
                carriedItemsCount = state.carriedOverItemsCount,
                onContinue = viewModel::dismissStageRewardDialog
            )
        }

        val pendingDelete = state.pendingDeleteIndex
        if (pendingDelete != null) {
            val itemLevel = state.boardState.grid.getOrNull(pendingDelete)
            if (itemLevel != null) {
                val itemName = if (itemLevel == GameEngine.WILD_CARD_LEVEL) {
                    "Karta WILD"
                } else {
                    theme.itemForLevel(itemLevel)?.name
                }
                val artworkKey = if (itemLevel == GameEngine.WILD_CARD_LEVEL) {
                    "special_wild"
                } else {
                    theme.itemForLevel(itemLevel)?.artworkKey
                }
                if (itemName != null && artworkKey != null) {
                    DeleteConfirmDialog(
                        itemName = itemName,
                        artworkKey = artworkKey,
                        onConfirm = viewModel::confirmDeleteItem,
                        onDismiss = viewModel::dismissDeleteDialog
                    )
                }
            }
        }

        if (state.showFinalOrderCompletedDialog) {
            FinalOrderCompletedDialog(
                theme = theme,
                onKeepPlaying = viewModel::dismissFinalOrderDialog,
                onChooseTheme = {
                    viewModel.dismissFinalOrderDialog()
                    viewModel.openThemePicker()
                }
            )
        }
    }
}

@Composable
private fun TopHeaderBar(
    onUndo: () -> Unit,
    state: GameUiState,
    onOpenInfo: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenThemePicker: () -> Unit,
    onOpenStageMap: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenShop: () -> Unit,
    onClaimReward: () -> Unit
) {
    val theme = state.activeTheme
    val board = state.boardState
    val hasChristmasBadge = theme.id != ThemeCatalog.SWIATECZNA_ID &&
        ThemeCatalog.isSeasonallyHighlighted(ThemeCatalog.byId(ThemeCatalog.SWIATECZNA_ID))
    val isCurrentCompleted = state.themeCompletions[theme.id] == true
    val animatedCoins by animateIntAsState(
        targetValue = board.coins,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "coins_counter"
    )
    val animatedGems by animateIntAsState(
        targetValue = board.gems,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "gems_counter"
    )
    val canClaim = state.canClaimStageReward
    val bonusCoins = GameEngine.stageBonusCoinsFor(board.stageIndex)

    val claimScale = if (canClaim) {
        val pulseTransition = rememberInfiniteTransition(label = "stage_claim_pulse")
        pulseTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.035f,
            animationSpec = infiniteRepeatable(
                animation = tween(580, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "claim_scale"
        ).value
    } else {
        1f
    }

    val fillFraction by animateFloatAsState(
        targetValue = (board.stageProgress.toFloat() / board.stageTarget.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "stage_fill"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        // Wiersz 1: [ i ] [ 🏆 ] [ 🪙 Monety ] [ 💎 Diamenty ] [ 🔊 ]
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            GlossyCircleButton(
                onClick = onOpenInfo,
                topColor = CasualColors.BlueTop,
                bottomColor = CasualColors.BlueBottom,
                ringColor = Color(0xFFB3E5FC),
                size = 34.dp,
                modifier = Modifier.semantics { contentDescription = "Zasady gry i ustawienia" }
            ) {
                Text(
                    text = "i",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    style = LocalTextStyle.current.merge(
                        TextStyle(
                            lineHeight = 19.sp,
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        )
                    )
                )
            }

            Box(contentAlignment = Alignment.Center) {
                GlossyCircleButton(
                    onClick = onOpenAchievements,
                    topColor = CasualColors.AmberTop,
                    bottomColor = CasualColors.AmberBottom,
                    ringColor = CasualColors.GoldLight,
                    size = 34.dp,
                    modifier = Modifier.semantics { contentDescription = "Osiągnięcia i Wspomnienia" }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(5.5.dp)
                    ) {
                        TrophyIconIllustration()
                    }
                }
                if (state.unclaimedAchievementsCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 3.dp, y = (-2).dp)
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(CasualColors.RedTop)
                            .border(1.dp, CasualColors.GoldLight, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        CasualShadowText(
                            text = "${state.unclaimedAchievementsCount}",
                            color = Color.White,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            // Pigułka monet
            WoodGoldPanel(
                cornerRadius = 13.dp,
                woodTop = CasualColors.WoodMedium,
                woodBottom = CasualColors.WoodDeep,
                goldBorder = CasualColors.GoldMain,
                modifier = Modifier
                    .weight(1.15f)
                    .height(34.dp)
                    .clickable(onClick = onOpenShop)
                    .semantics { contentDescription = "Monety: $animatedCoins. Otwórz sklep" }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(modifier = Modifier.size(18.dp)) {
                        CoinIllustration()
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    CasualShadowText(
                        text = "$animatedCoins",
                        color = CasualColors.CoinTextCyan,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // Pigułka diamentów
            WoodGoldPanel(
                cornerRadius = 13.dp,
                woodTop = CasualColors.WoodMedium,
                woodBottom = CasualColors.WoodDeep,
                goldBorder = Color(0xFF9BE7FF),
                modifier = Modifier
                    .weight(0.85f)
                    .height(34.dp)
                    .clickable(onClick = onOpenShop)
                    .semantics { contentDescription = "Diamenty: $animatedGems. Otwórz sklep" }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(modifier = Modifier.size(18.dp)) {
                        GemIllustration()
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    CasualShadowText(
                        text = "$animatedGems",
                        color = Color(0xFFE0F7FA),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            GlossyCircleButton(
                enabled = state.canUndo,
                onClick = onUndo, topColor = CasualColors.BlueTop,
                bottomColor = CasualColors.BlueBottom, ringColor = CasualColors.GoldMain,
                size = 34.dp, modifier = Modifier.semantics { contentDescription = "Cofnij ruch" }
            ) {
                Icon(Icons.AutoMirrored.Rounded.Undo, null, Modifier.size(18.dp), tint = Color.White)
            }

            GlossyCircleButton(
                onClick = onToggleSound,
                topColor = if (state.settings.soundEnabled) CasualColors.GreenTop else Color(0xFF8C7462),
                bottomColor = if (state.settings.soundEnabled) CasualColors.GreenBottom else Color(0xFF5D4838),
                ringColor = CasualColors.GoldMain,
                size = 34.dp,
                modifier = Modifier.semantics {
                    contentDescription = if (state.settings.soundEnabled) "Wyłącz dźwięk" else "Włącz dźwięk"
                }
            ) {
                Icon(
                    imageVector = if (state.settings.soundEnabled) {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeOff
                    },
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Wiersz 2: Wstęga Świata (wybór planszy) + Etap i Rozdział (Mapa 50 Etapów)
        WoodGoldPanel(
            cornerRadius = 13.dp,
            woodTop = CasualColors.WoodMedium,
            woodBottom = CasualColors.WoodDeep,
            goldBorder = if (canClaim) CasualColors.GoldLight else CasualColors.GoldMain,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 38.dp)
                .semantics {
                    contentDescription = "${theme.name}, Etap ${board.stageIndex + 1} z ${GameEngine.TOTAL_STAGES}: ${state.chapterName}"
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onOpenThemePicker
                            )
                            .padding(vertical = 1.dp)
                            .semantics { contentDescription = "Zmień świat gry: ${theme.name}" }
                    ) {
                        CasualShadowText(
                            text = theme.name,
                            color = CasualColors.GoldLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isCurrentCompleted) {
                            Spacer(modifier = Modifier.width(3.dp))
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "Plansza ukończona",
                                tint = CasualColors.GoldLight,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                        if (hasChristmasBadge) {
                            Spacer(modifier = Modifier.width(3.dp))
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "Świąteczna Pracownia wyróżniona w grudniu",
                                tint = Color(0xFFFF8A80),
                                modifier = Modifier.size(11.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = CasualColors.GoldLight,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    CasualShadowText(
                        text = "Etap ${board.stageIndex + 1}/${GameEngine.TOTAL_STAGES}: ${state.chapterName} • Mapa ▸",
                        color = CasualColors.CreamLight,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onOpenStageMap
                            )
                            .semantics { contentDescription = "Otwórz Mapę 50 Etapów i Rozdziałów" }
                    )
                }

                if (canClaim) {
                    GlossyPillButton(
                        onClick = onClaimReward,
                        topColor = CasualColors.GreenTop,
                        bottomColor = CasualColors.GreenBottom,
                        borderColor = CasualColors.GoldLight,
                        cornerRadius = 10.dp,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = claimScale
                                scaleY = claimScale
                            }
                            .semantics { contentDescription = "Odbierz nagrodę etapu: $bonusCoins monet" }
                    ) {
                        CasualShadowText(
                            text = "ODBIERZ ETAP!",
                            color = Color.White,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onOpenStageMap
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            for (starIdx in 1..3) {
                                val earned = starIdx <= state.projectedStars
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = if (earned) CasualColors.GoldLight else Color(0x664A2511),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .width(108.dp)
                                .height(16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(CasualColors.DarkWoodOutline)
                                .border(1.dp, CasualColors.GoldMain, RoundedCornerShape(8.dp))
                                .padding(1.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(Brush.verticalGradient(listOf(CasualColors.NavyTrackTop, CasualColors.NavyTrackBottom))),
                            contentAlignment = Alignment.Center
                        ) {
                            if (fillFraction > 0f) {
                                Box(modifier = Modifier.matchParentSize()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(fillFraction)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(CasualColors.GreenTop, CasualColors.GreenBottom)
                                                )
                                            )
                                    )
                                }
                            }
                            CasualShadowText(
                                text = "${board.stageProgress}/${board.stageTarget}",
                                color = Color.White,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun OrderCard(
    theme: ThemeConfig,
    boardState: BoardSaveState,
    order: OrderState,
    label: String,
    ready: Boolean,
    onDeliver: () -> Unit,
    onInspectLevel: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = theme.palette
    val customer = CozyCatalog.customerById(order.customerId)
    val reqs = order.allRequirements

    val baseCoins = reqs.sumOf { req -> req.targetLevel * 10 * req.requiredCount }
    val orderMult = when {
        order.isLoveOrder -> 2.0f
        order.isSpecialOrder -> 1.4f
        else -> 1.0f
    }
    val chapterMult = GameEngine.chapterCoinBonusMultiplier(boardState.stageIndex)
    val coinReward = (baseCoins * orderMult * boardState.shopUpgrades.coinMultiplier * chapterMult)
        .roundToInt()
        .coerceAtLeast(1)
    val displayQuote = CozyCatalog.customerQuoteForTheme(order.customerId, theme.id, order.customerQuote)

    val readyScale = if (ready) {
        val pulseTransition = rememberInfiniteTransition(label = "order_deliver_pulse")
        pulseTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.035f,
            animationSpec = infiniteRepeatable(
                animation = tween(620, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ready_scale"
        ).value
    } else {
        1f
    }

    val totalRequired = reqs.sumOf { it.requiredCount }.coerceAtLeast(1)
    val totalOwned = reqs.sumOf { req ->
        GameEngine.countItemsOfLevel(boardState, req.targetLevel).coerceAtMost(req.requiredCount)
    }
    val progressFraction by animateFloatAsState(
        targetValue = (totalOwned.toFloat() / totalRequired).coerceIn(0f, 1f),
        animationSpec = tween(250),
        label = "order_progress"
    )

    val isLove = order.isLoveOrder
    val cardTop = if (isLove) Color(0xFF832346) else palette.orderCardBg
    val cardBottom = if (isLove) Color(0xFF4A1026) else CasualColors.WoodDeep
    val cardBorder = when {
        isLove -> Color(0xFFFF80AB)
        order.isFinalOrder || ready -> CasualColors.GoldLight
        else -> palette.orderCardBorder
    }

    WoodGoldPanel(
        cornerRadius = 14.dp,
        woodTop = cardTop,
        woodBottom = cardBottom,
        goldBorder = cardBorder,
        modifier = modifier.heightIn(min = 72.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Wiersz górny: Awatar klienta + imię + nagroda (+monety / +diamenty)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(if (isLove) Color(0xFFFFE4EC) else Color(0xFFFFF8E6))
                        .border(
                            width = 1.dp,
                            color = if (isLove) Color(0xFFFF80AB) else CasualColors.GoldMain,
                            shape = CircleShape
                        )
                        .padding(1.5.dp)
                ) {
                    CustomerAvatarIllustration(avatarKey = customer.avatarKey)
                }

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = customer.name,
                    color = if (isLove) Color(0xFFFFD1DC) else CasualColors.GoldLight,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = LocalTextStyle.current.merge(
                        TextStyle(
                            lineHeight = 11.5.sp,
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        )
                    ),
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(3.dp))

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            when {
                                ready -> CasualColors.GreenBottom
                                isLove -> Color(0xFFAD1457)
                                else -> Color(0x771C0B03)
                            }
                        )
                        .border(
                            width = 0.8.dp,
                            color = when {
                                ready -> Color(0xFFA7F3D0)
                                isLove -> Color(0xFFFF80AB)
                                else -> CasualColors.GoldMain.copy(alpha = 0.6f)
                            },
                            shape = RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 4.dp, vertical = 1.5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(modifier = Modifier.size(10.dp)) {
                        CoinIllustration()
                    }
                    Text(
                        text = "+$coinReward",
                        color = if (ready) Color(0xFFA7F3D0) else CasualColors.GoldLight,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        style = LocalTextStyle.current.merge(
                            TextStyle(
                                lineHeight = 10.sp,
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            )
                        )
                    )
                    if (order.gemReward > 0) {
                        Spacer(modifier = Modifier.width(1.dp))
                        Box(modifier = Modifier.size(10.dp)) {
                            GemIllustration()
                        }
                        Text(
                            text = "+${order.gemReward}",
                            color = Color(0xFFE0F7FA),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            style = LocalTextStyle.current.merge(
                                TextStyle(
                                    lineHeight = 10.sp,
                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                )
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            // Składniki zamówienia (1 lub 2-3 chipy klikalne do podglądu)
            if (reqs.size == 1) {
                val req = reqs.first()
                val targetItem = theme.itemForLevel(req.targetLevel) ?: theme.items.first()
                val owned = GameEngine.countItemsOfLevel(boardState, req.targetLevel).coerceAtMost(req.requiredCount)
                val reqMet = owned >= req.requiredCount
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(palette.tileOpenLight)
                            .border(
                                width = 1.4.dp,
                                color = when {
                                    reqMet -> CasualColors.GreenTop
                                    isLove -> Color(0xFFFF80AB)
                                    else -> CasualColors.GoldMain
                                },
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { onInspectLevel(req.targetLevel) }
                            .padding(2.5.dp)
                            .semantics { contentDescription = "Zamówienie ($label): ${targetItem.name}" }
                    ) {
                        ItemIllustration(artworkKey = targetItem.artworkKey)
                    }

                    Spacer(modifier = Modifier.width(5.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            CasualShadowText(
                                text = targetItem.name,
                                color = Color.White,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            CasualShadowText(
                                text = "$owned/${req.requiredCount}",
                                color = if (reqMet) Color(0xFFA7F3D0) else CasualColors.GoldLight,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        if (!ready && displayQuote.isNotBlank()) {
                            Text(
                                text = displayQuote,
                                color = if (isLove) Color(0xFFFFD1DC) else CasualColors.CreamDark,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = LocalTextStyle.current.merge(
                                    TextStyle(
                                        lineHeight = 9.5.sp,
                                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                                    )
                                )
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    reqs.forEach { req ->
                        val item = theme.itemForLevel(req.targetLevel) ?: theme.items.first()
                        val owned = GameEngine.countItemsOfLevel(boardState, req.targetLevel)
                            .coerceAtMost(req.requiredCount)
                        val met = owned >= req.requiredCount
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (met) Color(0x441D7E17) else Color(0x551C0B03))
                                .border(
                                    width = 1.dp,
                                    color = if (met) CasualColors.GreenTop else CasualColors.GoldMain.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { onInspectLevel(req.targetLevel) }
                                .padding(horizontal = 3.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(modifier = Modifier.size(20.dp)) {
                                ItemIllustration(artworkKey = item.artworkKey)
                            }
                            Spacer(modifier = Modifier.width(2.dp))
                            CasualShadowText(
                                text = "$owned/${req.requiredCount}",
                                color = if (met) Color(0xFFA7F3D0) else Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            // Dolny pasek: przycisk DOSTARCZ! lub pasek postępu
            if (ready) {
                GlossyPillButton(
                    onClick = onDeliver,
                    topColor = CasualColors.GreenTop,
                    bottomColor = CasualColors.GreenBottom,
                    borderColor = CasualColors.GoldLight,
                    cornerRadius = 8.dp,
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = readyScale
                            scaleY = readyScale
                        }
                ) {
                    CasualShadowText(
                        text = "DOSTARCZ!",
                        color = Color.White,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0x661C0B03))
                        .border(
                            width = 0.8.dp,
                            color = if (isLove) Color(0xFFFF80AB).copy(alpha = 0.8f) else CasualColors.GoldMain.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(3.dp)
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressFraction)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                Brush.horizontalGradient(
                                    if (isLove) {
                                        listOf(Color(0xFFFF80AB), Color(0xFFFFD1DC))
                                    } else {
                                        listOf(CasualColors.AmberTop, CasualColors.GoldLight)
                                    }
                                )
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyGrindStrip(
    progress: Int,
    target: Int,
    canClaim: Boolean,
    onClick: () -> Unit
) {
    val safeTarget = target.coerceAtLeast(1)
    val fillFraction by animateFloatAsState(
        targetValue = (progress.toFloat() / safeTarget).coerceIn(0f, 1f),
        animationSpec = tween(280),
        label = "daily_grind_fill"
    )
    val chestScale = if (canClaim) {
        val pulseTransition = rememberInfiniteTransition(label = "daily_chest_pulse")
        pulseTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(550, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "chest_scale"
        ).value
    } else {
        1f
    }

    WoodGoldPanel(
        cornerRadius = 11.dp,
        woodTop = if (canClaim) Color(0xFF6B4214) else CasualColors.WoodMedium,
        woodBottom = CasualColors.WoodDeep,
        goldBorder = if (canClaim) CasualColors.GoldLight else CasualColors.GoldMain,
        elevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 26.dp)
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Dzienny zbiór: $progress z $safeTarget" }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            CasualShadowText(
                text = "Dzienny zbiór: $progress/$safeTarget",
                color = CasualColors.GoldLight,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(9.dp)
                    .clip(RoundedCornerShape(4.5.dp))
                    .background(Color(0x881C0B03))
                    .border(0.9.dp, CasualColors.GoldMain.copy(alpha = 0.7f), RoundedCornerShape(4.5.dp))
            ) {
                if (fillFraction > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fillFraction)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.5.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(CasualColors.GreenTop, CasualColors.GreenMid)
                                )
                            )
                    )
                }
            }

            if (canClaim) {
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = chestScale
                            scaleY = chestScale
                        }
                        .clip(RoundedCornerShape(7.dp))
                        .background(Brush.verticalGradient(listOf(CasualColors.AmberTop, CasualColors.AmberBottom)))
                        .border(1.dp, CasualColors.GoldLight, RoundedCornerShape(7.dp))
                        .padding(horizontal = 6.dp, vertical = 1.5.dp)
                ) {
                    CasualShadowText(
                        text = "Odbierz!",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer {
                        scaleX = chestScale
                        scaleY = chestScale
                    }
            ) {
                ChestIconIllustration(isOpenReady = canClaim)
            }
        }
    }
}

@Composable
private fun DiscoveryProgressStrip(
    theme: ThemeConfig,
    highestDiscovered: Int,
    orderTargetLevels: Set<Int>,
    onInspectItem: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = theme.palette
    val stripShape = RoundedCornerShape(13.dp)

    Box(
        modifier = modifier
            .shadow(4.dp, stripShape)
            .clip(stripShape)
            .background(CasualColors.DarkWoodOutline)
            .padding(1.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(palette.boardFrameInner)
            .padding(1.5.dp)
            .clip(RoundedCornerShape(10.5.dp))
            .background(
                Brush.verticalGradient(listOf(CasualColors.CreamLight, CasualColors.CreamDark))
            )
            .padding(horizontal = 5.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(2.dp)
                .background(CasualColors.WoodMedium.copy(alpha = 0.40f))
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            theme.items.forEach { item ->
                val discovered = item.level <= highestDiscovered
                val isOrderTarget = item.level in orderTargetLevels
                val ringColor = when {
                    isOrderTarget -> CasualColors.GreenMid
                    discovered -> CasualColors.GoldMain
                    else -> CasualColors.WoodMedium.copy(alpha = 0.35f)
                }

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 30.dp)
                            .aspectRatio(1f)
                            .clip(CircleShape)
                            .background(
                                if (discovered) Color.White
                                else Color(0xFFE5CFA9)
                            )
                            .border(
                                width = if (isOrderTarget) 2.dp else 1.1.dp,
                                color = ringColor,
                                shape = CircleShape
                            )
                            .clickable { onInspectItem(item.level) }
                            .padding(2.dp)
                            .semantics {
                                contentDescription = if (discovered) item.name else "Nieodkryty przedmiot"
                            }
                    ) {
                        ItemIllustration(
                            artworkKey = item.artworkKey,
                            isSilhouette = !discovered,
                            silhouetteColor = CasualColors.WoodDark
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionBoosterBar(
    state: GameUiState,
    onOpenEnergy: () -> Unit,
    onToggleMultiplier: () -> Unit,
    onToggleBooster: (BoosterType) -> Unit
) {
    val board = state.boardState
    val isX2Active = board.spawnMultiplier == 2
    val activeAlpha = if (state.activeBooster != null) {
        val pulseTransition = rememberInfiniteTransition(label = "booster_active_pulse")
        pulseTransition.animateFloat(
            initialValue = 0.72f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(540, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "booster_alpha"
        ).value
    } else {
        1f
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 34.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. Pigułka Energii
        GlossyPillButton(
            onClick = onOpenEnergy,
            topColor = if (!state.settings.zen && board.energy <= 5) CasualColors.RedTop else CasualColors.BlueTop,
            bottomColor = if (!state.settings.zen && board.energy <= 5) CasualColors.RedBottom else CasualColors.BlueBottom,
            borderColor = CasualColors.GoldLight,
            cornerRadius = 11.dp,
            contentPadding = PaddingValues(horizontal = 5.dp, vertical = 4.dp),
            modifier = Modifier
                .height(34.dp)
                .semantics { contentDescription = if (state.settings.zen) "Zen" else "Energia ${board.energy} z ${board.maxEnergy}" }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Box(modifier = Modifier.size(13.dp)) {
                    EnergyBoltIllustration()
                }
                CasualShadowText(
                    text = if (state.settings.zen) "∞ Zen" else "${board.energy}/${board.maxEnergy}",
                    color = Color.White,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(CasualColors.GreenMid)
                        .border(0.8.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(8.dp)
                    )
                }
            }
        }

        // 2. Mnożnik x1 / x2
        GlossyPillButton(
            onClick = onToggleMultiplier,
            topColor = if (isX2Active) CasualColors.GoldLight else CasualColors.AmberTop,
            bottomColor = if (isX2Active) CasualColors.AmberMid else CasualColors.AmberBottom,
            borderColor = if (isX2Active) CasualColors.CoinTextCyan else CasualColors.GoldMain,
            cornerRadius = 11.dp,
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
            modifier = Modifier
                .height(34.dp)
                .semantics { contentDescription = "Mnożnik generatora: x${board.spawnMultiplier}" }
        ) {
            CasualShadowText(
                text = "x${board.spawnMultiplier}",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black
            )
        }

        // 3. Booster chips: Łopatka | Konewka | Nawóz
        BoosterChipButton(
            type = BoosterType.SHOVEL,
            label = "Łopatka",
            count = board.shovelBoosterCount,
            isActive = state.activeBooster == BoosterType.SHOVEL,
            activeAlpha = activeAlpha,
            onClick = { onToggleBooster(BoosterType.SHOVEL) },
            modifier = Modifier.weight(1f)
        )
        BoosterChipButton(
            type = BoosterType.WATERING_CAN,
            label = "Konewka",
            count = board.wateringBoosterCount,
            isActive = state.activeBooster == BoosterType.WATERING_CAN,
            activeAlpha = activeAlpha,
            onClick = { onToggleBooster(BoosterType.WATERING_CAN) },
            modifier = Modifier.weight(1f)
        )
        BoosterChipButton(
            type = BoosterType.FERTILIZER,
            label = "Nawóz",
            count = board.fertilizerBoosterCount,
            isActive = state.activeBooster == BoosterType.FERTILIZER,
            activeAlpha = activeAlpha,
            onClick = { onToggleBooster(BoosterType.FERTILIZER) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun BoosterChipButton(
    type: BoosterType,
    label: String,
    count: Int,
    isActive: Boolean,
    activeAlpha: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val countText = if (count > 0) "$count" else "+"
    val borderColor = when {
        isActive -> CasualColors.GoldLight.copy(alpha = activeAlpha)
        count > 0 -> CasualColors.GoldMain
        else -> Color(0xFF9E836B)
    }
    val topCol = when {
        isActive -> CasualColors.GreenTop
        count > 0 -> CasualColors.WoodMedium
        else -> Color(0xFF6B4C35)
    }
    val bottomCol = when {
        isActive -> CasualColors.GreenBottom
        count > 0 -> CasualColors.WoodDeep
        else -> Color(0xFF4B3221)
    }

    GlossyPillButton(
        onClick = onClick,
        topColor = topCol,
        bottomColor = bottomCol,
        borderColor = borderColor,
        cornerRadius = 10.dp,
        contentPadding = PaddingValues(horizontal = 3.dp, vertical = 2.dp),
        modifier = modifier
            .height(34.dp)
            .semantics { contentDescription = "$label: $count" }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Box(modifier = Modifier.size(16.dp)) {
                BoosterIconIllustration(boosterKey = type.name)
            }
            Column(horizontalAlignment = Alignment.Start) {
                CasualShadowText(
                    text = label,
                    color = CasualColors.CreamLight,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                CasualShadowText(
                    text = if (count > 0) "×$countText" else "Kup (+)",
                    color = if (count > 0) CasualColors.GoldLight else Color(0xFFFFD599),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@Composable
private fun GeneratorFooter(
    state: GameUiState,
    onGeneratorClick: () -> Unit,
    onOpenBackpack: () -> Unit,
    onStoreSelected: () -> Unit,
    onOpenShop: (tab: Int) -> Unit,
    onOpenWheel: () -> Unit
) {
    val theme = state.activeTheme
    val palette = theme.palette
    val board = state.boardState
    val scope = rememberCoroutineScope()
    val genScale = remember { Animatable(1f) }

    val backpackCapacity = board.shopUpgrades.backpackCapacity
    val selectedIsOpenItem = state.selectedCellIndex?.let { idx ->
        board.tileStates.getOrNull(idx) == TileState.OPEN &&
            board.tileObstacles.getOrElse(idx) { TileObstacle.NONE } == TileObstacle.NONE &&
            board.grid.getOrNull(idx) != null
    } == true
    val canStoreInBackpack = selectedIsOpenItem && board.backpack.size < backpackCapacity
    val isX2Active = board.spawnMultiplier == 2 && board.coins >= GameEngine.MULTIPLIER_X2_COST
    val hasX3Charges = board.x3SpawnsLeft > 0
    val needsFooterGlow = hasX3Charges || isX2Active || board.freeWheelSpins > 0

    val ringPulse = if (needsFooterGlow) {
        val pulseTransition = rememberInfiniteTransition(label = "footer_glow")
        pulseTransition.animateFloat(
            initialValue = 0.65f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(550, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ring_pulse"
        ).value
    } else {
        1f
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(78.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 2.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Plecak
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.BottomCenter
            ) {
                if (canStoreInBackpack) {
                    GlossyPillButton(
                        onClick = onStoreSelected,
                        topColor = CasualColors.GreenTop,
                        bottomColor = CasualColors.GreenBottom,
                        borderColor = CasualColors.GoldLight,
                        cornerRadius = 8.dp,
                        contentPadding = PaddingValues(horizontal = 7.dp, vertical = 1.5.dp),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .zIndex(4f)
                    ) {
                        CasualShadowText(text = "Schowaj", fontSize = 9.sp)
                    }
                }

                DockCircleControl(
                    onClick = onOpenBackpack,
                    topColor = Color(0xFF4F8FF7),
                    bottomColor = Color(0xFF1D418A),
                    ringColor = CasualColors.GoldMain,
                    label = "${board.backpack.size}/$backpackCapacity",
                    contentDesc = "Plecak: ${board.backpack.size} z $backpackCapacity"
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(7.dp)
                    ) {
                        BackpackIllustration()
                    }
                }
            }

            // 2. Sklep
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.BottomCenter
            ) {
                DockCircleControl(
                    onClick = { onOpenShop(0) },
                    topColor = CasualColors.RedTop,
                    bottomColor = CasualColors.RedBottom,
                    ringColor = CasualColors.GoldMain,
                    label = "Sklep",
                    contentDesc = "Otwórz sklep"
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp)
                    ) {
                        ShopIconIllustration()
                    }
                }
            }

            // 3. Centralny Generator (68dp)
            Box(
                modifier = Modifier
                    .width(76.dp)
                    .fillMaxHeight(),
                contentAlignment = Alignment.BottomCenter
            ) {
                if (hasX3Charges) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .zIndex(5f)
                            .shadow(4.dp, RoundedCornerShape(9.dp))
                            .clip(RoundedCornerShape(9.dp))
                            .background(CasualColors.DarkWoodOutline)
                            .padding(1.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CasualColors.GoldLight)
                            .padding(1.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFDB2777), Color(0xFF9333EA))
                                )
                            )
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        CasualShadowText(
                            text = "x3 (${board.x3SpawnsLeft})",
                            color = CasualColors.GoldLight,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                val genRingBrush = when {
                    hasX3Charges -> Brush.sweepGradient(
                        listOf(
                            Color(0xFFEC4899).copy(alpha = ringPulse),
                            CasualColors.GoldLight,
                            Color(0xFF00E5FF).copy(alpha = ringPulse),
                            CasualColors.GoldMain,
                            Color(0xFFEC4899).copy(alpha = ringPulse)
                        )
                    )
                    isX2Active -> Brush.verticalGradient(
                        listOf(
                            CasualColors.CoinTextCyan.copy(alpha = ringPulse),
                            CasualColors.GoldLight
                        )
                    )
                    else -> Brush.verticalGradient(
                        listOf(CasualColors.GoldLight, CasualColors.GoldMain)
                    )
                }

                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = genScale.value
                            scaleY = genScale.value
                        }
                        .size(68.dp)
                        .shadow(10.dp, CircleShape)
                        .clip(CircleShape)
                        .background(CasualColors.DarkWoodOutline)
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(genRingBrush)
                        .padding(2.5.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                if (theme.id == ThemeCatalog.WARZYWNIAK_ID) {
                                    listOf(Color(0xFFA9F458), Color(0xFF3CAE29), Color(0xFF1C6B14))
                                } else {
                                    listOf(palette.generatorRingInner, palette.generatorRingOuter)
                                }
                            )
                        )
                        .drawBehind {
                            drawOval(
                                brush = Brush.verticalGradient(listOf(Color(0x90FFFFFF), Color.Transparent)),
                                topLeft = Offset(size.width * 0.16f, size.height * 0.06f),
                                size = Size(size.width * 0.68f, size.height * 0.34f)
                            )
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            scope.launch {
                                genScale.snapTo(0.87f)
                                genScale.animateTo(
                                    targetValue = 1f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                )
                            }
                            onGeneratorClick()
                        }
                        .padding(8.dp)
                        .semantics { contentDescription = "Generator: ${theme.generatorName}" },
                    contentAlignment = Alignment.Center
                ) {
                    GeneratorIllustration(generatorArtworkKey = theme.generatorArtworkKey)
                }

                if (!hasX3Charges && !state.settings.zen) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .zIndex(5f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CasualColors.DarkWoodOutline)
                            .border(1.dp, if (isX2Active) CasualColors.CoinTextCyan else CasualColors.GoldMain, RoundedCornerShape(8.dp))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        CasualShadowText(
                            text = if (isX2Active) "-2 ⚡" else "-1 ⚡",
                            color = if (isX2Active) CasualColors.CoinTextCyan else CasualColors.GoldLight,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            // 4. Wystrój i dekoracje straganu (Tab 2)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.BottomCenter
            ) {
                DockCircleControl(
                    onClick = { onOpenShop(2) },
                    topColor = CasualColors.AmberTop,
                    bottomColor = CasualColors.AmberBottom,
                    ringColor = CasualColors.GoldLight,
                    label = "Wystrój",
                    contentDesc = "Wystrój i dekoracje straganu"
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp)
                    ) {
                        DecorationIconIllustration(decorId = "decor_cat")
                    }
                }
            }

            // 5. Koło Fortuny
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.BottomCenter
            ) {
                DockCircleControl(
                    onClick = onOpenWheel,
                    topColor = Color(0xFFA855F7),
                    bottomColor = Color(0xFF5B21B6),
                    ringColor = if (board.freeWheelSpins > 0) CasualColors.GoldLight else CasualColors.GoldMain,
                    label = "Koło",
                    badgeCount = board.freeWheelSpins,
                    badgePulse = ringPulse,
                    contentDesc = "Koło Fortuny"
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(5.dp)
                    ) {
                        FortuneWheelIconIllustration()
                    }
                }
            }
        }
    }
}

@Composable
private fun DockCircleControl(
    onClick: () -> Unit,
    topColor: Color,
    bottomColor: Color,
    ringColor: Color,
    label: String,
    contentDesc: String,
    badgeCount: Int = 0,
    badgePulse: Float = 1f,
    iconContent: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Box(contentAlignment = Alignment.Center) {
            GlossyCircleButton(
                onClick = onClick,
                topColor = topColor,
                bottomColor = bottomColor,
                ringColor = ringColor,
                size = 44.dp,
                modifier = Modifier.semantics { contentDescription = contentDesc }
            ) {
                iconContent()
            }

            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 3.dp, y = (-2).dp)
                        .graphicsLayer {
                            val s = 0.94f + 0.12f * badgePulse
                            scaleX = s
                            scaleY = s
                        }
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(CasualColors.RedTop)
                        .border(1.1.dp, CasualColors.GoldLight, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    CasualShadowText(
                        text = "$badgeCount",
                        color = Color.White,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(7.dp))
                .background(CasualColors.DarkWoodOutline)
                .border(0.9.dp, CasualColors.GoldMain, RoundedCornerShape(7.dp))
                .padding(horizontal = 5.dp, vertical = 1.dp)
        ) {
            CasualShadowText(
                text = label,
                color = CasualColors.GoldLight,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
