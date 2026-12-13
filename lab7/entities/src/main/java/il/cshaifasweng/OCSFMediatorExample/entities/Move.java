package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

public class Move implements Serializable {

	private static final long serialVersionUID = 3815946103127263341L;

	private int row;
	private int col;

	public Move(int row, int col) {
		this.row = row;
		this.col = col;
	}

	public int getRow() {
		return row;
	}

	public int getCol() {
		return col;
	}

	@Override
	public String toString() {
		return "Move(" + row + "," + col + ")";
	}
}
