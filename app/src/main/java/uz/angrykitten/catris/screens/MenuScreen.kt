package uz.angrykitten.catris.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.angrykitten.catris.model.TetrominoType
import uz.angrykitten.catris.ui.theme.NeonCyan
import uz.angrykitten.catris.ui.theme.NeonPurple
import uz.angrykitten.catris.ui.theme.OrbitronFamily
import uz.angrykitten.catris.ui.theme.OutfitFamily

@Composable
fun MenuScreen(
    highScore: Int,
    onStartGame: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHowToPlay: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenFaq: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "menu_anim")

    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue  = 1f,
        animationSpec = infiniteRepeatable(
            animation  = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val hue by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue  = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing)
        ),
        label = "hue_shift"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .safeDrawingPadding()
    ) {
        // Decorative blurred orbs
        Box(
            modifier = Modifier
                .size(260.dp)
                .align(Alignment.TopEnd)
                .graphicsLayer { translationX = 80f; translationY = -40f }
                .blur(90.dp)
                .background(NeonPurple.copy(alpha = 0.25f), shape = androidx.compose.foundation.shape.CircleShape)
        )
        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.BottomStart)
                .graphicsLayer { translationX = -60f; translationY = 60f }
                .blur(80.dp)
                .background(NeonCyan.copy(alpha = 0.20f), shape = androidx.compose.foundation.shape.CircleShape)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            verticalArrangement   = Arrangement.Center,
            horizontalAlignment   = Alignment.CenterHorizontally
        ) {
            // ── Mini tetromino decoration row ──────────────────────────────
            MiniTetrominoRow()

            Spacer(modifier = Modifier.height(24.dp))

            // ── Title ──────────────────────────────────────────────────────
            Text(
                text  = "CATRIS",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily  = OrbitronFamily,
                    fontSize    = 64.sp,
                    fontWeight  = FontWeight.ExtraBold,
                    letterSpacing = 6.sp
                ),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.graphicsLayer { scaleX = pulse; scaleY = pulse },
                textAlign = TextAlign.Center
            )

            Text(
                text  = "Block Puzzle",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 4.sp
            )

            Spacer(modifier = Modifier.height(30.dp))

            // ── High score card ────────────────────────────────────────────
            if (highScore > 0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 32.dp, vertical = 10.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text  = "BEST",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 3.sp
                        )
                        Text(
                            text  = "%,d".format(highScore),
                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 26.sp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // ── Start button ───────────────────────────────────────────────
            Button(
                onClick = onStartGame,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape  = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor   = MaterialTheme.colorScheme.onPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation  = 8.dp,
                    pressedElevation  = 2.dp
                )
            ) {
                Text(
                    text      = "START GAME",
                    fontFamily = OrbitronFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 18.sp,
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Sub-menu Grid ──────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MenuGridButton(
                    label = "HOW TO PLAY",
                    onClick = onOpenHowToPlay,
                    modifier = Modifier.weight(1f)
                )
                MenuGridButton(
                    label = "STATS",
                    onClick = onOpenStatistics,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MenuGridButton(
                    label = "ACHIEVED",
                    onClick = onOpenAchievements,
                    modifier = Modifier.weight(1f)
                )
                MenuGridButton(
                    label = "SETTINGS",
                    onClick = onOpenSettings,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── FAQ Link ──
            Text(
                text = "FAQ & Info",
                fontFamily = OutfitFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onOpenFaq() }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun MenuGridButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.2.dp, MaterialTheme.colorScheme.outline
        )
    ) {
        Text(
            text = label,
            fontFamily = OrbitronFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center
        )
    }
}

/** A small decorative strip of coloured tetromino squares. */
@Composable
private fun MiniTetrominoRow() {
    val colors = TetrominoType.values().map { it.color }
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(bottom = 8.dp)
    ) {
        colors.forEachIndexed { i, color ->
            Box(
                modifier = Modifier
                    .size(if (i % 2 == 0) 14.dp else 10.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
            )
        }
    }
}
