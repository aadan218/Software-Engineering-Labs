package il.cshaifasweng.OCSFMediatorExample.server;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import il.cshaifasweng.OCSFMediatorExample.entities.GameUpdate;

public class TicTacToeGameTest {

    @Test
    public void winOnDiagonal() {
        TicTacToeGame game = new TicTacToeGame('X');
        assertNull(game.play(0, 0, 'X'));
        assertNull(game.play(0, 1, 'O'));
        assertNull(game.play(1, 1, 'X'));
        assertNull(game.play(0, 2, 'O'));
        assertNull(game.play(2, 2, 'X'));
        assertTrue(game.isOver());
        assertEquals('X', game.getWinner());
        assertArrayEquals(new int[]{0, 4, 8}, game.getWinLine());
    }

    @Test
    public void draw() {
        // X O X
        // X O O
        // O X X
        TicTacToeGame game = new TicTacToeGame('X');
        int[][] moves = {{0, 0}, {0, 1}, {0, 2}, {1, 1}, {1, 0}, {1, 2}, {2, 1}, {2, 0}, {2, 2}};
        char symbol = 'X';
        for (int[] m : moves) {
            assertFalse(game.isOver());
            assertNull(game.play(m[0], m[1], symbol));
            symbol = symbol == 'X' ? 'O' : 'X';
        }
        assertTrue(game.isOver());
        assertEquals(GameUpdate.DRAW, game.getWinner());
    }

    @Test
    public void illegalMoves() {
        TicTacToeGame game = new TicTacToeGame('O');
        assertNotNull(game.play(0, 0, 'X'));   // not X's turn
        assertNull(game.play(0, 0, 'O'));
        assertNotNull(game.play(0, 0, 'X'));   // cell taken
        assertNotNull(game.play(3, 0, 'X'));   // outside the board
        assertEquals('X', game.getTurn());
    }
}
