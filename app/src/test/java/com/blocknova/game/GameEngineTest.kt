package com.blocknova.game

import org.junit.Assert.*
import org.junit.Test

class GameEngineTest {
    @Test fun placingPieceUpdatesBoardAndScore() {
        val game = GameEngine()
        game.start()
        val piece = game.pieces[0]!!
        assertTrue(game.place(0, 0, 0))
        assertEquals(piece.cells.size, game.score)
        assertEquals(piece.cells.size, game.board.sumOf { row -> row.count { it != 0 } })
    }

    @Test fun rejectsOccupiedAndOutOfBoundsCells() {
        val game = GameEngine()
        game.start()
        val one = Piece(listOf(Cell(0, 0)))
        game.board[0][0] = 1
        assertFalse(game.canPlace(one, 0, 0))
        assertFalse(game.canPlace(one, 8, 0))
        assertFalse(game.canPlace(one, 0, 8))
    }
}
