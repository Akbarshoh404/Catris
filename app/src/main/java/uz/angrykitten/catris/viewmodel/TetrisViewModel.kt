package uz.angrykitten.catris.viewmodel

import android.app.Application
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import uz.angrykitten.catris.model.GameState
import uz.angrykitten.catris.model.GameStatus
import uz.angrykitten.catris.model.Tetromino
import uz.angrykitten.catris.model.TetrominoType
import uz.angrykitten.catris.model.TetrisEngine
import uz.angrykitten.catris.model.GameStats
import uz.angrykitten.catris.model.Achievement
import uz.angrykitten.catris.model.AchievementList
import kotlin.math.PI
import kotlin.math.sin

// ---------------------------------------------------------------------------
// DataStore singleton extension
// ---------------------------------------------------------------------------
private val android.content.Context.dataStore: DataStore<Preferences>
        by preferencesDataStore(name = "catris_prefs")

// ---------------------------------------------------------------------------
// Sound helper — generates and plays sine-wave tones on a background thread
// ---------------------------------------------------------------------------
private class SoundPlayer {
    private val sampleRate = 44100
    @Volatile var enabled = true

    fun play(frequency: Float, durationMs: Int, amplitude: Float = 0.45f) {
        if (!enabled) return
        Thread {
            try {
                val samples = sampleRate * durationMs / 1000
                val buffer = ShortArray(samples)
                for (i in 0 until samples) {
                    val t = i.toDouble() / sampleRate
                    val env = when {
                        i < samples * 0.05 -> i / (samples * 0.05)
                        i > samples * 0.80 -> (samples - i) / (samples * 0.20)
                        else -> 1.0
                    }
                    buffer[i] = (sin(2.0 * PI * frequency * t) * 32767 * amplitude * env).toInt().toShort()
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(buffer, 0, buffer.size)
                track.play()
                Thread.sleep(durationMs.toLong() + 30L)
                track.stop()
                track.release()
            } catch (_: Exception) { /* swallow on unsupported devices */ }
        }.start()
    }

    fun playMove()      = play(440f,  40)
    fun playRotate()    = play(550f,  50)
    fun playDrop()      = play(200f,  80)
    fun playLineClear() = play(880f, 180)
    fun playTetris()    = play(1047f, 350)
    fun playGameOver()  = play(110f,  600, amplitude = 0.6f)
    
    fun playAchievement() {
        Thread {
            try {
                play(523.25f, 90, amplitude = 0.35f) // C5
                Thread.sleep(95)
                play(659.25f, 90, amplitude = 0.35f) // E5
                Thread.sleep(95)
                play(783.99f, 90, amplitude = 0.35f) // G5
                Thread.sleep(95)
                play(1046.50f, 250, amplitude = 0.4f) // C6
            } catch (_: Exception) {}
        }.start()
    }

    fun release()       = Unit
}

// ---------------------------------------------------------------------------
// ViewModel
// ---------------------------------------------------------------------------
class TetrisViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStore = application.dataStore
    private val sound     = SoundPlayer()
    private val vibrator  = application.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

    // ── Settings ──────────────────────────────────────────────────────────
    private val _isDarkTheme      = MutableStateFlow(true)
    private val _showGhostPiece   = MutableStateFlow(true)
    private val _soundEnabled     = MutableStateFlow(true)
    private val _vibrationEnabled = MutableStateFlow(true)
    private val _highScore        = MutableStateFlow(0)

    val isDarkTheme:      StateFlow<Boolean> = _isDarkTheme.asStateFlow()
    val showGhostPiece:   StateFlow<Boolean> = _showGhostPiece.asStateFlow()
    val soundEnabled:     StateFlow<Boolean> = _soundEnabled.asStateFlow()
    val vibrationEnabled: StateFlow<Boolean> = _vibrationEnabled.asStateFlow()
    val highScore:        StateFlow<Int>     = _highScore.asStateFlow()

    // ── Game state ────────────────────────────────────────────────────────
    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    // ── Statistics & Achievements State ───────────────────────────────────
    private val _statistics = MutableStateFlow(GameStats())
    val statistics: StateFlow<GameStats> = _statistics.asStateFlow()

    private val _achievements = MutableStateFlow<List<Achievement>>(emptyList())
    val achievements: StateFlow<List<Achievement>> = _achievements.asStateFlow()

    private val _recentAchievementUnlock = MutableStateFlow<Achievement?>(null)
    val recentAchievementUnlock: StateFlow<Achievement?> = _recentAchievementUnlock.asStateFlow()

    private var gravityJob: Job? = null

