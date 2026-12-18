package com.martin.blokudoku.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.martin.blokudoku.feature.game.vm.GameIntent
import com.martin.blokudoku.feature.game.vm.GameUiState
import com.martin.blokudoku.feature.game.vm.GameViewModelContract
import com.martin.blokudoku.feature.game.vm.TrayPieceUi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun GameScreen(viewModel: GameViewModelContract) {
    var state by remember { mutableStateOf(viewModel.currentState) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var selectedTrayIndex by remember { mutableStateOf<Int?>(null) }
    var boardBounds by remember { mutableStateOf<Rect?>(null) }
    var dragState by remember { mutableStateOf<ActiveDrag?>(null) }
    var dragLayerOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var boardCellPxState by remember { mutableFloatStateOf(32f) }
    var boardGapPxState by remember { mutableFloatStateOf(2f) }
    var boardCellDpState by remember { mutableStateOf(32.dp) }
    var boardGapDpState by remember { mutableStateOf(2.dp) }

    val clearEpochs = remember { mutableStateMapOf<Int, Int>() }
    var clearEpochCounter by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    DisposableEffect(viewModel) {
        val listener: (GameUiState) -> Unit = { updated ->
            val previous = state.boardCells
            val clearedIndices = previous.indices.filter { i -> previous[i] && !updated.boardCells[i] }
            if (clearedIndices.isNotEmpty()) {
                clearedIndices.forEach { idx ->
                    clearEpochCounter += 1
                    clearEpochs[idx] = clearEpochCounter
                    scope.launch {
                        delay(360)
                        clearEpochs.remove(idx)
                    }
                }
            }
            state = updated
        }
        viewModel.addStateListener(listener)
        onDispose { viewModel.removeStateListener(listener) }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { coordinates ->
                        dragLayerOriginInRoot = coordinates.boundsInRoot().topLeft
                    }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .statusBarsPadding()
                            .fillMaxWidth()
                            .background(Color(0xFF2F4F4F), RoundedCornerShape(0.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box {
                                IconButton(
                                    modifier = Modifier.testTag("overflow_menu_button"),
                                    onClick = { showOverflowMenu = true }
                                ) {
                                    Text("☰", color = Color.White)
                                }

                                DropdownMenu(
                                    expanded = showOverflowMenu,
                                    onDismissRequest = { showOverflowMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        modifier = Modifier.testTag("restart_button"),
                                        text = { Text("Restart") },
                                        onClick = {
                                            showOverflowMenu = false
                                            viewModel.onIntent(GameIntent.RestartTapped)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text("Score: ${state.score}", modifier = Modifier.testTag("score_text"))
                                Text("Best: ${state.bestScore}")
                                Text("Streak: ${state.streak}")
                            }
                        }

                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val boardGap = 2.dp
                        val boardCell = (maxWidth - boardGap * 8) / 9
                        val density = LocalDensity.current
                        val boardCellPx = with(density) { boardCell.toPx() }
                        val boardGapPx = with(density) { boardGap.toPx() }
                        boardCellPxState = boardCellPx
                        boardGapPxState = boardGapPx
                        boardCellDpState = boardCell
                        boardGapDpState = boardGap

                        val preview = computeDropPreview(
                            dragState = dragState,
                            boardBounds = boardBounds,
                            boardCells = state.boardCells,
                            boardCellPx = boardCellPx,
                            boardGapPx = boardGapPx
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .onGloballyPositioned { coordinates ->
                                    boardBounds = coordinates.boundsInRoot()
                                }
                        ) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .border(
                                        width = 2.dp,
                                        color = Color(0xFFB7BDB0),
                                        shape = RoundedCornerShape(0.dp)
                                    )
                                    .padding(2.dp)
                            ) {
                                BoardGrid(
                                    modifier = Modifier.fillMaxSize(),
                                    boardCells = state.boardCells,
                                    cellSize = boardCell,
                                    cellGap = boardGap,
                                    clearEpochs = clearEpochs,
                                    dropPreview = preview,
                                    onCellTapped = { row, col ->
                                        val trayIndex = selectedTrayIndex ?: return@BoardGrid
                                        viewModel.onIntent(GameIntent.DropRequested(trayIndex, row, col))
                                        selectedTrayIndex = null
                                    }
                                )
                            }
                        }
                        }

                        Text("Tray")
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val trayGap = 12.dp
                        val slotWidth = (maxWidth - trayGap * 2) / 3
                        val slotHeight = slotWidth * 0.88f

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(
                                space = trayGap,
                                alignment = Alignment.CenterHorizontally
                            )
                        ) {
                            val (trayCellSize, trayCellGap) = calculateUniformTraySizing(
                                slotWidth = slotWidth,
                                slotHeight = slotHeight
                            )

                            state.trayPieces.forEachIndexed { index, piece ->
                                val pieceIsPlaceable = piece?.let {
                                    canPlacePieceAnywhere(
                                        boardCells = state.boardCells,
                                        piece = it
                                    )
                                } ?: false

                                TrayPieceSlot(
                                    trayIndex = index,
                                    piece = piece,
                                    slotWidth = slotWidth,
                                    slotHeight = slotHeight,
                                    trayCellSize = trayCellSize,
                                    trayCellGap = trayCellGap,
                                    enabled = pieceIsPlaceable,
                                    selected = selectedTrayIndex == index && pieceIsPlaceable,
                                    onTapped = {
                                        if (piece != null && pieceIsPlaceable) {
                                            selectedTrayIndex = index
                                            viewModel.onIntent(GameIntent.DragStarted(index))
                                        }
                                    },
                                    onDragStart = { touchInRoot ->
                                        val pieceValue = piece ?: return@TrayPieceSlot
                                        if (!pieceIsPlaceable) {
                                            return@TrayPieceSlot
                                        }
                                        val (draggedWidthPx, draggedHeightPx) = pieceDimensionsPx(
                                            piece = pieceValue,
                                            cellPx = boardCellPxState,
                                            gapPx = boardGapPxState
                                        )
                                        val dragLiftPx = max(boardCellPxState * 1.2f, 24f)
                                        selectedTrayIndex = index
                                        viewModel.onIntent(GameIntent.DragStarted(index))
                                        dragState = ActiveDrag(
                                            trayIndex = index,
                                            piece = pieceValue,
                                            pieceTopLeft = Offset(
                                                touchInRoot.x - draggedWidthPx / 2f,
                                                touchInRoot.y - draggedHeightPx / 2f - dragLiftPx
                                            ),
                                            dragDelta = Offset.Zero
                                        )
                                    },
                                    onDrag = { delta ->
                                        val current = dragState ?: return@TrayPieceSlot
                                        dragState = current.copy(dragDelta = current.dragDelta + delta)
                                    },
                                    onDragEnd = {
                                        val preview = computeDropPreview(
                                            dragState = dragState,
                                            boardBounds = boardBounds,
                                            boardCells = state.boardCells,
                                            boardCellPx = boardCellPxState,
                                            boardGapPx = boardGapPxState,
                                            clampToBoard = false
                                        )
                                        if (preview != null) {
                                            viewModel.onIntent(
                                                GameIntent.DropRequested(
                                                    preview.trayIndex,
                                                    preview.anchorRow,
                                                    preview.anchorCol
                                                )
                                            )
                                            selectedTrayIndex = null
                                        }
                                        dragState = null
                                    },
                                    onDragCancel = { dragState = null }
                                )
                            }
                        }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                val currentDrag = dragState
                if (currentDrag != null) {
                    val floatingTopLeft = currentDrag.pieceTopLeft + currentDrag.dragDelta
                    val floatingTopLeftInLayer = floatingTopLeft - dragLayerOriginInRoot
                    TrayPieceObject(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    floatingTopLeftInLayer.x.roundToInt(),
                                    floatingTopLeftInLayer.y.roundToInt()
                                )
                            }
                            .testTag("dragging_piece"),
                        piece = currentDrag.piece,
                        highlighted = true,
                        cellSize = boardCellDpState,
                        gap = boardGapDpState
                    )
                }
            }

            if (state.showGameOverDialog) {
                AlertDialog(
                    onDismissRequest = {},
                    title = { Text("Game Over") },
                    text = { Text("Final score: ${state.score}") },
                    confirmButton = {
                        Button(onClick = { viewModel.onIntent(GameIntent.RestartTapped) }) {
                            Text("Play Again")
                        }
                    }
                )
            }
        }
    }
}

