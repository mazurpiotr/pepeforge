package pepin.pepeforge.gui.itemconfig.rapier;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.inventory.InventoryClickEvent;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.config.setting.ConfigSpec.IceRapier;
import pepin.pepeforge.gui.itemconfig.rapier.IceRapierConfig.Setting;

public final class IceRapierConfigListener {

    private final PepeForgePlugin plugin;

    public IceRapierConfigListener(PepeForgePlugin plugin) {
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
            IceRapier.HIT_SOUND.reset(config);
            plugin.saveConfig();
            return true;
        }
        if (event.getSlot() == IceRapierConfig.HIT_SOUND_SLOT) {
            IceRapier.HIT_SOUND.toggle(config);
            plugin.saveConfig();
            return true;
        }
        for (Setting setting : Setting.values()) {
            if (event.getSlot() == setting.slot) {
                setting.adjust(config, event.isLeftClick());
                plugin.saveConfig();
                return true;
            }
        }
        return false;
    }
}
