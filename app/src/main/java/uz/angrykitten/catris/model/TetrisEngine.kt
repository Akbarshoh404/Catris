package uz.angrykitten.catris.model

object TetrisEngine {

    /**
     * Piece cells as (row, col) offsets from the anchor point for each of 4 rotations.
     * Board origin: row=0 is the top, col=0 is the left.
     */
    private val PIECES: Map<TetrominoType, List<List<Pair<Int, Int>>>> = mapOf(
        TetrominoType.I to listOf(
            listOf(Pair(1, 0), Pair(1, 1), Pair(1, 2), Pair(1, 3)),
            listOf(Pair(0, 2), Pair(1, 2), Pair(2, 2), Pair(3, 2)),
            listOf(Pair(2, 0), Pair(2, 1), Pair(2, 2), Pair(2, 3)),
            listOf(Pair(0, 1), Pair(1, 1), Pair(2, 1), Pair(3, 1))
        ),
        TetrominoType.O to listOf(
            listOf(Pair(0, 1), Pair(0, 2), Pair(1, 1), Pair(1, 2)),
            listOf(Pair(0, 1), Pair(0, 2), Pair(1, 1), Pair(1, 2)),
            listOf(Pair(0, 1), Pair(0, 2), Pair(1, 1), Pair(1, 2)),
            listOf(Pair(0, 1), Pair(0, 2), Pair(1, 1), Pair(1, 2))
        ),
        TetrominoType.T to listOf(
            listOf(Pair(0, 1), Pair(1, 0), Pair(1, 1), Pair(1, 2)),
            listOf(Pair(0, 1), Pair(1, 1), Pair(1, 2), Pair(2, 1)),
            listOf(Pair(1, 0), Pair(1, 1), Pair(1, 2), Pair(2, 1)),
            listOf(Pair(0, 1), Pair(1, 0), Pair(1, 1), Pair(2, 1))
        ),
        TetrominoType.S to listOf(
            listOf(Pair(0, 1), Pair(0, 2), Pair(1, 0), Pair(1, 1)),
            listOf(Pair(0, 1), Pair(1, 1), Pair(1, 2), Pair(2, 2)),
            listOf(Pair(1, 1), Pair(1, 2), Pair(2, 0), Pair(2, 1)),
            listOf(Pair(0, 0), Pair(1, 0), Pair(1, 1), Pair(2, 1))
        ),
        TetrominoType.Z to listOf(
            listOf(Pair(0, 0), Pair(0, 1), Pair(1, 1), Pair(1, 2)),
            listOf(Pair(0, 2), Pair(1, 1), Pair(1, 2), Pair(2, 1)),
            listOf(Pair(1, 0), Pair(1, 1), Pair(2, 1), Pair(2, 2)),
            listOf(Pair(0, 1), Pair(1, 0), Pair(1, 1), Pair(2, 0))
        ),
        TetrominoType.J to listOf(
            listOf(Pair(0, 0), Pair(1, 0), Pair(1, 1), Pair(1, 2)),
            listOf(Pair(0, 1), Pair(0, 2), Pair(1, 1), Pair(2, 1)),
            listOf(Pair(1, 0), Pair(1, 1), Pair(1, 2), Pair(2, 2)),
            listOf(Pair(0, 1), Pair(1, 1), Pair(2, 0), Pair(2, 1))
        ),
        TetrominoType.L to listOf(
            listOf(Pair(0, 2), Pair(1, 0), Pair(1, 1), Pair(1, 2)),
            listOf(Pair(0, 1), Pair(1, 1), Pair(2, 1), Pair(2, 2)),
            listOf(Pair(1, 0), Pair(1, 1), Pair(1, 2), Pair(2, 0)),
            listOf(Pair(0, 0), Pair(0, 1), Pair(1, 1), Pair(2, 1))
        )
    )

    /** Returns the absolute board (row, col) positions occupied by the piece. */
    fun getCells(piece: Tetromino): List<Pair<Int, Int>> {
        val shape = PIECES[piece.type]!![piece.rotation % 4]
        return shape.map { (dr, dc) -> Pair(piece.y + dr, piece.x + dc) }
    }

    /** Returns true if the piece position is within bounds and doesn't overlap locked cells. */
    fun isValid(piece: Tetromino, board: Array<Array<TetrominoType?>>): Boolean {
        return getCells(piece).all { (row, col) ->
            col in 0 until BOARD_WIDTH &&
            row < BOARD_HEIGHT &&
            (row < 0 || board[row][col] == null)
        }
    }

    /** Locks the piece into the board, returning a new board array. */
    fun lockPiece(piece: Tetromino, board: Array<Array<TetrominoType?>>): Array<Array<TetrominoType?>> {
        val newBoard = Array(BOARD_HEIGHT) { r -> Array(BOARD_WIDTH) { c -> board[r][c] } }
        getCells(piece).forEach { (row, col) ->
            if (row in 0 until BOARD_HEIGHT && col in 0 until BOARD_WIDTH) {
                newBoard[row][col] = piece.type
            }
        }
        return newBoard
    }

    /**
     * Removes all complete rows, adds empty rows at the top.
     * Returns the new board and the number of lines cleared.
     */
    fun clearLines(board: Array<Array<TetrominoType?>>): Pair<Array<Array<TetrominoType?>>, Int> {
        val remaining = board.filter { row -> row.any { it == null } }.toTypedArray()
        val cleared = BOARD_HEIGHT - remaining.size
        val emptyRows = Array(cleared) { Array<TetrominoType?>(BOARD_WIDTH) { null } }
        return Pair(emptyRows + remaining, cleared)
    }

    fun calculateScore(linesCleared: Int, level: Int): Int = when (linesCleared) {
        1 -> 40 * level
        2 -> 100 * level
        3 -> 300 * level
        4 -> 1200 * level
        else -> 0
    }

    fun calculateLevel(totalLines: Int): Int = (totalLines / 10) + 1

    /** Gravity interval in ms — decreases as level increases, minimum 80 ms. */
    fun getGravityDelay(level: Int): Long = maxOf(80L, 1000L - (level - 1) * 90L)

    fun randomPiece(): Tetromino = Tetromino(
        type = TetrominoType.values().random(),
        rotation = 0,
        x = 3,
        y = 0
    )

    /** Returns the y-coordinate where the piece would land if hard-dropped. */
    fun getGhostY(piece: Tetromino, board: Array<Array<TetrominoType?>>): Int {
        var ghost = piece
        while (isValid(ghost.copy(y = ghost.y + 1), board)) {
            ghost = ghost.copy(y = ghost.y + 1)
        }
        return ghost.y
    }
}