private data class ActiveDrag(
    val trayIndex: Int,
    val piece: TrayPieceUi,
    val pieceTopLeft: Offset,
    val dragDelta: Offset
)

private data class DropPreview(
    val trayIndex: Int,
    val anchorRow: Int,
    val anchorCol: Int,
    val inBoundsCells: Set<Int>,
    val clearCandidateCells: Set<Int>,
    val valid: Boolean
)

private fun calculateUniformTraySizing(
    slotWidth: Dp,
    slotHeight: Dp
): Pair<Dp, Dp> {
    // Keep tray chunk size stable across turns by sizing against a fixed footprint.
    val maxCols = 5
    val maxRows = 5

    val gap = (slotWidth * 0.04f).coerceIn(1.dp, 4.dp)
    val horizontalPadding = slotWidth * 0.12f
    val verticalPadding = slotHeight * 0.14f
    val contentWidth = (slotWidth - horizontalPadding * 2).coerceAtLeast(12.dp)
    val contentHeight = (slotHeight - verticalPadding * 2).coerceAtLeast(12.dp)

    val cellFromWidth = (contentWidth - gap * (maxCols - 1)) / maxCols
    val cellFromHeight = (contentHeight - gap * (maxRows - 1)) / maxRows
    val cell = min(cellFromWidth.value, cellFromHeight.value).dp.coerceAtLeast(8.dp)

    return cell to gap
}

