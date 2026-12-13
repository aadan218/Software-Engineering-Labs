package il.cshaifasweng.OCSFMediatorExample.server;

import il.cshaifasweng.OCSFMediatorExample.entities.GameUpdate;
import il.cshaifasweng.OCSFMediatorExample.entities.GameUpdate.Type;
import il.cshaifasweng.OCSFMediatorExample.entities.Move;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.AbstractServer;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.ConnectionToClient;

import java.io.IOException;
import java.util.Random;

public class SimpleServer extends AbstractServer {

	// the game has exactly two seats
	private final ConnectionToClient[] players = new ConnectionToClient[2];
	private final char[] symbols = new char[2];
	private final boolean[] wantsRematch = new boolean[2];
	private TicTacToeGame game;
	private final Random random = new Random();

	public SimpleServer(int port) {
		super(port);
	}

	@Override
	protected void handleMessageFromClient(Object msg, ConnectionToClient client) {
		if (msg instanceof Move) {
			handleMove((Move) msg, client);
			return;
		}

		String msgString = msg.toString();
		if (msgString.startsWith("#join")) {
			addPlayer(client);
		} else if (msgString.startsWith("#rematch")) {
			handleRematch(client);
		} else if (msgString.startsWith("#leave")) {
			removePlayer(client);
		} else {
			System.out.println("Unknown message: " + msgString);
		}
	}

	private synchronized void addPlayer(ConnectionToClient client) {
		if (indexOf(client) != -1) {
			return;
		}
		int seat = players[0] == null ? 0 : (players[1] == null ? 1 : -1);
		if (seat == -1) {
			send(client, new GameUpdate(Type.GAME_FULL, "Two players are already playing, try again later"));
			return;
		}

		players[seat] = client;
		System.out.format("Player connected from %s (seat %d)\n", client.getInetAddress().getHostAddress(), seat);

		if (players[1 - seat] == null) {
			send(client, new GameUpdate(Type.WAITING, "Waiting for another player to connect..."));
		} else {
			startGame();
		}
	}

	private void startGame() {
		// random symbols and a random first player
		if (random.nextBoolean()) {
			symbols[0] = 'X';
			symbols[1] = 'O';
		} else {
			symbols[0] = 'O';
			symbols[1] = 'X';
		}
		char first = random.nextBoolean() ? 'X' : 'O';
		game = new TicTacToeGame(first);
		wantsRematch[0] = false;
		wantsRematch[1] = false;

		System.out.format("New game: seat0=%c seat1=%c, %c starts\n", symbols[0], symbols[1], first);
		sendToPlayers(Type.GAME_START, null);
	}

	private synchronized void handleMove(Move move, ConnectionToClient client) {
		int seat = indexOf(client);
		if (seat == -1 || game == null) {
			send(client, new GameUpdate(Type.INVALID_MOVE, "The game has not started yet"));
			return;
		}

		String error = game.play(move.getRow(), move.getCol(), symbols[seat]);
		if (error != null) {
			send(client, new GameUpdate(Type.INVALID_MOVE, error));
			return;
		}

		System.out.format("%c played %d,%d\n", symbols[seat], move.getRow(), move.getCol());
		if (game.isOver()) {
			System.out.println("Game over, winner: " + game.getWinner());
			sendToPlayers(Type.GAME_OVER, null);
		} else {
			sendToPlayers(Type.MOVE, null);
		}
	}

	private synchronized void handleRematch(ConnectionToClient client) {
		int seat = indexOf(client);
		if (seat == -1 || game == null || !game.isOver()) {
			return;
		}
		wantsRematch[seat] = true;
		if (wantsRematch[1 - seat]) {
			startGame();
		} else {
			send(client, new GameUpdate(Type.REMATCH_WAITING, "Waiting for the other player to agree..."));
			send(players[1 - seat], new GameUpdate(Type.REMATCH_REQUEST, "The other player wants to play again"));
		}
	}

	private synchronized void removePlayer(ConnectionToClient client) {
		int seat = indexOf(client);
		if (seat == -1) {
			return;
		}
		players[seat] = null;
		game = null;
		System.out.println("Player in seat " + seat + " left");

		ConnectionToClient other = players[1 - seat];
		if (other != null) {
			send(other, new GameUpdate(Type.OPPONENT_LEFT, "The other player left. Waiting for a new player..."));
		}
	}

	@Override
	protected synchronized void clientDisconnected(ConnectionToClient client) {
		removePlayer(client);
	}

	@Override
	protected void serverStarted() {
		System.out.println("Server is listening on port " + getPort());
	}

	@Override
	protected void serverStopped() {
		System.out.println("Server stopped listening");
	}

	// builds a separate message for each player (each one gets his own symbol)
	private void sendToPlayers(Type type, String text) {
		for (int i = 0; i < 2; i++) {
			if (players[i] == null) {
				continue;
			}
			GameUpdate update = new GameUpdate(type, text);
			update.setMySymbol(symbols[i]);
			update.setBoard(game.getBoardCopy());
			update.setTurn(game.getTurn());
			update.setWinner(game.getWinner());
			update.setWinLine(game.getWinLine());
			send(players[i], update);
		}
	}

	private void send(ConnectionToClient client, GameUpdate update) {
		try {
			client.sendToClient(update);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private int indexOf(ConnectionToClient client) {
		for (int i = 0; i < 2; i++) {
			if (players[i] == client) {
				return i;
			}
		}
		return -1;
	}
}