    // Session stats tracking
    private var gameSessionStartTime = 0L
    private var gameSessionTetrisClears = 0

    // ── Preference keys ───────────────────────────────────────────────────
    private object Keys {
        val DARK_THEME     = booleanPreferencesKey("dark_theme")
        val GHOST_PIECE    = booleanPreferencesKey("ghost_piece")
        val SOUND_ENABLED  = booleanPreferencesKey("sound_enabled")
        val HIGH_SCORE     = intPreferencesKey("high_score")
        
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")

        val STAT_GAMES_PLAYED    = intPreferencesKey("stat_games_played")
        val STAT_LINES_CLEARED   = intPreferencesKey("stat_lines_cleared")
        val STAT_TOTAL_SCORE     = intPreferencesKey("stat_total_score")
        val STAT_TETRIS_CLEARS   = intPreferencesKey("stat_tetris_clears")
        val STAT_TOTAL_ROTATIONS = intPreferencesKey("stat_total_rotations")
        val STAT_TOTAL_HARD_DROPS= intPreferencesKey("stat_total_hard_drops")
        val STAT_TOTAL_PLAYTIME  = intPreferencesKey("stat_total_playtime")

        val ACH_FIRST_GAME  = booleanPreferencesKey("ach_first_game")
        val ACH_FIRST_LINE  = booleanPreferencesKey("ach_first_line")
        val ACH_TETRIS      = booleanPreferencesKey("ach_tetris")
        val ACH_LEVEL_5     = booleanPreferencesKey("ach_level_5")
        val ACH_SCORE_10K   = booleanPreferencesKey("ach_score_10k")
        val ACH_SCORE_50K   = booleanPreferencesKey("ach_score_50k")
    }

    init {
        viewModelScope.launch {
            dataStore.data.collect { prefs ->
                _isDarkTheme.value      = prefs[Keys.DARK_THEME]      ?: true
                _showGhostPiece.value   = prefs[Keys.GHOST_PIECE]     ?: true
                _soundEnabled.value     = prefs[Keys.SOUND_ENABLED]   ?: true
                _highScore.value        = prefs[Keys.HIGH_SCORE]      ?: 0
                _vibrationEnabled.value = prefs[Keys.VIBRATION_ENABLED] ?: true
                sound.enabled           = _soundEnabled.value

                // Map stats
                val stats = GameStats(
                    gamesPlayed    = prefs[Keys.STAT_GAMES_PLAYED] ?: 0,
                    totalLines     = prefs[Keys.STAT_LINES_CLEARED] ?: 0,
                    totalScore     = prefs[Keys.STAT_TOTAL_SCORE] ?: 0,
                    tetrisClears   = prefs[Keys.STAT_TETRIS_CLEARS] ?: 0,
                    totalRotations = prefs[Keys.STAT_TOTAL_ROTATIONS] ?: 0,
                    totalHardDrops = prefs[Keys.STAT_TOTAL_HARD_DROPS] ?: 0,
                    totalPlaytime  = prefs[Keys.STAT_TOTAL_PLAYTIME] ?: 0
                )
                _statistics.value = stats

                // Map achievements
                _achievements.value = AchievementList.DEFAULT_ACHIEVEMENTS.map { def ->
                    val isUnlocked = when (def.id) {
                        AchievementList.FIRST_GAME -> prefs[Keys.ACH_FIRST_GAME] ?: false
                        AchievementList.FIRST_LINE -> prefs[Keys.ACH_FIRST_LINE] ?: false
                        AchievementList.TETRIS     -> prefs[Keys.ACH_TETRIS] ?: false
                        AchievementList.LEVEL_5    -> prefs[Keys.ACH_LEVEL_5] ?: false
                        AchievementList.SCORE_10K  -> prefs[Keys.ACH_SCORE_10K] ?: false
                        AchievementList.SCORE_50K  -> prefs[Keys.ACH_SCORE_50K] ?: false
                        AchievementList.HARD_DROP_100 -> stats.totalHardDrops >= 100
                        AchievementList.DEDICATED  -> stats.gamesPlayed >= 10
                        else -> false
                    }
                    val currentProgress = when (def.id) {
                        AchievementList.HARD_DROP_100 -> stats.totalHardDrops.coerceAtMost(100)
                        AchievementList.DEDICATED  -> stats.gamesPlayed.coerceAtMost(10)
                        else -> if (isUnlocked) 1 else 0
                    }
                    def.copy(isUnlocked = isUnlocked, currentProgress = currentProgress)
                }
            }
        }
    }

    // ── Public API ────────────────────────────────────────────────────────

