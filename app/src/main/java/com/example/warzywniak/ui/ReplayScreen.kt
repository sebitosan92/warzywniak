package com.example.warzywniak.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.warzywniak.domain.*
import com.example.warzywniak.model.BoardSaveState
import com.example.warzywniak.viewmodel.GameUiState
import com.example.warzywniak.ui.components.*
import com.example.warzywniak.ui.artwork.ThemeSceneBackground

@Composable
internal fun ReplayScreen(
    campaign: GameUiState,
    index: Int,
    finish: (BoardSaveState) -> Unit,
    exit: () -> Unit
) {
    val theme = campaign.activeTheme
    var board by remember { mutableStateOf(GameEngine.replayBoard(theme, index)) }
    var selected by remember { mutableStateOf<Int?>(null) }
    val state = GameUiState(theme, board, campaign.settings, selectedCellIndex = selected)
    fun move(from: Int, to: Int?) {
        if (to == null) return
        board = when (val result = GameEngine.moveOrMerge(board, from, to, theme)) {
            is MoveOutcome.Merged -> result.newState
            is MoveOutcome.Moved -> result.newState
            else -> board
        }
        selected = null
    }
    BackHandler { exit() }
    Box(Modifier.fillMaxSize()) {
        ThemeSceneBackground(themeId = theme.id, activeDecorations = campaign.cozyProfile.activeDecorations,
            isGreenhouseStage = state.isGreenhouseStage, onDecorationTap = {})
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(3.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(shape = MaterialTheme.shapes.large, color = if (com.example.warzywniak.ui.artwork.LocalNight.current) Color(0xFFD4E5F0) else Color(0xFFFFF0D0)) {
                Column(Modifier.fillMaxWidth().padding(7.dp)) {
                    Text("Powtórka • Etap ${index + 1}   " + "★".repeat(state.projectedStars),
                        style = MaterialTheme.typography.titleLarge)
                    Text("Postęp ${board.stageProgress}/${board.stageTarget}   •   Ruchy ${board.stageMovesUsed}/${board.stageParMoves}")
                    Text("Grasz z darmową energią. Zapiszemy tylko lepszy wynik. Wyjście kończy próbę.",
                        style = MaterialTheme.typography.bodySmall)
                }
            }
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                board.orders.forEachIndexed { slot, order ->
                    OrderCard(theme = theme, boardState = board, order = order,
                        label = if (slot == 0) "Szybkie" else "Wyzwanie",
                        ready = state.canDeliverOrderAt(slot), onDeliver = {
                            GameEngine.deliverOrder(board, theme, slot)?.let { board = it.newState }
                            selected = null
                        }, onInspectLevel = {}, modifier = Modifier.weight(1f).fillMaxHeight())
                }
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val boardSide = minOf(maxWidth, maxHeight)
                    MergeBoard(
                        theme = theme,
                        boardState = state.boardState,
                        selectedCellIndex = state.selectedCellIndex,
                        highlightedPair = state.highlightedPair,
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
                        onCellTap = { cell ->
                            val from = selected
                            if (from != null) move(from, cell)
                            else if (GameEngine.canDragFromCell(board, cell)) selected = cell
                        },
                        onCellDragComplete = ::move,
                        modifier = Modifier.size(boardSide)
                    )

            }
            Surface(shape = MaterialTheme.shapes.large, color = if (com.example.warzywniak.ui.artwork.LocalNight.current) Color(0xFFD4E5F0) else Color(0xFFFFF0D0)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = exit) { Text("Wróć") }
                    TextButton(onClick = {
                        selected?.let { board = GameEngine.deleteItem(board, it) }
                        selected = null
                    }, enabled = selected?.let { GameEngine.canDragFromCell(board, it) } == true) { Text("Usuń") }
                    Button(onClick = {
                        val spawn = GameEngine.spawnFromGenerator(board, theme, zen = true)
                        if (spawn is SpawnOutcome.Spawned) board = spawn.newState
                        selected = null
                    }, enabled = !state.isBoardFull) { Text("Dodaj") }
                }
            }
        }
        if (state.canClaimStageReward) {
            LaunchedEffect(Unit) { finish(board) }
            CasualDialogShell("Powtórka ukończona!", onDismiss = exit) {
                Text("Wynik " + "★".repeat(state.projectedStars) + ". Zachowujesz lepszy rezultat.")
                GlossyPillButton(onClick = exit, topColor = CasualColors.GreenTop,
                    bottomColor = CasualColors.GreenBottom,modifier=Modifier.fillMaxWidth()) {
                    CasualShadowText("Wróć do mapy")
                }
            }
        }
    }
}
