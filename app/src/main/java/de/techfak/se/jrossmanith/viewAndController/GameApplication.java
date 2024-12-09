package de.techfak.se.jrossmanith.viewAndController;
import android.app.Application;

import de.techfak.se.jrossmanith.model.Player;

public class GameApplication extends Application {
    private Player player;

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }
}
