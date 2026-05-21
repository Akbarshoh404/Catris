package uz.angrykitten.catris.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.angrykitten.catris.ui.theme.NeonCyan
import uz.angrykitten.catris.ui.theme.OrbitronFamily
import uz.angrykitten.catris.ui.theme.OutfitFamily

@Composable
fun SettingsScreen(
    isDarkTheme:       Boolean,
    showGhostPiece:    Boolean,
    soundEnabled:      Boolean,
    vibrationEnabled:  Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    onGhostPieceChange:(Boolean) -> Unit,
    onSoundChange:     (Boolean) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    onBack:            () -> Unit
) {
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
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
        ) {
            Spacer(Modifier.height(48.dp))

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
                    text      = "SETTINGS",
                    style     = MaterialTheme.typography.titleLarge,
                    fontFamily = OrbitronFamily,
                    color     = MaterialTheme.colorScheme.onBackground,
                    modifier  = Modifier.padding(start = 8.dp)
                )
            }

            Spacer(Modifier.height(32.dp))

            // ── Settings card ──────────────────────────────────────────────
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                SettingsRow(
                    icon    = if (isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                    label   = "Dark Theme",
                    desc    = if (isDarkTheme) "Dark neon mode active" else "Light mode active",
                    checked = isDarkTheme,
                    onCheckedChange = onDarkThemeChange
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color    = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                )

                SettingsRow(
                    icon    = if (showGhostPiece) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    label   = "Ghost Piece",
                    desc    = if (showGhostPiece) "Landing preview shown" else "Landing preview hidden",
                    checked = showGhostPiece,
                    onCheckedChange = onGhostPieceChange
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color    = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                )

                SettingsRow(
                    icon    = if (soundEnabled) Icons.Default.MusicNote else Icons.Default.MusicOff,
                    label   = "Sound Effects",
                    desc    = if (soundEnabled) "Sounds on" else "Sounds off",
                    checked = soundEnabled,
                    onCheckedChange = onSoundChange
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color    = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                )

                SettingsRow(
                    icon    = Icons.Default.Vibration,
                    label   = "Haptic Vibration",
                    desc    = if (vibrationEnabled) "Vibration on" else "Vibration off",
                    checked = vibrationEnabled,
                    onCheckedChange = onVibrationChange
                )
            }

            Spacer(Modifier.height(32.dp))

            // ── Info section ───────────────────────────────────────────────
            Text(
                text       = "CATRIS v1.0",
                fontFamily  = OrbitronFamily,
                fontWeight  = FontWeight.Normal,
                fontSize    = 11.sp,
                color       = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                letterSpacing = 2.sp,
                modifier    = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun SettingsRow(
    icon:           ImageVector,
    label:          String,
    desc:           String,
    checked:        Boolean,
    onCheckedChange:(Boolean) -> Unit
) {
    Row(
        modifier  = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (checked) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector        = icon,
                    contentDescription = null,
                    tint               = if (checked) MaterialTheme.colorScheme.primary
                                         else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier           = Modifier.size(22.dp)
                )
            }

            Column {
                Text(
                    text       = label,
                    fontFamily  = OutfitFamily,
                    fontWeight  = FontWeight.SemiBold,
                    fontSize    = 15.sp,
                    color       = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text       = desc,
                    fontFamily  = OutfitFamily,
                    fontSize    = 12.sp,
                    color       = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Switch(
            checked         = checked,
            onCheckedChange = onCheckedChange,
            colors          = SwitchDefaults.colors(
                checkedThumbColor        = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor        = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor      = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor      = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )
        )
    }
}