private fun pieceDimensionsPx(piece: TrayPieceUi, cellPx: Float, gapPx: Float): Pair<Float, Float> {
    val maxRow = piece.offsets.maxOfOrNull { it.row } ?: 0
    val maxCol = piece.offsets.maxOfOrNull { it.col } ?: 0
    val width = cellPx * (maxCol + 1) + gapPx * maxCol
    val height = cellPx * (maxRow + 1) + gapPx * maxRow
    return width to height
}

private fun computeDropPreview(
    dragState: ActiveDrag?,
    boardBounds: Rect?,
    boardCells: List<Boolean>,
    boardCellPx: Float,
    boardGapPx: Float,
    clampToBoard: Boolean = true
): DropPreview? {
    val drag = dragState ?: return null
    val bounds = boardBounds ?: return null

    val stepX = boardCellPx + boardGapPx
    val stepY = boardCellPx + boardGapPx
    val finalTopLeft = drag.pieceTopLeft + drag.dragDelta
    var col = ((finalTopLeft.x - bounds.left) / stepX).roundToInt()
    var row = ((finalTopLeft.y - bounds.top) / stepY).roundToInt()

    if (clampToBoard) {
        col = col.coerceIn(-2, 10)
        row = row.coerceIn(-2, 10)
    }

    var valid = true
    val inBounds = mutableSetOf<Int>()
    drag.piece.offsets.forEach { offset ->
        val r = row + offset.row
        val c = col + offset.col
        if (r !in 0..8 || c !in 0..8) {
            valid = false
            return@forEach
        }
        val idx = r * 9 + c
        inBounds.add(idx)
        if (boardCells.getOrNull(idx) == true) {
            valid = false
        }
    }

    val clearCandidateCells = if (valid) {
        computeClearCandidateCells(
            boardCells = boardCells,
            newlyOccupied = inBounds
        )
    } else {
        emptySet()
    }

    return DropPreview(
        trayIndex = drag.trayIndex,
        anchorRow = row,
        anchorCol = col,
        inBoundsCells = inBounds,
        clearCandidateCells = clearCandidateCells,
        valid = valid
    )
}

