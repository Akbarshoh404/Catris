package uz.angrykitten.catris.model

data class GameStats(
    val gamesPlayed: Int = 0,
    val totalLines: Int = 0,
    val totalScore: Int = 0,
    val tetrisClears: Int = 0,
    val totalRotations: Int = 0,
    val totalHardDrops: Int = 0,
    val totalPlaytime: Int = 0 // in seconds
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val maxProgress: Int = 1,
    val currentProgress: Int = 0,
    val isUnlocked: Boolean = false
) {
    val progressPercent: Float
        get() = if (maxProgress > 0) (currentProgress.toFloat() / maxProgress).coerceIn(0f, 1f) else 0f
}

object AchievementList {
    const val FIRST_GAME = "ach_first_game"
    const val FIRST_LINE = "ach_first_line"
    const val TETRIS = "ach_tetris"
    const val LEVEL_5 = "ach_level_5"
    const val SCORE_10K = "ach_score_10k"
    const val SCORE_50K = "ach_score_50k"
    const val HARD_DROP_100 = "ach_hard_drop_100"
    const val DEDICATED = "ach_10_games"

    val DEFAULT_ACHIEVEMENTS = listOf(
        Achievement(FIRST_GAME, "First Block", "Play your first game of Catris"),
        Achievement(FIRST_LINE, "Line Breaker", "Clear your first line"),
        Achievement(TETRIS, "Catris!", "Clear 4 lines at once"),
        Achievement(LEVEL_5, "Speed Up", "Reach Level 5"),
        Achievement(SCORE_10K, "High Roller", "Score 10,000 points in a single game"),
        Achievement(SCORE_50K, "Catris Master", "Score 50,000 points in a single game"),
        Achievement(HARD_DROP_100, "Gravity Defier", "Perform 100 hard drops in total", maxProgress = 100),
        Achievement(DEDICATED, "Dedicated Player", "Play 10 games in total", maxProgress = 10)
    )
}