    fun startGame() {
        gravityJob?.cancel()
        pausePlaytimeSession() // clear any leftover playtime tracking
        
        val first = TetrisEngine.randomPiece()
        val next  = TetrisEngine.randomPiece()
        _gameState.value = GameState(
            currentPiece = first,
            nextPiece    = next,
            status       = GameStatus.PLAYING
        )
        gameSessionTetrisClears = 0
        startPlaytimeSession()
        startGravity()
    }

    fun moveLeft() = transformPiece { piece, board ->
        piece.copy(x = piece.x - 1).takeIf { TetrisEngine.isValid(it, board) }
            ?.also {
                sound.playMove()
                vibrate(10L, 80)
            } ?: piece
    }

    fun moveRight() = transformPiece { piece, board ->
        piece.copy(x = piece.x + 1).takeIf { TetrisEngine.isValid(it, board) }
            ?.also {
                sound.playMove()
                vibrate(10L, 80)
            } ?: piece
    }

    fun rotate() = transformPiece { piece, board ->
        val rotated = piece.copy(rotation = (piece.rotation + 1) % 4)
        val kicks   = listOf(0, 1, -1, 2, -2) // simple wall-kick offsets
        kicks.firstNotNullOfOrNull { dx ->
            rotated.copy(x = rotated.x + dx).takeIf { TetrisEngine.isValid(it, board) }
        }?.also {
            sound.playRotate()
            vibrate(15L, 100)
            incrementStatRotations()
        } ?: piece
    }

    /** Called by gravity loop and on-screen button. Returns true if a piece was locked. */
    fun moveDown(): Boolean {
        val state = _gameState.value
        if (state.status != GameStatus.PLAYING || state.currentPiece == null) return false
        val moved = state.currentPiece.copy(y = state.currentPiece.y + 1)
        return if (TetrisEngine.isValid(moved, state.board)) {
            _gameState.value = state.copy(currentPiece = moved)
            false
        } else {
            lockPiece(state)
            true
        }
    }

    fun hardDrop() {
        val state = _gameState.value
        if (state.status != GameStatus.PLAYING || state.currentPiece == null) return
        val ghostY  = TetrisEngine.getGhostY(state.currentPiece, state.board)
        val dropped = state.currentPiece.copy(y = ghostY)
        sound.playDrop()
        vibrate(40L, 220)
        incrementStatHardDrops()
        lockPiece(state.copy(currentPiece = dropped))
    }

    fun pauseGame() {
        val state = _gameState.value
        when (state.status) {
            GameStatus.PLAYING -> {
                gravityJob?.cancel()
                pausePlaytimeSession()
                _gameState.value = state.copy(status = GameStatus.PAUSED)
            }
            GameStatus.PAUSED  -> {
                _gameState.value = state.copy(status = GameStatus.PLAYING)
                startPlaytimeSession()
                startGravity()
            }
            else -> Unit
        }
    }

    fun getGhostY(): Int {
        val state = _gameState.value
        val piece = state.currentPiece ?: return 0
        return TetrisEngine.getGhostY(piece, state.board)
    }

    fun setDarkTheme(value: Boolean) {
        _isDarkTheme.value = value
        viewModelScope.launch { dataStore.edit { it[Keys.DARK_THEME] = value } }
    }

    fun setGhostPiece(value: Boolean) {
        _showGhostPiece.value = value
        viewModelScope.launch { dataStore.edit { it[Keys.GHOST_PIECE] = value } }
    }

    fun setSoundEnabled(value: Boolean) {
        _soundEnabled.value = value
        sound.enabled       = value
        viewModelScope.launch { dataStore.edit { it[Keys.SOUND_ENABLED] = value } }
    }

    fun setVibrationEnabled(value: Boolean) {
        _vibrationEnabled.value = value
        viewModelScope.launch { dataStore.edit { it[Keys.VIBRATION_ENABLED] = value } }
    }

    fun resetStatistics() {
        viewModelScope.launch {
            dataStore.edit { prefs ->
                prefs.remove(Keys.STAT_GAMES_PLAYED)
                prefs.remove(Keys.STAT_LINES_CLEARED)
                prefs.remove(Keys.STAT_TOTAL_SCORE)
                prefs.remove(Keys.STAT_TETRIS_CLEARS)
                prefs.remove(Keys.STAT_TOTAL_ROTATIONS)
                prefs.remove(Keys.STAT_TOTAL_HARD_DROPS)
                prefs.remove(Keys.STAT_TOTAL_PLAYTIME)

                prefs.remove(Keys.ACH_FIRST_GAME)
                prefs.remove(Keys.ACH_FIRST_LINE)
                prefs.remove(Keys.ACH_TETRIS)
                prefs.remove(Keys.ACH_LEVEL_5)
                prefs.remove(Keys.ACH_SCORE_10K)
                prefs.remove(Keys.ACH_SCORE_50K)
            }
        }
    }

