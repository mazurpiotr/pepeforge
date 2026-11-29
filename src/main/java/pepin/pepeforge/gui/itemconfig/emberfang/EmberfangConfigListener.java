package pepin.pepeforge.gui.itemconfig.emberfang;

import org.bukkit.event.inventory.InventoryClickEvent;
import pepin.pepeforge.weapons.emberfang.EmberfangSettings;
import pepin.pepeforge.PepeForgePlugin;

public final class EmberfangConfigListener {

    private final PepeForgePlugin plugin;

    public EmberfangConfigListener(PepeForgePlugin plugin) {
        this.plugin = plugin;
    }

    public boolean handleClick(InventoryClickEvent event) {
        if (event.getSlot() == 18) {
            plugin.getConfig().set(
                    EmberfangSettings.FIRE_DAMAGE_CONFIG_PATH,
                    EmberfangSettings.DEFAULT_FIRE_DAMAGE);
        } else if (event.getSlot() == 19) {
            double current = plugin.getConfig().getDouble(
                    EmberfangSettings.FIRE_DAMAGE_CONFIG_PATH,
                    EmberfangSettings.DEFAULT_FIRE_DAMAGE);
            if (!Double.isFinite(current)) {
                current = EmberfangSettings.DEFAULT_FIRE_DAMAGE;
            }
            double change = event.isLeftClick()
                    ? -EmberfangSettings.FIRE_DAMAGE_STEP
                    : EmberfangSettings.FIRE_DAMAGE_STEP;
            double next = Math.max(
                    EmberfangSettings.MIN_FIRE_DAMAGE,
                    Math.min(EmberfangSettings.GUI_MAX_FIRE_DAMAGE, current + change));
            next = Math.round(next / EmberfangSettings.FIRE_DAMAGE_STEP)
                    * EmberfangSettings.FIRE_DAMAGE_STEP;
            plugin.getConfig().set(EmberfangSettings.FIRE_DAMAGE_CONFIG_PATH, next);
        } else {
            return false;
        }

        plugin.saveConfig();
        return true;
    }
}
