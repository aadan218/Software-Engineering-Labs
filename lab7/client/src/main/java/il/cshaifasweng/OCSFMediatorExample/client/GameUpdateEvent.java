package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.entities.GameUpdate;

public class GameUpdateEvent {
	private GameUpdate update;

	public GameUpdateEvent(GameUpdate update) {
		this.update = update;
	}

	public GameUpdate getUpdate() {
		return update;
	}
}