    // ── Private helpers ───────────────────────────────────────────────────

    private fun startGravity() {
        gravityJob?.cancel()
        gravityJob = viewModelScope.launch {
            while (true) {
                val state = _gameState.value
                if (state.status != GameStatus.PLAYING) break
                delay(TetrisEngine.getGravityDelay(state.level))
                moveDown()
            }
        }
    }

    private fun lockPiece(state: GameState) {
        val piece = state.currentPiece ?: return
        val lockedBoard = TetrisEngine.lockPiece(piece, state.board)
        val (clearedBoard, linesCleared) = TetrisEngine.clearLines(lockedBoard)

        val newLines = state.lines + linesCleared
        val newLevel = TetrisEngine.calculateLevel(newLines)
        val newScore = state.score + TetrisEngine.calculateScore(linesCleared, newLevel)

        val incoming = state.nextPiece ?: TetrisEngine.randomPiece()
        val isGameOver = !TetrisEngine.isValid(incoming, clearedBoard)

        if (isGameOver) {
            sound.playGameOver()
            vibrate(500L, 255)
            pausePlaytimeSession()
            gravityJob?.cancel()
            _gameState.value = state.copy(
                board        = clearedBoard,
                currentPiece = null,
                score        = newScore,
                level        = newLevel,
                lines        = newLines,
                status       = GameStatus.GAME_OVER
            )
            
            val finalTetrisClears = gameSessionTetrisClears + (if (linesCleared == 4) 1 else 0)
            recordGameEndStats(newScore, newLines, finalTetrisClears)
            gameSessionTetrisClears = 0
            
            // Persist high score if beaten
            if (newScore > _highScore.value) {
                _highScore.value = newScore
                viewModelScope.launch { dataStore.edit { it[Keys.HIGH_SCORE] = newScore } }
            }
            return
        }

        // Haptic feedback + SFX on block lock & line clear
        if (linesCleared >= 4) {
            sound.playTetris()
            vibrate(150L, 240)
            gameSessionTetrisClears++
        } else if (linesCleared > 0) {
            sound.playLineClear()
            vibrate(70L, 180)
        } else {
            vibrate(20L, 120)
        }

        // Mid-game achievements check (Level 5)
        if (newLevel >= 5) {
            unlockAchievement(Keys.ACH_LEVEL_5, AchievementList.LEVEL_5)
        }

        // Persist high score if beaten
        if (newScore > _highScore.value) {
            _highScore.value = newScore
            viewModelScope.launch { dataStore.edit { it[Keys.HIGH_SCORE] = newScore } }
        }

        val next = TetrisEngine.randomPiece()
        _gameState.value = GameState(
            board        = clearedBoard,
            currentPiece = incoming,
            nextPiece    = next,
            score        = newScore,
            level        = newLevel,
            lines        = newLines,
            status       = GameStatus.PLAYING
        )
        if (newLevel > state.level) startGravity() // reset gravity timer to new speed
    }

    private fun transformPiece(transform: (Tetromino, Array<Array<TetrominoType?>>) -> Tetromino) {
        val state = _gameState.value
        if (state.status != GameStatus.PLAYING || state.currentPiece == null) return
        val updated = transform(state.currentPiece, state.board)
        _gameState.value = state.copy(currentPiece = updated)
    }

