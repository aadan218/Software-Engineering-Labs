package il.cshaifasweng.OCSFMediatorExample.client;

import java.io.IOException;
import java.util.List;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * First screen - the user enters the server IP and port.
 */
public class ConnectController {

    @FXML
    private TextField hostField;

    @FXML
    private TextField portField;

    @FXML
    private Button connectButton;

    @FXML
    private Label messageLabel;

    @FXML
    void initialize() {
        List<String> args = App.getStartArgs();
        if (args != null && args.size() >= 1) {
            hostField.setText(args.get(0));
        }
        if (args != null && args.size() >= 2) {
            portField.setText(args.get(1));
        }
    }

    @FXML
    void connect(ActionEvent event) {
        String host = hostField.getText().trim();
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException e) {
            showError("The port must be a number");
            return;
        }
        if (host.isEmpty()) {
            showError("Please enter the server IP");
            return;
        }

        connectButton.setDisable(true);
        messageLabel.getStyleClass().remove("error");
        messageLabel.setText("Connecting to " + host + ":" + port + "...");

        // a wrong IP can block for a while, so we don't connect on the GUI thread
        Thread connectThread = new Thread(() -> {
            try {
                SimpleClient client = SimpleClient.getClient();
                client.setHost(host);
                client.setPort(port);
                client.openConnection();
                Platform.runLater(() -> {
                    try {
                        App.setRoot("game");
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                });
            } catch (IOException e) {
                Platform.runLater(() -> {
                    showError("Could not connect to " + host + ":" + port
                            + "\nMake sure the server is running and the IP and port are correct.");
                    connectButton.setDisable(false);
                });
            }
        });
        connectThread.setDaemon(true);
        connectThread.start();
    }

    private void showError(String text) {
        if (!messageLabel.getStyleClass().contains("error")) {
            messageLabel.getStyleClass().add("error");
        }
        messageLabel.setText(text);
    }
}
