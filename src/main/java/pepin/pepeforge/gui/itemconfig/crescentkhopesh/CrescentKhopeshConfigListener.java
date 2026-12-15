package pepin.pepeforge.gui.itemconfig.crescentkhopesh;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.inventory.InventoryClickEvent;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.config.setting.ConfigSpec.CrescentKhopesh;
import pepin.pepeforge.gui.itemconfig.crescentkhopesh.CrescentKhopeshConfig.Setting;
import pepin.pepeforge.weapons.crescentkhopesh.CrescentKhopeshSettings;
import pepin.pepeforge.weapons.crescentkhopesh.MoonstrikeMode;

public final class CrescentKhopeshConfigListener {

    private final PepeForgePlugin plugin;

    public CrescentKhopeshConfigListener(PepeForgePlugin plugin) {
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
            CrescentKhopesh.MOONSTRIKE_MODE.reset(config);
            plugin.saveConfig();
            return true;
        }
        MoonstrikeMode mode = CrescentKhopeshSettings.fromConfig(config).mode();
        if (event.getSlot() == 24) {
            config.set(CrescentKhopesh.MOONSTRIKE_MODE.path(),
                    (mode == MoonstrikeMode.SWEEP ? MoonstrikeMode.WAVE : MoonstrikeMode.SWEEP).name());
            plugin.saveConfig();
            return true;
        }
        for (Setting setting : Setting.values()) {
            if (event.getSlot() == setting.slot && setting.isAvailable(mode)) {
                setting.setting.adjust(config, event.isLeftClick());
                plugin.saveConfig();
                return true;
            }
        }
        return false;
    }
}
