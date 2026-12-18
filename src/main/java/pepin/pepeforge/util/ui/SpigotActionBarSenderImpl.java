package pepin.pepeforge.util.ui;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;
import pepin.pepeforge.util.ColorUtil;

/**
 * Spigot chat API sender. Load only through {@link ActionBarHelper}, which checks that the
 * BungeeCord chat classes and {@code Player.Spigot} are available first.
 */
public final class SpigotActionBarSenderImpl implements ActionBarSender {

    @Override
    public void send(Player player, String message) {
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(ColorUtil.translate(message)));
    }

    @Override
    public void sendEmpty(Player player) {
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(""));
    }
}
