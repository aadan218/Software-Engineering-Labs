package il.cshaifasweng.OCSFMediatorExample.server;

import il.cshaifasweng.OCSFMediatorExample.entities.GameUpdate;

/**
 * Board and rules of a single tic-tac-toe game. Kept on the server only.
 */
public class TicTacToeGame {

	// all the ways to win, cells numbered 0-8 (row * 3 + col)
	private static final int[][] LINES = {
			{0, 1, 2}, {3, 4, 5}, {6, 7, 8},
			{0, 3, 6}, {1, 4, 7}, {2, 5, 8},
			{0, 4, 8}, {2, 4, 6}
	};

	private final char[][] board = new char[3][3];
	private char turn;
	private char winner = GameUpdate.EMPTY;
	private int[] winLine;
	private int movesCount = 0;

	public TicTacToeGame(char firstTurn) {
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				board[i][j] = GameUpdate.EMPTY;
			}
		}
		turn = firstTurn;
	}

	/**
	 * Tries to put the symbol on the board.
	 * @return null if the move is legal, otherwise the reason it was rejected
	 */
	public String play(int row, int col, char symbol) {
		if (isOver()) {
			return "The game is over";
		}
		if (symbol != turn) {
			return "It's not your turn";
		}
		if (row < 0 || row > 2 || col < 0 || col > 2) {
			return "Illegal cell";
		}
		if (board[row][col] != GameUpdate.EMPTY) {
			return "This cell is already taken";
		}

		board[row][col] = symbol;
		movesCount++;
		checkWinner();
		if (!isOver()) {
			turn = (turn == 'X') ? 'O' : 'X';
		}
		return null;
	}

	private void checkWinner() {
		for (int[] line : LINES) {
			char a = cell(line[0]);
			if (a != GameUpdate.EMPTY && a == cell(line[1]) && a == cell(line[2])) {
				winner = a;
				winLine = line;
				return;
			}
		}
		if (movesCount == 9) {
			winner = GameUpdate.DRAW;
		}
	}

	private char cell(int index) {
		return board[index / 3][index % 3];
	}

	public boolean isOver() {
		return winner != GameUpdate.EMPTY;
	}

	public char getTurn() {
		return turn;
	}

	public char getWinner() {
		return winner;
	}

	public int[] getWinLine() {
		return winLine;
	}

	// a new copy every time, so each message sent to a client has its own board
	public char[][] getBoardCopy() {
		char[][] copy = new char[3][];
		for (int i = 0; i < 3; i++) {
			copy[i] = board[i].clone();
		}
		return copy;
	}
}
