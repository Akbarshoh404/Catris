package uz.angrykitten.catris.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.angrykitten.catris.model.BOARD_HEIGHT
import uz.angrykitten.catris.model.BOARD_WIDTH
import uz.angrykitten.catris.model.GameState
import uz.angrykitten.catris.model.GameStatus
import uz.angrykitten.catris.model.Tetromino
import uz.angrykitten.catris.model.TetrominoType
import uz.angrykitten.catris.model.TetrisEngine
import uz.angrykitten.catris.ui.theme.DarkBackground
import uz.angrykitten.catris.ui.theme.NeonCyan
import uz.angrykitten.catris.ui.theme.OrbitronFamily
import uz.angrykitten.catris.ui.theme.OutfitFamily
import androidx.activity.compose.BackHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.safeDrawingPadding

@Composable
fun GameScreen(
    gameState:      GameState,
    showGhostPiece: Boolean,
    ghostY:         Int,
    highScore:      Int,
    recentAchievementUnlock: kotlinx.coroutines.flow.StateFlow<uz.angrykitten.catris.model.Achievement?>,
    onMoveLeft:     () -> Unit,
    onMoveRight:    () -> Unit,
    onRotate:       () -> Unit,
    onMoveDown:     () -> Unit,
    onHardDrop:     () -> Unit,
    onPause:        () -> Unit,
    onRestart:      () -> Unit,
    onBackToMenu:   () -> Unit
) {
    var showExitConfirm by remember { mutableStateOf(false) }
    var wasPlayingBeforeBack by remember { mutableStateOf(false) }
    val recentUnlock by recentAchievementUnlock.collectAsStateWithLifecycle(initialValue = null)

    BackHandler(enabled = true) {
        if (gameState.status == GameStatus.PLAYING) {
            wasPlayingBeforeBack = true
            onPause()
            showExitConfirm = true
        } else if (gameState.status == GameStatus.PAUSED) {
            wasPlayingBeforeBack = false
            showExitConfirm = true
        } else {
            onBackToMenu()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ── Top bar ──────────────────────────────────────────────────
            TopBar(
                score      = gameState.score,
                level      = gameState.level,
                lines      = gameState.lines,
                highScore  = highScore,
                isPaused   = gameState.status == GameStatus.PAUSED,
                onPause    = onPause
            )

            Spacer(modifier = Modifier.height(6.dp))

            // ── Board + side panel ────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Main board
                TetrisBoard(
                    gameState      = gameState,
                    showGhostPiece = showGhostPiece,
                    ghostY         = ghostY,
                    modifier       = Modifier.weight(1f).fillMaxHeight()
                )

                // Side panel: next piece + stats
                SidePanel(
                    nextPiece = gameState.nextPiece,
                    modifier  = Modifier.width(80.dp).fillMaxHeight()
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ── On-screen controls ────────────────────────────────────────
            ControlPad(
                onMoveLeft  = onMoveLeft,
                onMoveRight = onMoveRight,
                onRotate    = onRotate,
                onMoveDown  = onMoveDown,
                onHardDrop  = onHardDrop
            )
        }

        // ── Pause overlay ────────────────────────────────────────────────
        AnimatedVisibility(
            visible = gameState.status == GameStatus.PAUSED && !showExitConfirm,
            enter = fadeIn(tween(200)) + scaleIn(tween(200)),
            exit  = fadeOut(tween(150)) + scaleOut(tween(150))
        ) {
            GameOverlay(title = "PAUSED") {
                OverlayButton("RESUME", onPause)
                Spacer(Modifier.height(12.dp))
                OverlayButton("RESTART", onRestart, outlined = true)
                Spacer(Modifier.height(8.dp))
                OverlayButton("MENU", {
                    wasPlayingBeforeBack = false
                    showExitConfirm = true
                }, outlined = true)
            }
        }

        // ── Game over overlay ────────────────────────────────────────────
        AnimatedVisibility(
            visible = gameState.status == GameStatus.GAME_OVER,
            enter = fadeIn(tween(400)) + scaleIn(tween(400)),
            exit  = fadeOut(tween(150))
        ) {
            GameOverlay(title = "GAME OVER") {
                Text(
                    text  = "Score  %,d".format(gameState.score),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = OrbitronFamily
                )
                Spacer(Modifier.height(20.dp))
                OverlayButton("PLAY AGAIN", onRestart)
                Spacer(Modifier.height(12.dp))
                OverlayButton("MENU", onBackToMenu, outlined = true)
            }
        }

        // ── Exit Confirmation overlay ────────────────────────────────────
        AnimatedVisibility(
            visible = showExitConfirm,
            enter = fadeIn(tween(200)) + scaleIn(tween(200)),
            exit  = fadeOut(tween(150)) + scaleOut(tween(150))
        ) {
            GameOverlay(title = "EXIT GAME?") {
                Text(
                    text  = "Are you sure you want to quit? Your current game progress will be lost.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
                OverlayButton("YES, EXIT", {
                    showExitConfirm = false
                    onBackToMenu()
                })
                Spacer(Modifier.height(12.dp))
                OverlayButton("CANCEL", {
                    showExitConfirm = false
                    if (wasPlayingBeforeBack) {
                        onPause() // resume the game
                        wasPlayingBeforeBack = false
                    }
                }, outlined = true)
            }
        }

        // ── Achievement Unlock Toast ──
        AnimatedVisibility(
            visible = recentUnlock != null,
            enter = fadeIn(tween(300)) + scaleIn(tween(300)),
            exit = fadeOut(tween(300)) + scaleOut(tween(300)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .safeDrawingPadding()
                .padding(top = 16.dp)
        ) {
            recentUnlock?.let { ach ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🏆", fontSize = 24.sp)
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "ACHIEVEMENT UNLOCKED!",
                                fontFamily = OrbitronFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = ach.title,
                                fontFamily = OrbitronFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = ach.description,
                                fontFamily = OutfitFamily,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Board ─────────────────────────────────────────────────────────────────

@Composable
private fun TetrisBoard(
    gameState:      GameState,
    showGhostPiece: Boolean,
    ghostY:         Int,
    modifier:       Modifier = Modifier
) {
    val borderColor  = MaterialTheme.colorScheme.outline
    val bgColor      = MaterialTheme.colorScheme.surface
    val ghostAlpha   = 0.22f

    Box(
        modifier = modifier
            .aspectRatio(BOARD_WIDTH.toFloat() / BOARD_HEIGHT.toFloat())
            .clip(RoundedCornerShape(12.dp))
            .border(1.5.dp, borderColor, RoundedCornerShape(12.dp))
            .background(bgColor)
            .drawWithCache {
                val cellW = size.width  / BOARD_WIDTH
                val cellH = size.height / BOARD_HEIGHT
                val gap   = 1.5f
                val radius = CornerRadius(4f)

                // Pre-compute ghost cells
                val ghostCells = if (showGhostPiece && gameState.currentPiece != null) {
                    TetrisEngine.getCells(
                        gameState.currentPiece.copy(y = ghostY)
                    ).toSet()
                } else emptySet()

                // Pre-compute current piece cells
                val pieceCells: Map<Pair<Int, Int>, TetrominoType> = if (gameState.currentPiece != null) {
                    TetrisEngine.getCells(gameState.currentPiece).associateWith { gameState.currentPiece.type }
                } else emptyMap()

                onDrawBehind {
                    // Grid lines
                    for (r in 0..BOARD_HEIGHT) {
                        drawLine(
                            color       = Color.White.copy(alpha = 0.04f),
                            start       = Offset(0f, r * cellH),
                            end         = Offset(size.width, r * cellH),
                            strokeWidth = 1f
                        )
                    }
                    for (c in 0..BOARD_WIDTH) {
                        drawLine(
                            color       = Color.White.copy(alpha = 0.04f),
                            start       = Offset(c * cellW, 0f),
                            end         = Offset(c * cellW, size.height),
                            strokeWidth = 1f
                        )
                    }

                    // Locked board cells
                    for (r in 0 until BOARD_HEIGHT) {
                        for (c in 0 until BOARD_WIDTH) {
                            val type = gameState.board[r][c] ?: continue
                            val left = c * cellW + gap
                            val top  = r * cellH + gap
                            val w    = cellW - gap * 2
                            val h    = cellH - gap * 2
                            drawRoundRect(
                                brush       = Brush.linearGradient(
                                    listOf(type.color, type.darkColor),
                                    start = Offset(left, top),
                                    end   = Offset(left + w, top + h)
                                ),
                                topLeft     = Offset(left, top),
                                size        = Size(w, h),
                                cornerRadius = radius
                            )
                            // Highlight gloss
                            drawRoundRect(
                                color       = Color.White.copy(alpha = 0.18f),
                                topLeft     = Offset(left, top),
                                size        = Size(w, h * 0.45f),
                                cornerRadius = radius
                            )
                        }
                    }

                    // Ghost piece
                    ghostCells.forEach { (r, c) ->
                        if (r in 0 until BOARD_HEIGHT && c in 0 until BOARD_WIDTH) {
                            val type = gameState.currentPiece?.type ?: return@forEach
                            val left = c * cellW + gap
                            val top  = r * cellH + gap
                            val w    = cellW - gap * 2
                            val h    = cellH - gap * 2
                            drawRoundRect(
                                color       = type.color.copy(alpha = ghostAlpha),
                                topLeft     = Offset(left, top),
                                size        = Size(w, h),
                                cornerRadius = radius
                            )
                            drawRoundRect(
                                color       = type.color.copy(alpha = ghostAlpha + 0.1f),
                                topLeft     = Offset(left, top),
                                size        = Size(w, 2f),
                                cornerRadius = radius
                            )
                        }
                    }

                    // Active piece
                    pieceCells.forEach { (pos, type) ->
                        val (r, c) = pos
                        if (r in 0 until BOARD_HEIGHT && c in 0 until BOARD_WIDTH) {
                            val left = c * cellW + gap
                            val top  = r * cellH + gap
                            val w    = cellW - gap * 2
                            val h    = cellH - gap * 2
                            drawRoundRect(
                                brush       = Brush.linearGradient(
                                    listOf(type.color, type.darkColor),
                                    start = Offset(left, top),
                                    end   = Offset(left + w, top + h)
                                ),
                                topLeft     = Offset(left, top),
                                size        = Size(w, h),
                                cornerRadius = radius
                            )
                            drawRoundRect(
                                color       = Color.White.copy(alpha = 0.28f),
                                topLeft     = Offset(left, top),
                                size        = Size(w, h * 0.40f),
                                cornerRadius = radius
                            )
                        }
                    }
                }
            }
    )
}

// ── Top bar ───────────────────────────────────────────────────────────────

@Composable
private fun TopBar(
    score:     Int,
    level:     Int,
    lines:     Int,
    highScore: Int,
    isPaused:  Boolean,
    onPause:   () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        StatChip(label = "SCORE", value = "%,d".format(score))
        StatChip(label = "LEVEL", value = "$level")
        StatChip(label = "LINES", value = "$lines")

        // Pause button
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable(onClick = onPause),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text  = if (isPaused) "▶" else "⏸",
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StatChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text  = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 1.5.sp
        )
        Text(
            text  = value,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
            color = MaterialTheme.colorScheme.primary,
            fontFamily = OrbitronFamily,
            fontWeight = FontWeight.Bold
        )
    }
}

// ── Side panel ────────────────────────────────────────────────────────────

@Composable
private fun SidePanel(nextPiece: Tetromino?, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text  = "NEXT",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 1.5.sp
        )
        Spacer(Modifier.height(6.dp))
        NextPiecePreview(nextPiece)
    }
}

@Composable
private fun NextPiecePreview(piece: Tetromino?) {
    val size = 68.dp
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
            .drawWithCache {
                val cells = if (piece != null) TetrisEngine.getCells(piece) else emptyList()
                val minR  = cells.minOfOrNull { it.first }  ?: 0
                val minC  = cells.minOfOrNull { it.second } ?: 0
                val maxR  = cells.maxOfOrNull { it.first }  ?: 3
                val maxC  = cells.maxOfOrNull { it.second } ?: 3
                val rows  = (maxR - minR + 1).coerceAtLeast(2)
                val cols  = (maxC - minC + 1).coerceAtLeast(2)
                val cellSz = minOf(size.toPx() / (cols + 1f), size.toPx() / (rows + 1f))
                val gap   = 1f
                val r     = CornerRadius(3f)
                val offsetX = (size.toPx() - cols * cellSz) / 2f
                val offsetY = (size.toPx() - rows * cellSz) / 2f

                onDrawBehind {
                    cells.forEach { (row, col) ->
                        val left = offsetX + (col - minC) * cellSz + gap
                        val top  = offsetY + (row - minR) * cellSz + gap
                        val w    = cellSz - gap * 2
                        val h    = cellSz - gap * 2
                        piece?.type?.let { type ->
                            drawRoundRect(
                                brush = Brush.linearGradient(
                                    listOf(type.color, type.darkColor),
                                    start = Offset(left, top),
                                    end   = Offset(left + w, top + h)
                                ),
                                topLeft = Offset(left, top),
                                size    = Size(w, h),
                                cornerRadius = r
                            )
                            drawRoundRect(
                                color   = Color.White.copy(alpha = 0.2f),
                                topLeft = Offset(left, top),
                                size    = Size(w, h * 0.4f),
                                cornerRadius = r
                            )
                        }
                    }
                }
            }
    )
}

// ── Control pad ───────────────────────────────────────────────────────────

@Composable
private fun ControlPad(
    onMoveLeft:  () -> Unit,
    onMoveRight: () -> Unit,
    onRotate:    () -> Unit,
    onMoveDown:  () -> Unit,
    onHardDrop:  () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Top row: Rotate + Hard drop
        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment     = Alignment.CenterVertically
        ) {
            GameButton(
                label     = "↑ ROTATE",
                size      = 56.dp,
                onClick   = onRotate,
                primary   = true
            )
            GameButton(
                label     = "⬇ DROP",
                size      = 56.dp,
                onClick   = onHardDrop,
                primary   = false
            )
        }

        // Bottom row: Left, Down, Right
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment     = Alignment.CenterVertically
        ) {
            GameIconButton(
                icon      = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                onClick   = onMoveLeft,
                size      = 60.dp
            )
            GameIconButton(
                icon      = Icons.Default.KeyboardArrowDown,
                onClick   = onMoveDown,
                size      = 52.dp
            )
            GameIconButton(
                icon      = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                onClick   = onMoveRight,
                size      = 60.dp
            )
        }
    }
}

