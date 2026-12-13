package il.cshaifasweng.OCSFMediatorExample.client;

import org.greenrobot.eventbus.EventBus;

import il.cshaifasweng.OCSFMediatorExample.client.ocsf.AbstractClient;
import il.cshaifasweng.OCSFMediatorExample.entities.GameUpdate;

public class SimpleClient extends AbstractClient {

	private static SimpleClient client = null;

	private SimpleClient(String host, int port) {
		super(host, port);
	}

	@Override
	protected void handleMessageFromServer(Object msg) {
		if (msg instanceof GameUpdate) {
			// the GUI is updated by whoever subscribed to this event (GameController)
			EventBus.getDefault().post(new GameUpdateEvent((GameUpdate) msg));
		}
		else{
			String message = msg.toString();
			System.out.println(message);
		}
	}

	@Override
	protected void connectionException(Exception exception) {
		// called only when the connection was lost, not when we close it ourselves
		EventBus.getDefault().post(new ConnectionLostEvent());
	}

	public static SimpleClient getClient() {
		if (client == null) {
			client = new SimpleClient("localhost", 3000);
		}
		return client;
	}

}
