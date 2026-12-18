package pepin.pepeforge.gui.itemconfig.stormcleaver;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.inventory.InventoryClickEvent;

import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.config.setting.ConfigSpec.Stormcleaver;

public class StormcleaverConfigListener {

    private final PepeForgePlugin plugin;

    public StormcleaverConfigListener(PepeForgePlugin plugin) {
        this.plugin = plugin;
    }

    public boolean handleClick(InventoryClickEvent event) {
        FileConfiguration config = plugin.getConfig();
        switch (event.getSlot()) {
            case 18 -> {
                Stormcleaver.CHARGES_REQUIRED.reset(config);
                Stormcleaver.JUMP_VELOCITY_MULTIPLIER.reset(config);
                Stormcleaver.CHARGE_DECAY_INTERVAL.reset(config);
            }
            case 19 -> Stormcleaver.CHARGES_REQUIRED.adjust(config, event.isLeftClick());
            case 20 -> Stormcleaver.JUMP_VELOCITY_MULTIPLIER.adjust(config, event.isLeftClick());
            case 21 -> Stormcleaver.CHARGE_DECAY_INTERVAL.adjust(config, event.isLeftClick());
            default -> {
                return false;
            }
        }
        plugin.saveConfig();
        return true;
    }
}
