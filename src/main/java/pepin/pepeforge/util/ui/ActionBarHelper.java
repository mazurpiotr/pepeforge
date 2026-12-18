package pepin.pepeforge.util.ui;

import org.bukkit.entity.Player;
import pepin.pepeforge.util.env.AdventureReflect;

import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class ActionBarHelper {

    static final String ADVENTURE_SENDER_CLASS = "pepin.pepeforge.util.ui.AdventureActionBarSenderImpl";
    static final String SPIGOT_SENDER_CLASS = "pepin.pepeforge.util.ui.SpigotActionBarSenderImpl";
    static final String SPIGOT_PLAYER_CLASS = "org.bukkit.entity.Player$Spigot";
    static final String BUNGEE_COMPONENT_CLASS = "net.md_5.bungee.api.chat.BaseComponent";

    private static final Logger LOGGER = Logger.getLogger("PepeForge");
    private static final ActionBarSender SENDER =
            selectSender(AdventureReflect.isSupported(), ActionBarHelper::isClassPresent);

    private ActionBarHelper() {
    }

    /**
     * Sends an action bar message to the player.
     * Uses the Adventure API if supported (Paper/Folia), otherwise the Spigot chat API (Spigot).
     * On servers without either API (plain CraftBukkit) the call is a no-op.
     */
    public static void showActionBar(Player player, String message) {
        if (message == null || message.isEmpty()) {
            SENDER.sendEmpty(player);
        } else {
            SENDER.send(player, message);
        }
    }

    /**
     * Builds a string-based ASCII progress bar using '&a' and '&8' colors.
     * Length is fixed to 20 characters by default.
     *
     * @param progress value from 0.0 to 1.0
     * @return colored legacy string representing the progress bar
     */
    public static String buildProgressBar(double progress) {
        int filled = (int) Math.round(progress * 20);
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < 20; i++) {
            bar.append(i < filled ? "&a|" : "&8|");
        }
        return bar.toString();
    }

    /**
     * Selects the action bar sender for the current platform. Implementations are loaded reflectively so that
     * this class stays loadable when the optional Adventure or BungeeCord chat classes are absent.
     */
    static ActionBarSender selectSender(boolean adventureSupported, Predicate<String> classPresent) {
        if (adventureSupported) {
            ActionBarSender adventure = instantiate(ADVENTURE_SENDER_CLASS);
            if (adventure != null) {
                return adventure;
            }
        }
        if (classPresent.test(SPIGOT_PLAYER_CLASS) && classPresent.test(BUNGEE_COMPONENT_CLASS)) {
            ActionBarSender spigot = instantiate(SPIGOT_SENDER_CLASS);
            if (spigot != null) {
                return spigot;
            }
        }
        LOGGER.info("Action bar API is not available on this server; action-bar feedback is disabled.");
        return new NoOpActionBarSender();
    }

    private static ActionBarSender instantiate(String className) {
        try {
            return (ActionBarSender) Class.forName(className).getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException | LinkageError error) {
            LOGGER.log(Level.WARNING, "Could not initialize action bar sender " + className + ".", error);
            return null;
        }
    }

    private static boolean isClassPresent(String className) {
        try {
            Class.forName(className, false, ActionBarHelper.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException | LinkageError error) {
            return false;
        }
    }
}
