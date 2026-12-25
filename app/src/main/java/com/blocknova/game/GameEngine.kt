package com.blocknova.game

import kotlin.random.Random

data class Cell(val x: Int, val y: Int)
data class Piece(val cells: List<Cell>) {
    val width get() = (cells.maxOfOrNull { it.x } ?: 0) + 1
    val height get() = (cells.maxOfOrNull { it.y } ?: 0) + 1
}

class GameEngine(private val random: Random = Random.Default) {
    companion object {
        const val SIZE = 8
        val SHAPES = listOf(
            listOf(Cell(0,0)), listOf(Cell(0,0),Cell(1,0)), listOf(Cell(0,0),Cell(0,1)),
            listOf(Cell(0,0),Cell(1,0),Cell(2,0)), listOf(Cell(0,0),Cell(0,1),Cell(0,2)),
            listOf(Cell(0,0),Cell(1,0),Cell(0,1),Cell(1,1)),
            listOf(Cell(0,0),Cell(1,0),Cell(2,0),Cell(1,1)),
            listOf(Cell(1,0),Cell(0,1),Cell(1,1),Cell(2,1)),
            listOf(Cell(0,0),Cell(0,1),Cell(1,1),Cell(2,1)),
            listOf(Cell(0,0),Cell(1,0),Cell(1,1),Cell(2,1)),
            listOf(Cell(1,0),Cell(2,0),Cell(0,1),Cell(1,1)),
            listOf(Cell(0,0),Cell(1,0),Cell(2,0),Cell(3,0)),
            listOf(Cell(0,0),Cell(0,1),Cell(0,2),Cell(0,3)),
            listOf(Cell(0,0),Cell(1,0),Cell(2,0),Cell(0,1),Cell(1,1),Cell(2,1)),
            listOf(Cell(0,0),Cell(1,0),Cell(2,0),Cell(1,1),Cell(1,2))
        )
    }
    var board = Array(SIZE) { IntArray(SIZE) }
        private set
    var pieces: MutableList<Piece?> = mutableListOf()
        private set
    var score = 0; private set
    var best = 0; private set
    var coins = 0; private set
    var clearedLines = 0; private set
    var gameOver = false; private set

    fun start(savedBest: Int = best, savedCoins: Int = coins) {
        board = Array(SIZE) { IntArray(SIZE) }
        score = 0; best = savedBest; coins = savedCoins
        clearedLines = 0; gameOver = false
        deal()
    }
    private fun deal() {
        pieces = MutableList(3) { Piece(SHAPES[random.nextInt(SHAPES.size)]) }
        checkGameOver()
    }
    fun canPlace(piece: Piece, row: Int, col: Int): Boolean = piece.cells.all {
        val r = row + it.y; val c = col + it.x
        r in 0 until SIZE && c in 0 until SIZE && board[r][c] == 0
    }
    fun place(index: Int, row: Int, col: Int): Boolean {
        if (gameOver || index !in pieces.indices) return false
        val piece = pieces[index] ?: return false
        if (!canPlace(piece, row, col)) return false
        piece.cells.forEach { board[row + it.y][col + it.x] = 1 }
        score += piece.cells.size
        pieces[index] = null
        val rows = (0 until SIZE).filter { r -> board[r].all { it != 0 } }
        val cols = (0 until SIZE).filter { c -> (0 until SIZE).all { r -> board[r][c] != 0 } }
        rows.forEach { r -> for (c in 0 until SIZE) board[r][c] = 0 }
        cols.forEach { c -> for (r in 0 until SIZE) board[r][c] = 0 }
        val lines = rows.size + cols.size
        if (lines > 0) {
            score += lines * 10 + if (lines > 1) lines * 5 else 0
            clearedLines += lines; coins += lines
        }
        if (score > best) best = score
        if (pieces.all { it == null }) deal() else checkGameOver()
        return true
    }
    private fun checkGameOver() {
        val remaining = pieces.filterNotNull()
        gameOver = remaining.isNotEmpty() && remaining.none { piece ->
            (0 until SIZE).any { r -> (0 until SIZE).any { c -> canPlace(piece, r, c) } }
        }
    }
}
