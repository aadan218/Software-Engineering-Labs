package il.cshaifasweng.OCSFMediatorExample.client;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;
    private static Stage stage;
    private static Object currentController;
    private static List<String> startArgs;

    @Override
    public void start(Stage stage) throws IOException {
    	App.stage = stage;
    	EventBus.getDefault().register(this);
    	startArgs = getParameters().getRaw();
        scene = new Scene(loadFXML("connect"), 520, 600);
        scene.getStylesheets().add(App.class.getResource("style.css").toExternalForm());
        stage.setTitle("Tic Tac Toe");
        stage.setScene(scene);
        stage.show();
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    static void setTitle(String title) {
        stage.setTitle(title);
    }

    // host and port given on the command line (optional), e.g. "localhost 3000"
    static List<String> getStartArgs() {
        return startArgs;
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        Parent root = fxmlLoader.load();
        // the old screen should not get events anymore
        if (currentController != null && EventBus.getDefault().isRegistered(currentController)) {
            EventBus.getDefault().unregister(currentController);
        }
        currentController = fxmlLoader.getController();
        return root;
    }

    @Override
	public void stop() throws Exception {
    	EventBus.getDefault().unregister(this);
    	SimpleClient client = SimpleClient.getClient();
    	if (client.isConnected()) {
    		client.sendToServer("#leave");
    		client.closeConnection();
    	}
		super.stop();
	}

    @Subscribe
    public void onConnectionLost(ConnectionLostEvent event) {
    	Platform.runLater(() -> {
    		Alert alert = new Alert(AlertType.ERROR, "The connection to the server was lost.");
    		alert.setHeaderText("Disconnected");
    		alert.show();
    		try {
    			setTitle("Tic Tac Toe");
    			setRoot("connect");
    		} catch (IOException e) {
    			e.printStackTrace();
    		}
    	});
    }

	public static void main(String[] args) {
        launch(args);
    }

}
