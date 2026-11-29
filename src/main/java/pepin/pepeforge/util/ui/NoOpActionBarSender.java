package pepin.pepeforge.util.ui;

import org.bukkit.entity.Player;

/**
 * Action bar sender used when the server exposes neither the Adventure nor the Spigot chat API,
 * for example on plain CraftBukkit.
 */
public final class NoOpActionBarSender implements ActionBarSender {

    @Override
    public void send(Player player, String message) {
    }

    @Override
    public void sendEmpty(Player player) {
    }
}
