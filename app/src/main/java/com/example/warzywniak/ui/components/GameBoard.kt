package com.example.warzywniak.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.warzywniak.domain.GameEngine
import com.example.warzywniak.model.BoardSaveState
import com.example.warzywniak.model.BoosterType
import com.example.warzywniak.model.ThemeConfig
import com.example.warzywniak.model.TileObstacle
import com.example.warzywniak.model.TileState
import com.example.warzywniak.model.TileTreasure
import com.example.warzywniak.model.TutorialStep
import com.example.warzywniak.ui.artwork.CoinIllustration
import com.example.warzywniak.ui.artwork.ItemIllustration
import com.example.warzywniak.ui.artwork.LadybugIllustration
import com.example.warzywniak.ui.artwork.ObstacleIllustration
import com.example.warzywniak.ui.artwork.ThemeTileWatermark
import com.example.warzywniak.ui.artwork.TreasureBadgeIllustration
import com.example.warzywniak.viewmodel.FloatingLabelState
import com.example.warzywniak.viewmodel.MergeAnimState
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private data class DragSession(
    val fromIndex: Int,
    val level: Int,
    val pointerOffset: Offset
)

private data class SparkleSpec(
    val angleRad: Float,
    val speedMul: Float,
    val sizeMul: Float,
    val isStar: Boolean,
    val color: Color,
    val spinDeg: Float
)

private val BurstParticles: List<SparkleSpec> = listOf(
    SparkleSpec(0.00f * PI.toFloat() * 2f, 1.05f, 1.15f, true, Color(0xFFFFE55C), 140f),
    SparkleSpec(0.07f * PI.toFloat() * 2f, 0.72f, 0.75f, false, Color.White, 0f),
    SparkleSpec(0.14f * PI.toFloat() * 2f, 1.15f, 1.00f, true, Color(0xFFFFC107), -180f),
    SparkleSpec(0.21f * PI.toFloat() * 2f, 0.85f, 0.80f, false, Color(0xFFFFF59D), 0f),
    SparkleSpec(0.28f * PI.toFloat() * 2f, 1.10f, 1.20f, true, Color.White, 160f),
    SparkleSpec(0.35f * PI.toFloat() * 2f, 0.68f, 0.70f, false, Color(0xFFFFB300), 0f),
    SparkleSpec(0.42f * PI.toFloat() * 2f, 1.02f, 1.05f, true, Color(0xFFFFD54F), -120f),
    SparkleSpec(0.50f * PI.toFloat() * 2f, 0.90f, 0.85f, false, Color.White, 0f),
    SparkleSpec(0.57f * PI.toFloat() * 2f, 1.18f, 1.10f, true, Color(0xFFFFE082), 190f),
    SparkleSpec(0.64f * PI.toFloat() * 2f, 0.75f, 0.78f, false, Color(0xFFFFA726), 0f),
    SparkleSpec(0.71f * PI.toFloat() * 2f, 1.08f, 1.15f, true, Color.White, -150f),
    SparkleSpec(0.78f * PI.toFloat() * 2f, 0.82f, 0.72f, false, Color(0xFFFFD54F), 0f),
    SparkleSpec(0.86f * PI.toFloat() * 2f, 1.12f, 1.00f, true, Color(0xFFFFCA28), 130f),
    SparkleSpec(0.93f * PI.toFloat() * 2f, 0.65f, 0.82f, false, Color(0xFFFFF9C4), 0f)
)

