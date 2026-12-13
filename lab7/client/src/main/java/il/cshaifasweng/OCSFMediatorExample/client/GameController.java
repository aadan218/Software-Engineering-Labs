package il.cshaifasweng.OCSFMediatorExample.client;

import java.io.IOException;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import il.cshaifasweng.OCSFMediatorExample.entities.GameUpdate;
import il.cshaifasweng.OCSFMediatorExample.entities.Move;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

/**
 * Game screen. Sends moves to the server and draws the board
 * whenever a GameUpdateEvent arrives through the EventBus.
 */
public class GameController {

    @FXML
    private Label symbolLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private GridPane boardGrid;

    @FXML
    private Button playAgainButton;

    private final Button[][] cells = new Button[3][3];
    private char mySymbol = GameUpdate.EMPTY;
    private char turn = GameUpdate.EMPTY;
    private boolean gameRunning = false;

    @FXML
    void initialize() {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                Button cell = new Button();
                cell.getStyleClass().add("cell");
                cell.setPrefSize(110, 110);
                cell.setMinSize(110, 110);
                final int r = row, c = col;
                cell.setOnAction(e -> cellClicked(r, c));
                boardGrid.add(cell, col, row);
                cells[row][col] = cell;
            }
        }
        playAgainButton.setVisible(false);
        statusLabel.setText("Joining the game...");
        setBoardEnabled(false);

        EventBus.getDefault().register(this);
        send("#join");
    }

    private void cellClicked(int row, int col) {
        if (!isMyTurn() || !cells[row][col].getText().isEmpty()) {
            return;
        }
        // block more clicks until the server answers
        setBoardEnabled(false);
        send(new Move(row, col));
    }

    @FXML
    void playAgain(ActionEvent event) {
        playAgainButton.setDisable(true);
        send("#rematch");
    }

    @Subscribe
    public void onGameUpdate(GameUpdateEvent event) {
        GameUpdate update = event.getUpdate();
        // EventBus calls us on the client thread, the GUI must be changed on the JavaFX thread
        Platform.runLater(() -> showUpdate(update));
    }

    private void showUpdate(GameUpdate update) {
        switch (update.getType()) {
            case WAITING:
            case OPPONENT_LEFT:
                gameRunning = false;
                mySymbol = GameUpdate.EMPTY;
                clearBoard();
                setBoardEnabled(false);
                playAgainButton.setVisible(false);
                symbolLabel.setText("Waiting room");
                statusLabel.setText(update.getText());
                App.setTitle("Tic Tac Toe");
                break;

            case GAME_START:
                gameRunning = true;
                mySymbol = update.getMySymbol();
                symbolLabel.setText("You are " + mySymbol);
                App.setTitle("Tic Tac Toe - Player " + mySymbol);
                playAgainButton.setVisible(false);
                playAgainButton.setDisable(false);
                clearBoard();
                showBoard(update);
                showTurn(update);
                break;

            case MOVE:
                showBoard(update);
                showTurn(update);
                break;

            case GAME_OVER:
                gameRunning = false;
                showBoard(update);
                markWinLine(update.getWinLine());
                setBoardEnabled(false);
                char winner = update.getWinner();
                if (winner == GameUpdate.DRAW) {
                    statusLabel.setText("It's a draw!");
                } else if (winner == mySymbol) {
                    statusLabel.setText("You won!");
                } else {
                    statusLabel.setText("You lost - " + winner + " won");
                }
                playAgainButton.setDisable(false);
                playAgainButton.setVisible(true);
                break;

            case INVALID_MOVE:
                statusLabel.setText(update.getText());
                setBoardEnabled(isMyTurn());
                break;

            case REMATCH_WAITING:
                statusLabel.setText(update.getText());
                break;

            case REMATCH_REQUEST:
                statusLabel.setText(update.getText() + " - press \"Play again\"");
                break;

            case GAME_FULL:
                symbolLabel.setText("Game is full");
                statusLabel.setText(update.getText());
                setBoardEnabled(false);
                break;
        }
    }

    private void showBoard(GameUpdate update) {
        char[][] board = update.getBoard();
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                Button cell = cells[row][col];
                char symbol = board[row][col];
                cell.getStyleClass().removeAll("x", "o");
                if (symbol == GameUpdate.EMPTY) {
                    cell.setText("");
                } else {
                    cell.setText(String.valueOf(symbol));
                    cell.getStyleClass().add(symbol == 'X' ? "x" : "o");
                }
            }
        }
    }

    private void showTurn(GameUpdate update) {
        turn = update.getTurn();
        if (isMyTurn()) {
            statusLabel.setText("Your turn");
        } else {
            statusLabel.setText("Waiting for " + turn + " to play...");
        }
        setBoardEnabled(isMyTurn());
    }

    private void markWinLine(int[] line) {
        if (line == null) {
            return;
        }
        for (int index : line) {
            cells[index / 3][index % 3].getStyleClass().add("win");
        }
    }

    private void clearBoard() {
        for (Button[] row : cells) {
            for (Button cell : row) {
                cell.setText("");
                cell.getStyleClass().removeAll("x", "o", "win");
            }
        }
    }

    private boolean isMyTurn() {
        return gameRunning && turn == mySymbol;
    }

    private void setBoardEnabled(boolean enabled) {
        boardGrid.setDisable(!enabled);
    }

    private void send(Object msg) {
        try {
            SimpleClient.getClient().sendToServer(msg);
        } catch (IOException e) {
            statusLabel.setText("Could not send to the server");
            e.printStackTrace();
        }
    }
}
