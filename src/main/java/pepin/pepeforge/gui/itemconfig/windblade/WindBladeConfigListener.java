package pepin.pepeforge.gui.itemconfig.windblade;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.inventory.InventoryClickEvent;

import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.config.setting.ConfigSpec.WindBlade;

public class WindBladeConfigListener {

    private final PepeForgePlugin plugin;

    public WindBladeConfigListener(PepeForgePlugin plugin) {
        this.plugin = plugin;
    }

    /** Handles a click on the shared section; {@code slot} is relative to the section offset. */
    public boolean handleClick(InventoryClickEvent event, int slot) {
        FileConfiguration config = plugin.getConfig();
        switch (slot) {
            case 18 -> {
                WindBlade.DASH_COOLDOWN.reset(config);
                WindBlade.DASH_STRENGTH.reset(config);
                WindBlade.DASH_WHILE_GLIDING.reset(config);
            }
            case 19 -> WindBlade.DASH_COOLDOWN.adjust(config, event.isLeftClick());
            case 20 -> WindBlade.DASH_STRENGTH.adjust(config, event.isLeftClick());
            case 21 -> WindBlade.DASH_WHILE_GLIDING.toggle(config);
            default -> {
                return false;
            }
        }
        plugin.saveConfig();
        return true;
    }
}
