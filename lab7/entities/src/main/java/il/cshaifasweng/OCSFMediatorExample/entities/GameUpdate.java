package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

/**
 * Message the server sends to a player every time something changes in the game.
 */
public class GameUpdate implements Serializable {

	private static final long serialVersionUID = -2706451309372248815L;

	public enum Type {
		WAITING,          // only one player connected
		GAME_START,       // both players connected, symbols were drawn
		MOVE,             // a player made a move, game continues
		GAME_OVER,        // win or draw
		INVALID_MOVE,     // move rejected by the server
		OPPONENT_LEFT,    // the other player disconnected
		REMATCH_WAITING,  // you asked for another game, waiting for the opponent
		REMATCH_REQUEST,  // the opponent asked for another game
		GAME_FULL         // two players are already playing
	}

	public static final char EMPTY = ' ';
	public static final char DRAW = 'D';

	private Type type;
	private char[][] board;
	private char mySymbol;
	private char turn;
	private char winner = EMPTY;
	private int[] winLine;
	private String text;

	public GameUpdate(Type type) {
		this.type = type;
	}

	public GameUpdate(Type type, String text) {
		this.type = type;
		this.text = text;
	}

	public Type getType() {
		return type;
	}

	public char[][] getBoard() {
		return board;
	}

	public void setBoard(char[][] board) {
		this.board = board;
	}

	public char getMySymbol() {
		return mySymbol;
	}

	public void setMySymbol(char mySymbol) {
		this.mySymbol = mySymbol;
	}

	public char getTurn() {
		return turn;
	}

	public void setTurn(char turn) {
		this.turn = turn;
	}

	public char getWinner() {
		return winner;
	}

	public void setWinner(char winner) {
		this.winner = winner;
	}

	public int[] getWinLine() {
		return winLine;
	}

	public void setWinLine(int[] winLine) {
		this.winLine = winLine;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	@Override
	public String toString() {
		return "GameUpdate[" + type + ", me=" + mySymbol + ", turn=" + turn + ", winner=" + winner + "]";
	}
}
