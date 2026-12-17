package pepin.pepeforge.gui.itemconfig.rapier;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.inventory.InventoryClickEvent;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.config.setting.ConfigSpec.Rapier;
import pepin.pepeforge.gui.itemconfig.rapier.RapierConfig.Damage;
import pepin.pepeforge.gui.itemconfig.rapier.RapierConfig.Setting;

public final class RapierConfigListener {

    private final PepeForgePlugin plugin;

    public RapierConfigListener(PepeForgePlugin plugin) {
        this.plugin = plugin;
    }

    /** Handles a click on the shared section; {@code slot} is relative to the section offset. */
    public boolean handleClick(InventoryClickEvent event, int slot) {
        if (!event.isLeftClick() && !event.isRightClick()) {
            return false;
        }
        FileConfiguration config = plugin.getConfig();
        if (slot == RapierConfig.RESET_SLOT) {
            for (Setting setting : Setting.values()) {
                setting.setting.reset(config);
            }
            for (Damage damage : Damage.values()) {
                damage.setting.reset(config);
            }
            Rapier.FRONTAL_BONUS_ENABLED.reset(config);
            plugin.saveConfig();
            return true;
        }
        if (slot == RapierConfig.FRONTAL_BONUS_SLOT) {
            Rapier.FRONTAL_BONUS_ENABLED.toggle(config);
            plugin.saveConfig();
            return true;
        }
        for (Setting setting : Setting.values()) {
            if (slot == setting.slot) {
                setting.setting.adjust(config, event.isLeftClick());
                plugin.saveConfig();
                return true;
            }
        }
        return false;
    }

    /** Handles a click on the damage button of one rapier tier. */
    public boolean handleDamageClick(InventoryClickEvent event, String tierId) {
        if (!event.isLeftClick() && !event.isRightClick()) {
            return false;
        }
        Damage.of(tierId).setting.adjust(plugin.getConfig(), event.isLeftClick());
        plugin.saveConfig();
        return true;
    }
}