@Composable
fun MergeBoard(
    theme: ThemeConfig,
    boardState: BoardSaveState,
    selectedCellIndex: Int?,
    highlightedPair: Pair<Int, Int>?,
    isDeleteMode: Boolean,
    activeBooster: BoosterType?,
    nextUnlockIndex: Int?,
    mergeAnim: MergeAnimState?,
    spawnPopIndex: Int?,
    spawnNonce: Long,
    unlockedCellIndex: Int?,
    unlockNonce: Long,
    revealedIndices: List<Int>,
    particleBurstCell: Int?,
    particleBurstNonce: Long,
    particleBurstIsIce: Boolean = false,
    coinPopupCell: Int?,
    coinPopupAmount: Int,
    coinPopupNonce: Long,
    floatingLabel: FloatingLabelState?,
    onCellTap: (Int) -> Unit,
    onCellDragComplete: (fromIndex: Int, toIndex: Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = theme.palette
    val boardSize = boardState.boardSize.coerceAtLeast(1)
    val currentBoardState by rememberUpdatedState(boardState)
    val currentDeleteMode by rememberUpdatedState(isDeleteMode)
    val currentActiveBooster by rememberUpdatedState(activeBooster)
    val currentOnTap by rememberUpdatedState(onCellTap)
    val currentOnDragComplete by rememberUpdatedState(onCellDragComplete)
    val remainingParMoves = (boardState.stageParMoves - boardState.stageMovesUsed).coerceAtLeast(0)
    val projectedStars = GameEngine.starsForMoves(boardState.stageMovesUsed, boardState.stageParMoves)

    var dragSession by remember { mutableStateOf<DragSession?>(null) }

    val needsBoardPulse = selectedCellIndex != null ||
        highlightedPair != null ||
        activeBooster != null ||
        nextUnlockIndex != null ||
        boardState.bubbleIndex != null ||
        boardState.ladybugIndex != null ||
        boardState.tutorialStep == TutorialStep.DRAG_MERGE

    val pulseAlpha = if (needsBoardPulse) {
        val pulseTransition = rememberInfiniteTransition(label = "board_pulse")
        pulseTransition.animateFloat(
            initialValue = 0.48f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(680, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_alpha"
        ).value
    } else {
        0.8f
    }

    // 1. Animacja podejścia ikon podczas łączenia + sprężystego wyskoku nowego przedmiotu
    val mergeProgress = remember { Animatable(1f) }
    val popScale = remember { Animatable(1f) }
    LaunchedEffect(mergeAnim?.nonce) {
        if (mergeAnim != null) {
            mergeProgress.snapTo(0f)
            mergeProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
            )
            val peak = if (mergeAnim.isNewDiscovery) 1.38f else 1.24f
            popScale.snapTo(peak)
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        } else {
            mergeProgress.snapTo(1f)
            popScale.snapTo(1f)
        }
    }

    // 2. Sprężyste pojawienie się nowego przedmiotu z generatora, sklepu lub plecaka
    val spawnScale = remember { Animatable(1f) }
    val spawnArcY = remember { Animatable(0f) }
    LaunchedEffect(spawnNonce) {
        if (spawnPopIndex != null && spawnNonce > 0L) {
            spawnScale.snapTo(0.32f)
            spawnArcY.snapTo(-18f)
            coroutineScope {
                launch {
                    spawnScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }
                launch {
                    spawnArcY.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
            }
        }
    }

    // 3. Animacja odblokowania pola + odkrycia sąsiednich pól zakrytych
    val unlockScale = remember { Animatable(1f) }
    val unlockFlash = remember { Animatable(0f) }
    val revealScale = remember { Animatable(1f) }
    var activeRevealedSet by remember { mutableStateOf<Set<Int>>(emptySet()) }
    LaunchedEffect(unlockNonce) {
        if (unlockNonce > 0L && (unlockedCellIndex != null || revealedIndices.isNotEmpty())) {
            activeRevealedSet = revealedIndices.toSet()
            unlockScale.snapTo(0.75f)
            unlockFlash.snapTo(1f)
            if (revealedIndices.isNotEmpty()) {
                revealScale.snapTo(0.68f)
            }
            coroutineScope {
                launch {
                    unlockScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
                launch {
                    unlockFlash.animateTo(0f, tween(durationMillis = 420, easing = LinearOutSlowInEasing))
                }
                if (revealedIndices.isNotEmpty()) {
                    launch {
                        revealScale.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                        activeRevealedSet = emptySet()
                    }
                }
            }
        }
    }

    // 4. Wybuch cząsteczek (Canvas overlay)
    var activeBurstCell by remember { mutableStateOf<Int?>(null) }
    val burstProgress = remember { Animatable(1f) }
    LaunchedEffect(particleBurstNonce) {
        if (particleBurstNonce > 0L && particleBurstCell != null) {
            activeBurstCell = particleBurstCell
            burstProgress.snapTo(0f)
            burstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 460, easing = LinearOutSlowInEasing)
            )
            activeBurstCell = null
        }
    }

    // 5. Unosząca się pigułka "+monety" z gwarantowanym wygaszeniem (try/finally)
    var coinAnimCell by remember { mutableStateOf<Int?>(null) }
    var coinAnimAmount by remember { mutableIntStateOf(0) }
    var coinAnimNonce by remember { mutableLongStateOf(0L) }
    val coinFloatProgress = remember { Animatable(1f) }
    LaunchedEffect(coinPopupNonce) {
        if (coinPopupNonce > 0L && coinPopupCell != null && coinPopupAmount > 0) {
            coinAnimCell = coinPopupCell
            coinAnimAmount = coinPopupAmount
            coinAnimNonce = coinPopupNonce
            try {
                coinFloatProgress.snapTo(0f)
                coinFloatProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 860, easing = FastOutSlowInEasing)
                )
            } finally {
                if (coinAnimNonce == coinPopupNonce) {
                    coinAnimCell = null
                }
            }
        }
    }
    LaunchedEffect(coinPopupCell) {
        if (coinPopupCell == null) {
            coinAnimCell = null
        }
    }

    val outerShape = RoundedCornerShape(24.dp)
    val midShape = RoundedCornerShape(22.dp)
    val goldShape = RoundedCornerShape(18.dp)
    val innerGridShape = RoundedCornerShape(13.dp)

    // Drewniano-złota rama 2.5D planszy + pływająca odznaka ruchów i gwiazdek
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(14.dp, outerShape)
                .clip(outerShape)
                .background(CasualColors.DarkWoodOutline)
                .padding(2.dp)
                .clip(midShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            palette.boardFrameOuter.copy(alpha = 0.98f),
                            CasualColors.WoodDeep
                        )
                    )
                )
                .drawBehind {
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(Color(0x36FFFFFF), Color.Transparent)),
                        topLeft = Offset(size.width * 0.03f, 2f),
                        size = Size(size.width * 0.94f, size.height * 0.08f),
                        cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx())
                    )
                }
                .padding(6.dp)
                .clip(goldShape)
                .background(
                    Brush.verticalGradient(
                        listOf(palette.goldHighlight, palette.orderCardBorder, CasualColors.GoldDark)
                    )
                )
                .padding(2.5.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(palette.boardFrameInner)
                .padding(3.dp)
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val density = LocalDensity.current
                val gridSideDp = minOf(maxWidth, maxHeight)
                val gridSidePx = with(density) { gridSideDp.toPx() }
                val cellSizeDp = gridSideDp / boardSize
                val cellSizePx = gridSidePx / boardSize

                val activeSourceIndex = dragSession?.fromIndex ?: selectedCellIndex
                val activeSourceLevel = activeSourceIndex?.let { idx ->
                    if (GameEngine.canDragFromCell(currentBoardState, idx)) {
                        currentBoardState.grid.getOrNull(idx)
                    } else {
                        null
                    }
                }
                val hoveredCellIndex = dragSession?.let { session ->
                    cellIndexAt(session.pointerOffset, cellSizePx, boardSize)
                }

                val isDenseBoard = boardSize >= 8
                val tileCornerDp = if (isDenseBoard) 5.dp else 7.dp
                val tilePaddingDp = if (isDenseBoard) 1.dp else 1.5.dp
                val treasureBadgeSize = if (isDenseBoard) 14.dp else 16.dp
                val lockBadgeSize = if (isDenseBoard) 11.dp else 13.dp
                val lockIconSize = if (isDenseBoard) 7.5.dp else 8.5.dp

                Box(
                    modifier = Modifier
                        .size(gridSideDp)
                        .align(Alignment.Center)
                        .pointerInput(theme.id, boardSize, gridSidePx) {
                            val slop = viewConfiguration.touchSlop
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val startIndex = cellIndexAt(down.position, cellSizePx, boardSize)
                                var isDragging = false
                                var lastPos = down.position
                                val startItemLevel = if (
                                    startIndex != null &&
                                    !currentDeleteMode &&
                                    currentActiveBooster == null &&
                                    GameEngine.canDragFromCell(currentBoardState, startIndex)
                                ) {
                                    currentBoardState.grid.getOrNull(startIndex)
                                } else {
                                    null
                                }

                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                        ?: event.changes.firstOrNull()
                                        ?: break

                                    if (!change.pressed) {
                                        if (isDragging && startIndex != null) {
                                            val dropCell = cellIndexAt(lastPos, cellSizePx, boardSize)
                                            dragSession = null
                                            currentOnDragComplete(startIndex, dropCell)
                                        } else if (startIndex != null) {
                                            currentOnTap(startIndex)
                                        }
                                        change.consume()
                                        break
                                    }

                                    if (change.positionChanged()) {
                                        lastPos = change.position
                                        val dist = (lastPos - down.position).getDistance()
                                        if (!isDragging && dist > slop && startIndex != null && startItemLevel != null) {
                                            isDragging = true
                                        }
                                        if (isDragging && startIndex != null && startItemLevel != null) {
                                            dragSession = DragSession(
                                                fromIndex = startIndex,
                                                level = startItemLevel,
                                                pointerOffset = lastPos
                                            )
                                            change.consume()
                                        }
                                    }
                                }
                                if (dragSession != null) {
                                    dragSession = null
                                }
                            }
                        }
                ) {
                    // Warstwa 1: Dynamiczna siatka (6x6 .. 9x9) przycięta do zaokrąglenia wewnętrznego
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(innerGridShape)
                    ) {
                        for (row in 0 until boardSize) {
                            Row(modifier = Modifier.weight(1f)) {
                                for (col in 0 until boardSize) {
                                    val idx = GameEngine.indexOf(row, col, boardSize)
                                    val tileState = boardState.tileStates.getOrElse(idx) { TileState.COVERED }
                                    val itemLevel = boardState.grid.getOrNull(idx)
                                    val treasure = boardState.tileTreasures.getOrElse(idx) { TileTreasure.NONE }
                                    val obstacle = boardState.tileObstacles.getOrElse(idx) { TileObstacle.NONE }
                                    val isOpen = tileState == TileState.OPEN
                                    val isSemiLocked = tileState == TileState.SEMI_LOCKED
                                    val isCovered = tileState == TileState.COVERED
                                    val isNextUnlock = idx == nextUnlockIndex
                                    val isSelected = idx == selectedCellIndex && isOpen && obstacle == TileObstacle.NONE
                                    val isDraggedSource = dragSession?.fromIndex == idx
                                    val isHovered = hoveredCellIndex == idx && dragSession != null
                                    val isCheckerEven = (row + col) % 2 == 0

                                    val isMatchingTarget = activeSourceIndex != null &&
                                        GameEngine.canMerge(currentBoardState, activeSourceIndex, idx, theme.maxLevel)
                                    val isWildMergeHighlight = isMatchingTarget && (
                                        activeSourceLevel == GameEngine.WILD_CARD_LEVEL ||
                                            itemLevel == GameEngine.WILD_CARD_LEVEL
                                        )

                                    val isPairHighlighted = highlightedPair != null &&
                                        (highlightedPair.first == idx || highlightedPair.second == idx)
                                    val isTutorialLevel1 = boardState.tutorialStep == TutorialStep.DRAG_MERGE &&
                                        itemLevel == 1 && isOpen && obstacle == TileObstacle.NONE

                                    val isBoosterCandidate = when (activeBooster) {
                                        BoosterType.SHOVEL -> idx != boardState.bubbleIndex &&
                                            (obstacle != TileObstacle.NONE || !isOpen)
                                        BoosterType.WATERING_CAN -> idx != boardState.bubbleIndex &&
                                            (isOpen || isSemiLocked)
                                        BoosterType.FERTILIZER -> idx != boardState.bubbleIndex &&
                                            isOpen &&
                                            obstacle == TileObstacle.NONE &&
                                            (itemLevel in 1 until theme.maxLevel)
                                        null -> false
                                    }
                                    val isPriorityWaterTarget = activeBooster == BoosterType.WATERING_CAN &&
                                        isBoosterCandidate &&
                                        (
                                            isSemiLocked ||
                                                obstacle == TileObstacle.FROZEN_ICE ||
                                                obstacle == TileObstacle.WEEDS ||
                                                obstacle == TileObstacle.CATERPILLAR ||
                                                hasAdjacentWaterObstacle(boardState, idx, boardSize)
                                            )

                                    val cellBg = when (tileState) {
                                        TileState.OPEN -> if (isCheckerEven) palette.tileOpenLight else palette.tileOpenDark
                                        TileState.SEMI_LOCKED -> if (isCheckerEven) palette.tileSemiLockedLight else palette.tileSemiLockedDark
                                        TileState.COVERED -> if (isCheckerEven) palette.tileCoveredLight else palette.tileCoveredDark
                                    }

                                    val isBubbleCell = idx == boardState.bubbleIndex && isOpen
                                    val bubbleItem = if (isBubbleCell) theme.itemForLevel(boardState.bubbleLevel) else null
                                    val itemArtworkKey = artworkKeyForLevel(theme, itemLevel)
                                    val itemDef = if (itemLevel != null && itemLevel != GameEngine.WILD_CARD_LEVEL) {
                                        theme.itemForLevel(itemLevel)
                                    } else {
                                        null
                                    }
                                    val cellSemanticDesc = when {
                                        isBubbleCell && bubbleItem != null ->
                                            "Magiczna Bańka: ${bubbleItem.name}, pozostało ${boardState.bubbleMovesLeft} ruchów"
                                        isCovered -> "Zakryte pole ${row + 1}-${col + 1}"
                                        obstacle == TileObstacle.FROZEN_ICE && itemDef != null ->
                                            "Lód z ${itemDef.name}, połącz aby skruszyć"
                                        obstacle == TileObstacle.CATERPILLAR && itemDef != null ->
                                            "Gąsienica na ${itemDef.name}"
                                        obstacle == TileObstacle.CRACKED_CRATE -> "Skrzynka na polu ${row + 1}-${col + 1}"
                                        obstacle == TileObstacle.WEEDS -> "Chwasty na polu ${row + 1}-${col + 1}"
                                        obstacle == TileObstacle.STONE_BOULDER -> "Głaz na polu ${row + 1}-${col + 1}"
                                        obstacle == TileObstacle.STONE_CRACKED -> "Pęknięty głaz na polu ${row + 1}-${col + 1}"
                                        isSemiLocked && itemLevel == GameEngine.WILD_CARD_LEVEL ->
                                            "Częściowo zablokowane pole z kartą WILD"
                                        isSemiLocked && itemDef != null ->
                                            "Częściowo zablokowane pole z przedmiotem ${itemDef.name}, połącz aby odblokować"
                                        isSemiLocked -> "Częściowo zablokowane pole ${row + 1}-${col + 1}"
                                        itemLevel == GameEngine.WILD_CARD_LEVEL ->
                                            "Karta WILD, pole ${row + 1}-${col + 1}"
                                        itemDef != null -> "${itemDef.name}, poziom ${itemDef.level}, pole ${row + 1}-${col + 1}"
                                        else -> "Wolne pole ${row + 1}-${col + 1}"
                                    }

                                    val tileShape = RoundedCornerShape(tileCornerDp)
                                    val isNewlyRevealed = idx in activeRevealedSet
                                    val cellRevealScale = if (isNewlyRevealed) revealScale.value else 1f

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .padding(tilePaddingDp)
                                            .graphicsLayer {
                                                scaleX = cellRevealScale
                                                scaleY = cellRevealScale
                                            }
                                            .clip(tileShape)
                                            .background(cellBg)
                                            .drawBehind {
                                                val cornerPx = tileCornerDp.toPx()
                                                when (tileState) {
                                                    TileState.OPEN -> {
                                                        drawLine(
                                                            color = Color(0x55FFFFFF),
                                                            start = Offset(4f, 2f),
                                                            end = Offset(size.width - 4f, 2f),
                                                            strokeWidth = 2f
                                                        )
                                                        drawLine(
                                                            color = Color(0x1C002B5C),
                                                            start = Offset(4f, size.height - 2f),
                                                            end = Offset(size.width - 4f, size.height - 2f),
                                                            strokeWidth = 2.5f
                                                        )
                                                    }
                                                    TileState.SEMI_LOCKED -> {
                                                        drawRoundRect(
                                                            color = palette.boardFrameOuter.copy(alpha = 0.45f),
                                                            style = Stroke(width = 3.0f),
                                                            cornerRadius = CornerRadius(cornerPx, cornerPx)
                                                        )
                                                        drawLine(
                                                            color = Color(0x302A1205),
                                                            start = Offset(3f, 2f),
                                                            end = Offset(size.width - 3f, 2f),
                                                            strokeWidth = 2.0f
                                                        )
                                                    }
                                                    TileState.COVERED -> {
                                                        drawRoundRect(
                                                            color = palette.boardFrameInner.copy(alpha = 0.30f),
                                                            style = Stroke(width = 2f),
                                                            cornerRadius = CornerRadius(cornerPx, cornerPx)
                                                        )
                                                    }
                                                }
                                            }
                                            .semantics { contentDescription = cellSemanticDesc },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        // Stan COVERED: motywowy znak wodny
                                        if (isCovered) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(if (isDenseBoard) 4.dp else 6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                ThemeTileWatermark(
                                                    themeId = theme.id,
                                                    tint = palette.boardFrameInner.copy(alpha = 0.28f)
                                                )
                                            }
                                        }

                                        // Przerywana ramka dla następnego pola odblokowywanego przez zamówienie
                                        if (isNextUnlock && !isOpen && !isMatchingTarget && !isBoosterCandidate) {
                                            Canvas(modifier = Modifier.fillMaxSize()) {
                                                val cornerPx = tileCornerDp.toPx()
                                                drawRoundRect(
                                                    color = palette.tileNextUnlockBorder.copy(alpha = 0.60f + 0.35f * pulseAlpha),
                                                    cornerRadius = CornerRadius(cornerPx, cornerPx),
                                                    style = Stroke(
                                                        width = 3.6f,
                                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 6f), 0f),
                                                        cap = StrokeCap.Round
                                                    )
                                                )
                                            }
                                        }

                                        // Rysunek przedmiotu na polu (OPEN lub SEMI_LOCKED, w tym pod lodem / gąsienicą)
                                        val isAnimatingIntoThisCell = mergeAnim != null &&
                                            mergeAnim.toIndex == idx &&
                                            mergeProgress.value < 1f

                                        if (itemArtworkKey != null && !isCovered && !isDraggedSource && !isAnimatingIntoThisCell) {
                                            val itemScale = when {
                                                mergeAnim?.toIndex == idx -> popScale.value
                                                spawnPopIndex == idx -> spawnScale.value
                                                unlockedCellIndex == idx -> unlockScale.value
                                                isSelected -> 1.09f
                                                else -> 1f
                                            }
                                            val itemOffsetY = if (spawnPopIndex == idx) spawnArcY.value else 0f
                                            val itemAlpha = if (isSemiLocked) 0.86f else 1f
                                            val itemPad = when {
                                                isDenseBoard && isSemiLocked -> 3.dp
                                                isDenseBoard -> 2.dp
                                                isSemiLocked -> 4.5.dp
                                                else -> 3.dp
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(itemPad)
                                                    .graphicsLayer {
                                                        scaleX = itemScale
                                                        scaleY = itemScale
                                                        translationY = itemOffsetY
                                                        alpha = itemAlpha
                                                    }
                                            ) {
                                                ItemIllustration(artworkKey = itemArtworkKey)
                                            }
                                        }

                                        // Przeszkody na planszy (FROZEN_ICE / CATERPILLAR nakładane na warzywo, pozostałe samodzielnie)
                                        if (obstacle != TileObstacle.NONE && !isCovered) {
                                            val obsPad = when (obstacle) {
                                                TileObstacle.FROZEN_ICE -> 0.5.dp
                                                TileObstacle.CATERPILLAR -> 1.dp
                                                else -> if (isDenseBoard) 1.5.dp else 2.dp
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(obsPad)
                                            ) {
                                                ObstacleIllustration(obstacleName = obstacle.name)
                                            }
                                        }

                                        // Subtelna ikona kłódki lub + na polu SEMI_LOCKED
                                        if (isSemiLocked && itemArtworkKey != null && !isCovered && !isDraggedSource && !isAnimatingIntoThisCell) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(if (isDenseBoard) 1.5.dp else 2.dp)
                                                    .size(lockBadgeSize)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isMatchingTarget) palette.goldHighlight
                                                        else CasualColors.WoodDark.copy(alpha = 0.85f)
                                                    )
                                                    .border(0.8.dp, Color(0x99FFF8E6), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = if (isNextUnlock) Icons.Rounded.Add else Icons.Rounded.Lock,
                                                    contentDescription = null,
                                                    tint = if (isMatchingTarget) CasualColors.DarkWoodOutline else Color(0xFFFFE082),
                                                    modifier = Modifier.size(lockIconSize)
                                                )
                                            }
                                        }

                                        // Czerwona ikonka w trybie usuwania
                                        if (isDeleteMode && isOpen && obstacle == TileObstacle.NONE && itemArtworkKey != null) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .border(1.5.dp, Color(0xBBFF5252), tileShape)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(2.dp)
                                                    .size(if (isDenseBoard) 13.dp else 15.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFFD32F2F))
                                                    .border(1.dp, Color.White, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(if (isDenseBoard) 8.5.dp else 10.dp)
                                                )
                                            }
                                        } else if (idx == boardState.ladybugIndex && itemDef != null && isOpen && obstacle == TileObstacle.NONE) {
                                            // Urocza biedronka bonusowa z odliczaniem ruchów
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(1.dp)
                                                    .size(if (isDenseBoard) 15.dp else 18.dp)
                                                    .graphicsLayer {
                                                        val s = 0.94f + 0.14f * pulseAlpha
                                                        scaleX = s
                                                        scaleY = s
                                                        translationY = -(pulseAlpha - 0.5f) * 3f
                                                    }
                                            ) {
                                                LadybugIllustration()
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(1.5.dp)
                                                    .clip(RoundedCornerShape(5.dp))
                                                    .background(CasualColors.DarkWoodOutline)
                                                    .border(0.8.dp, CasualColors.GoldMain, RoundedCornerShape(5.dp))
                                                    .padding(horizontal = 3.dp, vertical = 0.5.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                CasualShadowText(
                                                    text = "${boardState.ladybugMovesLeft}",
                                                    color = CasualColors.GoldLight,
                                                    fontSize = if (isDenseBoard) 7.sp else 8.sp,
                                                    fontWeight = FontWeight.Black
                                                )
                                            }
                                        }

                                        if (isBubbleCell && bubbleItem != null) {
                                            // Magiczna Bańka z przedmiotem w środku
                                            val bobY = (pulseAlpha - 0.74f) * 5.5f
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(if (isDenseBoard) 1.5.dp else 2.5.dp)
                                                    .graphicsLayer {
                                                        translationY = bobY
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Box(
                                                    modifier = Modifier.fillMaxSize(0.78f),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    ItemIllustration(artworkKey = bubbleItem.artworkKey)
                                                }
                                                Canvas(modifier = Modifier.fillMaxSize()) {
                                                    val r = size.minDimension * 0.48f
                                                    val c = Offset(size.width * 0.5f, size.height * 0.5f)
                                                    drawCircle(
                                                        brush = Brush.radialGradient(
                                                            colors = listOf(
                                                                Color(0x28FFFFFF),
                                                                Color(0x4580DEEA),
                                                                Color(0x55F48FB1),
                                                                Color(0x8AE0F7FA)
                                                            ),
                                                            center = Offset(c.x - r * 0.25f, c.y - r * 0.25f),
                                                            radius = (r * 1.25f).coerceAtLeast(1f)
                                                        ),
                                                        radius = r,
                                                        center = c
                                                    )
                                                    drawCircle(
                                                        brush = Brush.linearGradient(
                                                            colors = listOf(
                                                                Color(0xEEFFFFFF),
                                                                Color(0xCC67E8F9),
                                                                Color(0xCCF48FB1)
                                                            )
                                                        ),
                                                        radius = r,
                                                        center = c,
                                                        style = Stroke(width = (size.minDimension * 0.055f).coerceAtLeast(1.5f))
                                                    )
                                                    drawArc(
                                                        color = Color(0xDDFFFFFF),
                                                        startAngle = 205f,
                                                        sweepAngle = 72f,
                                                        useCenter = false,
                                                        topLeft = Offset(c.x - r * 0.74f, c.y - r * 0.74f),
                                                        size = Size(r * 1.48f, r * 1.48f),
                                                        style = Stroke(
                                                            width = (size.minDimension * 0.065f).coerceAtLeast(1.7f),
                                                            cap = StrokeCap.Round
                                                        )
                                                    )
                                                    drawCircle(
                                                        color = Color(0xCCFFFFFF),
                                                        radius = r * 0.11f,
                                                        center = Offset(c.x + r * 0.42f, c.y + r * 0.38f)
                                                    )
                                                }
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(1.5.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(Color(0xFF0E7490))
                                                    .border(0.9.dp, Color(0xFFBAE6FD), RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 3.5.dp, vertical = 0.5.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                CasualShadowText(
                                                    text = "${boardState.bubbleMovesLeft}",
                                                    color = Color.White,
                                                    fontSize = if (isDenseBoard) 7.5.sp else 8.5.sp,
                                                    fontWeight = FontWeight.Black
                                                )
                                            }
                                        } else if (isCovered && isNextUnlock) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(2.dp)
                                                    .size(if (isDenseBoard) 12.dp else 14.dp)
                                                    .clip(CircleShape)
                                                    .background(palette.tileNextUnlockBorder.copy(alpha = 0.85f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Add,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(if (isDenseBoard) 8.5.dp else 10.dp)
                                                )
                                            }
                                        }

                                        // Odznaka skarbu w narożniku zakrytych i karmelowych pól
                                        if (!isOpen && (treasure == TileTreasure.COIN_POUCH || treasure == TileTreasure.WILD_CARD)) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(1.5.dp)
                                                    .size(treasureBadgeSize)
                                            ) {
                                                TreasureBadgeIllustration(isWild = treasure == TileTreasure.WILD_CARD)
                                            }
                                        }

                                        // Podświetlenie prawidłowych celów aktywnego boostera (Łopatka, Konewka, Nawóz)
                                        if (isBoosterCandidate) {
                                            val boosterColor = when (activeBooster) {
                                                BoosterType.SHOVEL -> palette.goldHighlight
                                                BoosterType.WATERING_CAN -> Color(0xFF38BDF8)
                                                BoosterType.FERTILIZER -> Color(0xFF34D399)
                                                null -> palette.goldHighlight
                                            }
                                            val strongTarget = activeBooster != BoosterType.WATERING_CAN || isPriorityWaterTarget
                                            val bgAlpha = if (strongTarget) 0.22f * pulseAlpha else 0.08f * pulseAlpha
                                            val borderAlpha = if (strongTarget) 0.72f + 0.28f * pulseAlpha else 0.42f + 0.24f * pulseAlpha
                                            val borderW = if (strongTarget) {
                                                if (isDenseBoard) 2.dp else 2.5.dp
                                            } else {
                                                1.3.dp
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(boosterColor.copy(alpha = bgAlpha))
                                                    .border(
                                                        width = borderW,
                                                        color = boosterColor.copy(alpha = borderAlpha),
                                                        shape = tileShape
                                                    )
                                            )
                                        }

                                        // Podświetlenie pasujących celów łączenia / podpowiedzi pełnej planszy / samouczka
                                        if (isMatchingTarget || isPairHighlighted || isTutorialLevel1) {
                                            val isSemiMatch = isMatchingTarget && isSemiLocked
                                            val ringColor = when {
                                                isPairHighlighted -> Color(0xFFFF5252).copy(alpha = pulseAlpha)
                                                isWildMergeHighlight || isSemiMatch ->
                                                    palette.goldHighlight.copy(alpha = 0.72f + 0.28f * pulseAlpha)
                                                isMatchingTarget ->
                                                    palette.deliverButtonBg.copy(alpha = 0.70f + 0.30f * pulseAlpha)
                                                else -> palette.goldHighlight.copy(alpha = 0.48f + 0.45f * pulseAlpha)
                                            }
                                            if (isSemiMatch || isWildMergeHighlight) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(palette.goldHighlight.copy(alpha = 0.18f * pulseAlpha))
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .border(
                                                        width = if (isSemiMatch || isPairHighlighted || isWildMergeHighlight) 2.3.dp else 2.dp,
                                                        color = ringColor,
                                                        shape = tileShape
                                                    )
                                            )
                                        }

                                        // Podświetlenie pola pod palcem w trakcie drag-and-drop
                                        if (isHovered && !isDraggedSource) {
                                            val canDrop = GameEngine.isEmptyOpenCell(currentBoardState, idx) || isMatchingTarget
                                            val dropTint = when {
                                                (isMatchingTarget && isSemiLocked) || isWildMergeHighlight ->
                                                    palette.goldHighlight.copy(alpha = 0.34f)
                                                canDrop -> palette.deliverButtonBg.copy(alpha = 0.28f)
                                                else -> Color(0x34D32F2F)
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(dropTint)
                                            )
                                            if (canDrop) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .border(
                                                            width = 2.dp,
                                                            color = if (isSemiLocked || isWildMergeHighlight) palette.goldHighlight else palette.deliverButtonBg,
                                                            shape = tileShape
                                                        )
                                                )
                                            }
                                        }

                                        // Złote narożniki zaznaczenia na polu OPEN
                                        if (isSelected) {
                                            SelectionBrackets(
                                                color = Color(0xFFFFD54F),
                                                pulse = pulseAlpha
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                // Warstwa 2: Złoty błysk odblokowania kafelka
                if (unlockedCellIndex != null && unlockFlash.value > 0f && unlockedCellIndex in 0 until boardState.cellCount) {
                    val uCenter = cellCenterOffset(unlockedCellIndex, cellSizePx, boardSize)
                    val flashT = 1f - unlockFlash.value
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val ringRadius = cellSizePx * (0.45f + 0.45f * flashT)
                        drawCircle(
                            color = palette.goldHighlight.copy(alpha = unlockFlash.value * 0.85f),
                            radius = ringRadius,
                            center = uCenter,
                            style = Stroke(width = 6f * unlockFlash.value + 1.5f)
                        )
                    }
                }

                // Warstwa 3: Animacja zbliżania dwóch łączonych przedmiotów
                if (mergeAnim != null && mergeProgress.value < 1f) {
                    val sourceKey = artworkKeyForLevel(theme, mergeAnim.sourceLevel)
                    val targetKey = artworkKeyForLevel(theme, mergeAnim.targetLevel)
                        ?: artworkKeyForLevel(theme, (mergeAnim.mergedLevel - 1).coerceAtLeast(1))
                    if (sourceKey != null && targetKey != null) {
                        val fromCenter = cellCenterOffset(mergeAnim.fromIndex, cellSizePx, boardSize)
                        val toCenter = cellCenterOffset(mergeAnim.toIndex, cellSizePx, boardSize)
                        val t = mergeProgress.value
                        val movingPos = Offset(
                            x = fromCenter.x + (toCenter.x - fromCenter.x) * t,
                            y = fromCenter.y + (toCenter.y - fromCenter.y) * t
                        )
                        val itemSizeDp = cellSizeDp * 0.88f
                        val halfItemPx = with(density) { itemSizeDp.toPx() / 2f }

                        Box(
                            modifier = Modifier
                                .zIndex(10f)
                                .offset {
                                    IntOffset(
                                        (toCenter.x - halfItemPx).roundToInt(),
                                        (toCenter.y - halfItemPx).roundToInt()
                                    )
                                }
                                .size(itemSizeDp)
                                .graphicsLayer {
                                    scaleX = 1f - 0.14f * t
                                    scaleY = 1f - 0.14f * t
                                }
                        ) {
                            ItemIllustration(artworkKey = targetKey)
                        }

                        Box(
                            modifier = Modifier
                                .zIndex(11f)
                                .offset {
                                    IntOffset(
                                        (movingPos.x - halfItemPx).roundToInt(),
                                        (movingPos.y - halfItemPx).roundToInt()
                                    )
                                }
                                .size(itemSizeDp)
                                .graphicsLayer {
                                    scaleX = 1.10f - 0.18f * t
                                    scaleY = 1.10f - 0.18f * t
                                }
                        ) {
                            ItemIllustration(artworkKey = sourceKey)
                        }
                    }
                }

                // Warstwa 4: Wybuch złotych i białych gwiazdek (Canvas Particle Burst)
                val burstCell = activeBurstCell
                if (burstCell != null && burstProgress.value < 1f && burstCell in 0 until boardState.cellCount) {
                    val burstCenter = cellCenterOffset(burstCell, cellSizePx, boardSize)
                    val t = burstProgress.value
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(15f)
                    ) {
                        val maxRadius = cellSizePx * 1.12f
                        val gravity = cellSizePx * 0.42f
                        val ease = 1f - (1f - t) * (1f - t)
                        val fadeAlpha = (1f - ((t - 0.32f) / 0.68f).coerceIn(0f, 1f))

                        if (t < 0.45f) {
                            val glowAlpha = ((1f - t / 0.45f) * 0.55f).coerceIn(0f, 1f)
                            val glowColor = if (particleBurstIsIce) Color(0xFF80DEEA) else Color(0xFFFFF59D)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(glowColor.copy(alpha = glowAlpha), Color.Transparent),
                                    center = burstCenter,
                                    radius = cellSizePx * (0.4f + t * 0.9f)
                                ),
                                radius = cellSizePx * (0.4f + t * 0.9f),
                                center = burstCenter
                            )
                        }

                        BurstParticles.forEachIndexed { idxP, p ->
                            val dist = maxRadius * p.speedMul * ease
                            val px = burstCenter.x + cos(p.angleRad) * dist
                            val py = burstCenter.y + sin(p.angleRad) * dist + gravity * t * t
                            val particleSize = cellSizePx * 0.13f * p.sizeMul * (1f - 0.35f * t)
                            val baseCol = if (particleBurstIsIce) {
                                when (idxP % 3) {
                                    0 -> Color(0xFFE0F7FA)
                                    1 -> Color(0xFF4DD0E1)
                                    else -> Color(0xFF80DEEA)
                                }
                            } else {
                                p.color
                            }
                            val col = baseCol.copy(alpha = fadeAlpha)

                            if (p.isStar) {
                                drawFourPointStar(
                                    center = Offset(px, py),
                                    radius = particleSize,
                                    rotationDeg = p.spinDeg * t,
                                    color = col
                                )
                            } else {
                                drawCircle(
                                    color = col,
                                    radius = particleSize * 0.52f,
                                    center = Offset(px, py)
                                )
                            }
                        }
                    }
                }

                // Warstwa 5: Przeciągany przedmiot podążający za palcem (obsługuje też WILD)
                val activeDrag = dragSession
                if (activeDrag != null) {
                    val dragArtworkKey = artworkKeyForLevel(theme, activeDrag.level)
                    if (dragArtworkKey != null) {
                        val dragSizeDp = cellSizeDp * 1.28f
                        val halfDragPx = with(density) { dragSizeDp.toPx() / 2f }
                        Box(
                            modifier = Modifier
                                .zIndex(20f)
                                .offset {
                                    IntOffset(
                                        (activeDrag.pointerOffset.x - halfDragPx).roundToInt(),
                                        (activeDrag.pointerOffset.y - halfDragPx - cellSizePx * 0.22f).roundToInt()
                                    )
                                }
                                .size(dragSizeDp)
                                .graphicsLayer {
                                    scaleX = 1.08f
                                    scaleY = 1.08f
                                }
                        ) {
                            ItemIllustration(artworkKey = dragArtworkKey)
                        }
                    }
                }

                // Warstwa 6: Unosząca się pigułka "+monety" po połączeniu, dostawie lub skarbie
                val activeCoinCell = coinAnimCell
                if (activeCoinCell != null &&
                    activeCoinCell in 0 until boardState.cellCount &&
                    coinFloatProgress.value < 1f
                ) {
                    val cCenter = cellCenterOffset(activeCoinCell, cellSizePx, boardSize)
                    val t = coinFloatProgress.value
                    val coinAlpha = when {
                        t < 0.16f -> (t / 0.16f).coerceIn(0f, 1f)
                        t > 0.65f -> (1f - (t - 0.65f) / 0.35f).coerceIn(0f, 1f)
                        else -> 1f
                    }
                    val hasDiscoverySameCell = floatingLabel?.cellIndex == activeCoinCell
                    val xShift = if (hasDiscoverySameCell) cellSizePx * 0.42f else 0f
                    val pillApproxW = maxOf(cellSizePx * 1.38f, with(density) { 64.dp.toPx() })
                    val pillX = (cCenter.x - pillApproxW * 0.5f + xShift)
                        .coerceIn(4f, (gridSidePx - pillApproxW).coerceAtLeast(4f))
                    val baseY = cCenter.y - cellSizePx * (if (hasDiscoverySameCell) 1.38f else 0.78f)
                    val pillY = (baseY - cellSizePx * 0.72f * t).coerceAtLeast(2f)

                    Box(
                        modifier = Modifier
                            .zIndex(28f)
                            .offset { IntOffset(pillX.roundToInt(), pillY.roundToInt()) }
                            .graphicsLayer { alpha = coinAlpha }
                            .shadow(5.dp, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .background(CasualColors.DarkWoodOutline)
                            .padding(1.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(CasualColors.GoldMain)
                            .padding(1.2.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.verticalGradient(listOf(CasualColors.WoodMedium, CasualColors.WoodDeep)))
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(14.dp)) {
                                CoinIllustration()
                            }
                            Spacer(modifier = Modifier.width(3.dp))
                            CasualShadowText(
                                text = "+$coinAnimAmount",
                                color = CasualColors.GoldLight,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // Warstwa 7: Etykieta odkrycia, combo lub szczęśliwego skoku
                val labelToShow = floatingLabel
                if (labelToShow != null && labelToShow.cellIndex in 0 until boardState.cellCount) {
                    val center = cellCenterOffset(labelToShow.cellIndex, cellSizePx, boardSize)
                    val estWidthPx = maxOf(cellSizePx * 2.9f, with(density) { 170.dp.toPx() })
                    val labelX = (center.x - estWidthPx * 0.5f)
                        .coerceIn(4f, (gridSidePx - estWidthPx).coerceAtLeast(4f))
                    val labelY = (center.y - cellSizePx * 1.05f)
                        .coerceAtLeast(4f)
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + scaleIn(initialScale = 0.8f),
                        exit = fadeOut() + scaleOut(),
                        modifier = Modifier
                            .zIndex(30f)
                            .offset { IntOffset(labelX.roundToInt(), labelY.roundToInt()) }
                    ) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = (gridSideDp - 8.dp).coerceAtLeast(100.dp))
                                .shadow(6.dp, RoundedCornerShape(14.dp))
                                .clip(RoundedCornerShape(14.dp))
                                .background(CasualColors.DarkWoodOutline)
                                .padding(1.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    if (labelToShow.isDiscovery) CasualColors.GoldMain
                                    else palette.orderCardBorder
                                )
                                .padding(1.5.dp)
                                .clip(RoundedCornerShape(11.5.dp))
                                .background(
                                    Brush.verticalGradient(
                                        if (labelToShow.isDiscovery) {
                                            listOf(CasualColors.AmberTop, CasualColors.AmberBottom)
                                        } else {
                                            listOf(CasualColors.WoodMedium, CasualColors.WoodDark)
                                        }
                                    )
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            CasualShadowText(
                                text = labelToShow.text,
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }

        // Kompaktowy licznik ruchów i przewidywanych gwiazdek na górnej ramce planszy
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 12.dp, y = (-3).dp)
                .zIndex(35f)
                .shadow(4.dp, RoundedCornerShape(9.dp))
                .clip(RoundedCornerShape(9.dp))
                .background(CasualColors.DarkWoodOutline)
                .padding(1.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(CasualColors.GoldMain)
                .padding(1.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(Brush.verticalGradient(listOf(CasualColors.WoodMedium, CasualColors.WoodDeep)))
                .padding(horizontal = 7.dp, vertical = 1.5.dp)
        ) {
            CasualShadowText(
                text = "Ruchy: $remainingParMoves • ${"★".repeat(projectedStars)}${"☆".repeat(3 - projectedStars)}",
                color = CasualColors.GoldLight,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

private fun hasAdjacentWaterObstacle(
    boardState: BoardSaveState,
    index: Int,
    boardSize: Int
): Boolean {
    val r = GameEngine.rowOf(index, boardSize)
    val c = GameEngine.colOf(index, boardSize)
    val neighbors = buildList {
        if (r > 0) add(GameEngine.indexOf(r - 1, c, boardSize))
        if (r < boardSize - 1) add(GameEngine.indexOf(r + 1, c, boardSize))
        if (c > 0) add(GameEngine.indexOf(r, c - 1, boardSize))
        if (c < boardSize - 1) add(GameEngine.indexOf(r, c + 1, boardSize))
    }
    return neighbors.any { adj ->
        when (boardState.tileObstacles.getOrElse(adj) { TileObstacle.NONE }) {
            TileObstacle.FROZEN_ICE,
            TileObstacle.WEEDS,
            TileObstacle.CATERPILLAR -> true
            else -> false
        }
    }
}

private fun artworkKeyForLevel(theme: ThemeConfig, level: Int?): String? = when (level) {
    null -> null
    GameEngine.WILD_CARD_LEVEL -> "special_wild"
    else -> theme.itemForLevel(level)?.artworkKey
}

@Composable
private fun SelectionBrackets(
    color: Color,
    pulse: Float
) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .padding(2.dp)
            .graphicsLayer {
                val s = 0.96f + 0.05f * pulse
                scaleX = s
                scaleY = s
            }
    ) {
        val w = size.width
        val h = size.height
        val len = size.minDimension * 0.28f
        val stroke = 5.5f
        val outline = CasualColors.DarkWoodOutline

        fun drawCorner(x: Float, y: Float, dx: Float, dy: Float) {
            drawLine(outline, Offset(x, y), Offset(x + dx, y), stroke + 3.2f, StrokeCap.Round)
            drawLine(outline, Offset(x, y), Offset(x, y + dy), stroke + 3.2f, StrokeCap.Round)
            drawLine(color, Offset(x, y), Offset(x + dx, y), stroke, StrokeCap.Round)
            drawLine(color, Offset(x, y), Offset(x, y + dy), stroke, StrokeCap.Round)
        }

        drawCorner(0f, 0f, len, len)
        drawCorner(w, 0f, -len, len)
        drawCorner(0f, h, len, -len)
        drawCorner(w, h, -len, -len)
    }
}

private fun DrawScope.drawFourPointStar(
    center: Offset,
    radius: Float,
    rotationDeg: Float,
    color: Color
) {
    val inner = radius * 0.36f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    rotate(degrees = rotationDeg, pivot = center) {
        drawPath(path, color = color)
    }
}

private fun cellIndexAt(position: Offset, cellSizePx: Float, boardSize: Int): Int? {
    if (cellSizePx <= 0f || boardSize <= 0) return null
    val col = (position.x / cellSizePx).toInt()
    val row = (position.y / cellSizePx).toInt()
    if (position.x < 0f || position.y < 0f || col !in 0 until boardSize || row !in 0 until boardSize) {
        return null
    }
    return GameEngine.indexOf(row, col, boardSize)
}

private fun cellCenterOffset(index: Int, cellSizePx: Float, boardSize: Int): Offset {
    val row = GameEngine.rowOf(index, boardSize)
    val col = GameEngine.colOf(index, boardSize)
    return Offset(
        x = (col + 0.5f) * cellSizePx,
        y = (row + 0.5f) * cellSizePx
    )
}
