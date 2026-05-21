package uz.angrykitten.catris

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.angrykitten.catris.screens.GameScreen
import uz.angrykitten.catris.screens.MenuScreen
import uz.angrykitten.catris.screens.SettingsScreen
import uz.angrykitten.catris.screens.HowToPlayScreen
import uz.angrykitten.catris.screens.FaqScreen
import uz.angrykitten.catris.screens.StatisticsScreen
import uz.angrykitten.catris.screens.AchievementsScreen
import uz.angrykitten.catris.ui.theme.TetrisTheme
import uz.angrykitten.catris.viewmodel.TetrisViewModel
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.angrykitten.catris.ui.theme.OrbitronFamily

// Simple navigation enum — no nav library overhead needed
enum class Screen { MENU, GAME, SETTINGS, HOW_TO_PLAY, STATISTICS, ACHIEVEMENTS, FAQ }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: TetrisViewModel = viewModel()

            val isDarkTheme     by viewModel.isDarkTheme.collectAsStateWithLifecycle()
            val showGhostPiece  by viewModel.showGhostPiece.collectAsStateWithLifecycle()
            val soundEnabled    by viewModel.soundEnabled.collectAsStateWithLifecycle()
            val highScore       by viewModel.highScore.collectAsStateWithLifecycle()
            val gameState       by viewModel.gameState.collectAsStateWithLifecycle()
            val statistics      by viewModel.statistics.collectAsStateWithLifecycle()
            val achievements    by viewModel.achievements.collectAsStateWithLifecycle()

            TetrisTheme(darkTheme = isDarkTheme) {
                var currentScreen by remember { mutableStateOf(Screen.MENU) }
                val activity = androidx.compose.ui.platform.LocalContext.current as? ComponentActivity
                var showExitAppConfirm by remember { mutableStateOf(false) }

                BackHandler(enabled = currentScreen != Screen.GAME) {
                    if (currentScreen == Screen.MENU) {
                        showExitAppConfirm = true
                    } else {
                        currentScreen = Screen.MENU
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    when (currentScreen) {
                        Screen.MENU -> MenuScreen(
                            highScore = highScore,
                            onStartGame = {
                                viewModel.startGame()
                                currentScreen = Screen.GAME
                            },
                            onOpenSettings = {
                                currentScreen = Screen.SETTINGS
                            },
                            onOpenHowToPlay = {
                                currentScreen = Screen.HOW_TO_PLAY
                            },
                            onOpenStatistics = {
                                currentScreen = Screen.STATISTICS
                            },
                            onOpenAchievements = {
                                currentScreen = Screen.ACHIEVEMENTS
                            },
                            onOpenFaq = {
                                currentScreen = Screen.FAQ
                            }
                        )

                        Screen.GAME -> GameScreen(
                            gameState      = gameState,
                            showGhostPiece = showGhostPiece,
                            ghostY         = viewModel.getGhostY(),
                            highScore      = highScore,
                            recentAchievementUnlock = viewModel.recentAchievementUnlock,
                            onMoveLeft     = viewModel::moveLeft,
                            onMoveRight    = viewModel::moveRight,
                            onRotate       = viewModel::rotate,
                            onMoveDown     = viewModel::moveDown,
                            onHardDrop     = viewModel::hardDrop,
                            onPause        = viewModel::pauseGame,
                            onRestart      = { viewModel.startGame() },
                            onBackToMenu   = { currentScreen = Screen.MENU }
                        )

                        Screen.SETTINGS -> SettingsScreen(
                            isDarkTheme       = isDarkTheme,
                            showGhostPiece    = showGhostPiece,
                            soundEnabled      = soundEnabled,
                            vibrationEnabled  = viewModel.vibrationEnabled.collectAsStateWithLifecycle().value,
                            onDarkThemeChange = viewModel::setDarkTheme,
                            onGhostPieceChange = viewModel::setGhostPiece,
                            onSoundChange     = viewModel::setSoundEnabled,
                            onVibrationChange = viewModel::setVibrationEnabled,
                            onBack            = { currentScreen = Screen.MENU }
                        )

                        Screen.HOW_TO_PLAY -> HowToPlayScreen(
                            onBack = { currentScreen = Screen.MENU }
                        )

                        Screen.FAQ -> FaqScreen(
                            onBack = { currentScreen = Screen.MENU }
                        )

                        Screen.STATISTICS -> StatisticsScreen(
                            stats = statistics,
                            onResetStats = viewModel::resetStatistics,
                            onBack = { currentScreen = Screen.MENU }
                        )

                        Screen.ACHIEVEMENTS -> AchievementsScreen(
                            achievements = achievements,
                            onBack = { currentScreen = Screen.MENU }
                        )
                    }

                    // Exit App Confirmation dialog overlay
                    if (showExitAppConfirm) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.75f))
                                .clickable(enabled = false) { },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                modifier = Modifier
                                    .width(320.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
                                    .padding(horizontal = 28.dp, vertical = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "EXIT CATRIS?",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontFamily = OrbitronFamily,
                                    color = MaterialTheme.colorScheme.primary,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Do you really want to exit the app?",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    lineHeight = 18.sp
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                Button(
                                    onClick = {
                                        showExitAppConfirm = false
                                        activity?.finish()
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = "YES, EXIT",
                                        fontFamily = OrbitronFamily,
                                        fontSize = 13.sp,
                                        letterSpacing = 1.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = {
                                        showExitAppConfirm = false
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = "CANCEL",
                                        fontFamily = OrbitronFamily,
                                        fontSize = 13.sp,
                                        letterSpacing = 1.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
