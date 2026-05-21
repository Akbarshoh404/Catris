package uz.angrykitten.catris.model

import androidx.compose.ui.graphics.Color

const val BOARD_WIDTH = 10
const val BOARD_HEIGHT = 20

enum class TetrominoType(val color: Color, val darkColor: Color) {
    I(Color(0xFF00F5FF), Color(0xFF004D54)),
    O(Color(0xFFFFE500), Color(0xFF554C00)),
    T(Color(0xFFBF00FF), Color(0xFF3D0054)),
    S(Color(0xFF39FF14), Color(0xFF0F4A04)),
    Z(Color(0xFFFF1744), Color(0xFF540008)),
    J(Color(0xFF2979FF), Color(0xFF0A2754)),
    L(Color(0xFFFF6D00), Color(0xFF542400))
}

enum class GameStatus { IDLE, PLAYING, PAUSED, GAME_OVER }

data class Tetromino(
    val type: TetrominoType,
    val rotation: Int = 0,
    val x: Int = 3,
    val y: Int = 0
)

data class GameState(
    val board: Array<Array<TetrominoType?>> = Array(BOARD_HEIGHT) { Array(BOARD_WIDTH) { null } },
    val currentPiece: Tetromino? = null,
    val nextPiece: Tetromino? = null,
    val score: Int = 0,
    val level: Int = 1,
    val lines: Int = 0,
    val status: GameStatus = GameStatus.IDLE
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GameState) return false
        return board.contentDeepEquals(other.board) &&
                currentPiece == other.currentPiece &&
                nextPiece == other.nextPiece &&
                score == other.score &&
                level == other.level &&
                lines == other.lines &&
                status == other.status
    }

    override fun hashCode(): Int {
        var result = board.contentDeepHashCode()
        result = 31 * result + (currentPiece?.hashCode() ?: 0)
        result = 31 * result + (nextPiece?.hashCode() ?: 0)
        result = 31 * result + score
        result = 31 * result + level
        result = 31 * result + lines
        result = 31 * result + status.hashCode()
        return result
    }
}
