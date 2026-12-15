package pepin.pepeforge.gui.itemconfig.obsidianglaive;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.inventory.InventoryClickEvent;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.config.setting.ConfigSpec.ObsidianGlaive;
import pepin.pepeforge.weapons.obsidianglaive.ObsidianGlaiveSettings;

public final class ObsidianGlaiveConfigListener {

    private final PepeForgePlugin plugin;

    public ObsidianGlaiveConfigListener(PepeForgePlugin plugin) {
        this.plugin = plugin;
    }

    public boolean handleClick(InventoryClickEvent event) {
        FileConfiguration config = plugin.getConfig();
        switch (event.getSlot()) {
            case 18 -> {
                if (ObsidianGlaiveSettings.fromConfig(config).equals(ObsidianGlaiveSettings.DEFAULTS)) {
                    return false;
                }
                ObsidianGlaive.DAMAGE.reset(config);
                ObsidianGlaive.STAB_ENABLED.reset(config);
                ObsidianGlaive.STAB_LIFT_ENABLED.reset(config);
                ObsidianGlaive.TWO_HANDED.reset(config);
            }
            case 19 -> {
                if (!ObsidianGlaive.DAMAGE.adjust(config, event.isLeftClick())) {
                    return false;
                }
            }
            case 20 -> ObsidianGlaive.STAB_ENABLED.toggle(config);
            case 21 -> ObsidianGlaive.STAB_LIFT_ENABLED.toggle(config);
            case 22 -> ObsidianGlaive.TWO_HANDED.toggle(config);
            default -> {
                return false;
            }
        }
        plugin.saveConfig();
        return true;
    }
}