private fun computeClearCandidateCells(boardCells: List<Boolean>, newlyOccupied: Set<Int>): Set<Int> {
    val occupied = BooleanArray(81) { index -> boardCells.getOrElse(index) { false } }
    newlyOccupied.forEach { occupied[it] = true }

    val toClear = mutableSetOf<Int>()

    for (row in 0 until 9) {
        val isFull = (0 until 9).all { col -> occupied[row * 9 + col] }
        if (isFull) {
            for (col in 0 until 9) {
                toClear.add(row * 9 + col)
            }
        }
    }

    for (col in 0 until 9) {
        val isFull = (0 until 9).all { row -> occupied[row * 9 + col] }
        if (isFull) {
            for (row in 0 until 9) {
                toClear.add(row * 9 + col)
            }
        }
    }

    for (blockRow in 0 until 3) {
        for (blockCol in 0 until 3) {
            var full = true
            for (dr in 0 until 3) {
                for (dc in 0 until 3) {
                    val row = blockRow * 3 + dr
                    val col = blockCol * 3 + dc
                    if (!occupied[row * 9 + col]) {
                        full = false
                    }
                }
            }
            if (full) {
                for (dr in 0 until 3) {
                    for (dc in 0 until 3) {
                        val row = blockRow * 3 + dr
                        val col = blockCol * 3 + dc
                        toClear.add(row * 9 + col)
                    }
                }
            }
        }
    }

    return toClear
}

private fun canPlacePieceAnywhere(boardCells: List<Boolean>, piece: TrayPieceUi): Boolean {
    for (anchorRow in 0 until 9) {
        for (anchorCol in 0 until 9) {
            val valid = piece.offsets.all { offset ->
                val row = anchorRow + offset.row
                val col = anchorCol + offset.col
                if (row !in 0..8 || col !in 0..8) {
                    return@all false
                }
                val idx = row * 9 + col
                boardCells.getOrElse(idx) { true }.not()
            }
            if (valid) {
                return true
            }
        }
    }
    return false
}