    // ── Haptics ───────────────────────────────────────────────────────────
    private fun vibrate(durationMs: Long, amplitude: Int = 180) {
        if (!_vibrationEnabled.value) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        } catch (_: Exception) {}
    }

    // ── Stats Tracking Helpers ────────────────────────────────────────────
    private fun startPlaytimeSession() {
        gameSessionStartTime = System.currentTimeMillis()
    }

    private fun pausePlaytimeSession() {
        if (gameSessionStartTime > 0L) {
            val elapsedSeconds = ((System.currentTimeMillis() - gameSessionStartTime) / 1000).toInt()
            if (elapsedSeconds > 0) {
                incrementStatPlaytime(elapsedSeconds)
            }
            gameSessionStartTime = 0L
        }
    }

    private fun incrementStatRotations() {
        viewModelScope.launch {
            dataStore.edit { prefs ->
                val current = prefs[Keys.STAT_TOTAL_ROTATIONS] ?: 0
                prefs[Keys.STAT_TOTAL_ROTATIONS] = current + 1
            }
        }
    }

    private fun incrementStatHardDrops() {
        viewModelScope.launch {
            var newCount = 0
            dataStore.edit { prefs ->
                val current = prefs[Keys.STAT_TOTAL_HARD_DROPS] ?: 0
                newCount = current + 1
                prefs[Keys.STAT_TOTAL_HARD_DROPS] = newCount
            }
            checkHardDropAchievements(newCount)
        }
    }

    private fun incrementStatPlaytime(seconds: Int) {
        viewModelScope.launch {
            dataStore.edit { prefs ->
                val current = prefs[Keys.STAT_TOTAL_PLAYTIME] ?: 0
                prefs[Keys.STAT_TOTAL_PLAYTIME] = current + seconds
            }
        }
    }

    private fun recordGameEndStats(score: Int, lines: Int, tetrisClears: Int) {
        viewModelScope.launch {
            dataStore.edit { prefs ->
                prefs[Keys.STAT_GAMES_PLAYED] = (prefs[Keys.STAT_GAMES_PLAYED] ?: 0) + 1
                prefs[Keys.STAT_TOTAL_SCORE]   = (prefs[Keys.STAT_TOTAL_SCORE] ?: 0) + score
                prefs[Keys.STAT_LINES_CLEARED] = (prefs[Keys.STAT_LINES_CLEARED] ?: 0) + lines
                prefs[Keys.STAT_TETRIS_CLEARS]  = (prefs[Keys.STAT_TETRIS_CLEARS] ?: 0) + tetrisClears
            }
            checkGameEndAchievements(score, lines, tetrisClears)
        }
    }

    // ── Achievements Checking Logic ────────────────────────────────────────
    private fun checkHardDropAchievements(newHardDropCount: Int) {
        if (newHardDropCount >= 100) {
            triggerAchievementUnlockNotification(AchievementList.HARD_DROP_100)
        }
    }

    private fun checkGameEndAchievements(gameScore: Int, gameLines: Int, gameTetrisClears: Int) {
        unlockAchievement(Keys.ACH_FIRST_GAME, AchievementList.FIRST_GAME)

        if (gameLines > 0) {
            unlockAchievement(Keys.ACH_FIRST_LINE, AchievementList.FIRST_LINE)
        }

        if (gameTetrisClears > 0) {
            unlockAchievement(Keys.ACH_TETRIS, AchievementList.TETRIS)
        }

        if (gameScore >= 10000) {
            unlockAchievement(Keys.ACH_SCORE_10K, AchievementList.SCORE_10K)
        }
        if (gameScore >= 50000) {
            unlockAchievement(Keys.ACH_SCORE_50K, AchievementList.SCORE_50K)
        }

        // Reactive achievements: Dedicated Player (10 games played)
        val totalGames = _statistics.value.gamesPlayed + 1
        if (totalGames >= 10) {
            triggerAchievementUnlockNotification(AchievementList.DEDICATED)
        }
    }

    private fun unlockAchievement(key: Preferences.Key<Boolean>, achId: String) {
        viewModelScope.launch {
            var justUnlocked = false
            dataStore.edit { prefs ->
                val isUnlocked = prefs[key] ?: false
                if (!isUnlocked) {
                    prefs[key] = true
                    justUnlocked = true
                }
            }
            if (justUnlocked) {
                // Play notification
                val ach = _achievements.value.find { it.id == achId }
                if (ach != null) {
                    sound.playAchievement()
                    vibrate(120L, 250)
                    _recentAchievementUnlock.value = ach.copy(isUnlocked = true)
                    viewModelScope.launch {
                        delay(3000L)
                        if (_recentAchievementUnlock.value?.id == achId) {
                            _recentAchievementUnlock.value = null
                        }
                    }
                }
            }
        }
    }

    private fun triggerAchievementUnlockNotification(achId: String) {
        // Find if already unlocked in active state. In dataStore-preference backed progress achievements,
        // we check current isUnlocked flag before triggering to avoid duplicate notification triggers.
        val ach = _achievements.value.find { it.id == achId }
        if (ach != null && !ach.isUnlocked) {
            sound.playAchievement()
            vibrate(120L, 250)
            _recentAchievementUnlock.value = ach.copy(isUnlocked = true)
            viewModelScope.launch {
                delay(3000L)
                if (_recentAchievementUnlock.value?.id == achId) {
                    _recentAchievementUnlock.value = null
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        gravityJob?.cancel()
        pausePlaytimeSession()
        sound.release()
    }
}