@Composable
private fun GameButton(
    label:   String,
    size:    Dp,
    onClick: () -> Unit,
    primary: Boolean
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = tween(80),
        label = "btn_scale"
    )
    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (primary) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .border(
                1.5.dp,
                if (primary) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                else MaterialTheme.colorScheme.outline,
                RoundedCornerShape(14.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication        = null,
                onClick           = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text      = label,
            fontSize  = 10.sp,
            fontFamily = OutfitFamily,
            fontWeight = FontWeight.Bold,
            color     = if (primary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun GameIconButton(
    icon:    androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    size:    Dp
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue   = if (pressed) 0.88f else 1f,
        animationSpec = tween(80),
        label         = "icon_btn_scale"
    )
    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication        = null,
                onClick           = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector        = icon,
            contentDescription = null,
            tint               = MaterialTheme.colorScheme.onSurface,
            modifier           = Modifier.size(28.dp)
        )
    }
}

// ── Overlays ──────────────────────────────────────────────────────────────

@Composable
private fun GameOverlay(
    title:   String,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.75f))
            .clickable(enabled = false) { },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier            = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
                .padding(horizontal = 40.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text      = title,
                style     = MaterialTheme.typography.displayMedium.copy(fontSize = 28.sp),
                color     = MaterialTheme.colorScheme.primary,
                fontFamily = OrbitronFamily
            )
            Spacer(Modifier.height(24.dp))
            content()
        }
    }
}

@Composable
private fun OverlayButton(label: String, onClick: () -> Unit, outlined: Boolean = false) {
    if (outlined) {
        OutlinedButton(
            onClick  = onClick,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape    = RoundedCornerShape(12.dp)
        ) {
            Text(label, fontFamily = OrbitronFamily, fontSize = 13.sp, letterSpacing = 1.sp)
        }
    } else {
        Button(
            onClick  = onClick,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape    = RoundedCornerShape(12.dp)
        ) {
            Text(label, fontFamily = OrbitronFamily, fontSize = 13.sp, letterSpacing = 1.sp)
        }
    }
}
