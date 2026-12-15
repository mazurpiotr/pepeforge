package pepin.pepeforge.gui.itemconfig.rapier;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.inventory.InventoryClickEvent;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.config.setting.ConfigSpec.Rapier;
import pepin.pepeforge.gui.itemconfig.rapier.RapierConfig.Setting;

public final class RapierConfigListener {

    private final PepeForgePlugin plugin;

    public RapierConfigListener(PepeForgePlugin plugin) {
        this.plugin = plugin;
    }

    public boolean handleClick(InventoryClickEvent event) {
        if (!event.isLeftClick() && !event.isRightClick()) {
            return false;
        }
        FileConfiguration config = plugin.getConfig();
        if (event.getSlot() == 18) {
            for (Setting setting : Setting.values()) {
                setting.setting.reset(config);
            }
            Rapier.FRONTAL_BONUS_ENABLED.reset(config);
            plugin.saveConfig();
            return true;
        }
        if (event.getSlot() == 13) {
            Rapier.FRONTAL_BONUS_ENABLED.toggle(config);
            plugin.saveConfig();
            return true;
        }
        for (Setting setting : Setting.values()) {
            if (event.getSlot() == setting.slot) {
                setting.setting.adjust(config, event.isLeftClick());
                plugin.saveConfig();
                return true;
            }
        }
        return false;
    }
}
