package uz.angrykitten.catris.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.angrykitten.catris.ui.theme.OrbitronFamily
import uz.angrykitten.catris.ui.theme.OutfitFamily

@Composable
fun HowToPlayScreen(onBack: () -> Unit) {
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            Spacer(Modifier.height(16.dp))

            // ── Header ─────────────────────────────────────────────────────
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector        = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint               = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text      = "HOW TO PLAY",
                    style     = MaterialTheme.typography.titleLarge,
                    fontFamily = OrbitronFamily,
                    color     = MaterialTheme.colorScheme.onBackground,
                    modifier  = Modifier.padding(start = 8.dp)
                )
            }

            Spacer(Modifier.height(20.dp))

            // ── Scrolling Guide Content ────────────────────────────────────
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Section 1: Objective
                GuideCard(
                    title = "THE OBJECTIVE",
                    content = "Fit falling block shapes (Tetrominos) together to form complete horizontal rows. When a row is filled, it clears and you earn points! The game ends if the blocks reach the top."
                )

                // Section 2: Controls
                GuideCard(title = "GAME CONTROLS") {
                    ControlItem(symbol = "◀", label = "Move Left", desc = "Shifts the block one column to the left.")
                    ControlItem(symbol = "▶", label = "Move Right", desc = "Shifts the block one column to the right.")
                    ControlItem(symbol = "↑", label = "Rotate", desc = "Rotates the tetromino clockwise to fit into gaps.")
                    ControlItem(symbol = "⬇", label = "Soft Drop", desc = "Moves the tetromino down faster.")
                    ControlItem(symbol = "DROP", label = "Hard Drop", desc = "Drops the block instantly and locks it in place.")
                }

                // Section 3: Leveling
                GuideCard(
                    title = "LEVELS & GRAVITY",
                    content = "Every 10 lines you clear will cause you to Level Up! With each level, gravity increases and blocks fall faster. Adapt to the speed to survive."
                )

                // Section 4: Scoring
                GuideCard(
                    title = "SCORING SYSTEM",
                    content = "Clear multiple lines simultaneously for score multipliers:\n" +
                            "• 1 Line: 40 × Level\n" +
                            "• 2 Lines: 100 × Level\n" +
                            "• 3 Lines: 300 × Level\n" +
                            "• 4 Lines (Catris!): 1200 × Level"
                )

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun GuideCard(
    title: String,
    content: String? = null,
    children: @Composable (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .padding(18.dp)
    ) {
        Text(
            text = title,
            fontFamily = OrbitronFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 1.sp
        )
        Spacer(Modifier.height(10.dp))
        if (content != null) {
            Text(
                text = content,
                fontFamily = OutfitFamily,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        children?.invoke()
    }
}

@Composable
private fun ControlItem(symbol: String, label: String, desc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(width = 54.dp, height = 30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.background)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = symbol,
                fontFamily = OrbitronFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontFamily = OutfitFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = desc,
                fontFamily = OutfitFamily,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