@Composable
private fun TrayPieceSlot(
    trayIndex: Int,
    piece: TrayPieceUi?,
    slotWidth: Dp,
    slotHeight: Dp,
    trayCellSize: Dp,
    trayCellGap: Dp,
    enabled: Boolean,
    selected: Boolean,
    onTapped: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    val slotColor = when {
        !enabled -> Color(0xFFE7E5E0)
        selected -> Color(0xFFD6E5FF)
        else -> Color(0xFFF5F1E8)
    }
    var slotTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .size(width = slotWidth, height = slotHeight)
            .background(slotColor, RoundedCornerShape(12.dp))
            .testTag("tray_button_$trayIndex")
            .onGloballyPositioned { coordinates ->
                slotTopLeftInRoot = coordinates.boundsInRoot().topLeft
            }
            .clickable(enabled = piece != null && enabled) { onTapped() }
            .pointerInput(piece?.id ?: "empty", enabled) {
                detectDragGestures(
                    onDragStart = { touchOffset ->
                        if (piece != null && enabled) {
                            onDragStart(slotTopLeftInRoot + touchOffset)
                        }
                    },
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragCancel,
                    onDrag = { change, dragAmount ->
                        if (piece != null && enabled) {
                            change.consume()
                            onDrag(dragAmount)
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        if (piece == null) {
            Text("Used")
        } else {
            TrayPieceObject(
                modifier = Modifier,
                piece = piece,
                highlighted = selected,
                enabled = enabled,
                cellSize = trayCellSize,
                gap = trayCellGap
            )
        }
    }
}

@Composable
private fun TrayPieceObject(
    modifier: Modifier,
    piece: TrayPieceUi,
    highlighted: Boolean,
    enabled: Boolean = true,
    cellSize: Dp = 18.dp,
    gap: Dp = 2.dp
) {
    val maxRow = piece.offsets.maxOfOrNull { it.row } ?: 0
    val maxCol = piece.offsets.maxOfOrNull { it.col } ?: 0
    val width = cellSize * (maxCol + 1) + gap * maxCol
    val height = cellSize * (maxRow + 1) + gap * maxRow
    val blockColor = when {
        !enabled -> Color(0xFFB7B7B7)
        highlighted -> Color(0xFF275DA8)
        else -> Color(0xFF3A7BD5)
    }

    Box(modifier = modifier.size(width = width, height = height)) {
        piece.offsets.forEach { offset ->
            Box(
                modifier = Modifier
                    .offset(
                        x = (cellSize + gap) * offset.col,
                        y = (cellSize + gap) * offset.row
                    )
                    .size(cellSize)
                    .background(blockColor, RoundedCornerShape(4.dp))
            )
        }
    }
}

@Composable
private fun BoardGrid(
    modifier: Modifier,
    boardCells: List<Boolean>,
    cellSize: Dp,
    cellGap: Dp,
    clearEpochs: Map<Int, Int>,
    dropPreview: DropPreview?,
    onCellTapped: (row: Int, col: Int) -> Unit
) {
    Column(
        modifier = modifier.background(Color(0xFFD9DDD3)),
        verticalArrangement = Arrangement.spacedBy(cellGap)
    ) {
        for (row in 0 until 9) {
            Row(horizontalArrangement = Arrangement.spacedBy(cellGap)) {
                for (col in 0 until 9) {
                    val index = row * 9 + col
                    val filled = boardCells.getOrElse(index) { false }
                    val clearEpoch = clearEpochs[index]
                    val previewHit = dropPreview?.inBoundsCells?.contains(index) == true
                    val clearCandidateHit = dropPreview?.clearCandidateCells?.contains(index) == true

                    BoardCell(
                        index = index,
                        filled = filled,
                        clearEpoch = clearEpoch,
                        previewHit = previewHit,
                        clearCandidateHit = clearCandidateHit,
                        previewValid = dropPreview?.valid == true,
                        cellSize = cellSize,
                        onTapped = { onCellTapped(row, col) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BoardCell(
    index: Int,
    filled: Boolean,
    clearEpoch: Int?,
    previewHit: Boolean,
    clearCandidateHit: Boolean,
    previewValid: Boolean,
    cellSize: Dp,
    onTapped: () -> Unit
) {
    val clearProgress = remember(clearEpoch) { Animatable(0f) }
    LaunchedEffect(clearEpoch) {
        if (clearEpoch != null) {
            clearProgress.snapTo(0f)
            clearProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            )
        }
    }

    val baseColor = when {
        clearCandidateHit -> Color(0xFFFFD166)
        previewHit && previewValid -> Color(0xFF7EDC8A)
        previewHit && !previewValid -> Color(0xFFE78888)
        filled -> Color(0xFF2F4F4F)
        ((index / 9) / 3 * 3 + ((index % 9) / 3)) % 2 == 0 -> Color(0xFFE6ECDD)
        else -> Color(0xFFFBF9F4)
    }

    val animatedColor = if (clearEpoch != null) {
        lerp(Color(0xFFF6C26B), Color(0xFFECE7DC), clearProgress.value)
    } else {
        baseColor
    }

    val zoom = if (clearEpoch != null) {
        val p = clearProgress.value
        if (p <= 0.45f) 1f + p * 0.35f else 1.1575f - (p - 0.45f) * 0.35f
    } else {
        1f
    }

    val alpha = if (clearEpoch != null) {
        val p = clearProgress.value
        if (p < 0.65f) 1f else 1f - ((p - 0.65f) / 0.35f)
    } else {
        1f
    }

    Box(
        modifier = Modifier
            .testTag("board_cell_${index / 9}_${index % 9}")
            .size(cellSize)
            .scale(zoom)
            .alpha(alpha.coerceIn(0f, 1f))
            .background(animatedColor, RoundedCornerShape(4.dp))
            .clickable { onTapped() }
    )
}
