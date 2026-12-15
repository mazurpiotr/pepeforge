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

    public boolean handleClick(InventoryClickEvent event) {
        FileConfiguration config = plugin.getConfig();
        switch (event.getSlot()) {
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
