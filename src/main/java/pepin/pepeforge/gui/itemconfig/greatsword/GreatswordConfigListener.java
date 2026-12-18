package pepin.pepeforge.gui.itemconfig.greatsword;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.inventory.InventoryClickEvent;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.config.setting.ConfigSpec.Greatsword;
import pepin.pepeforge.weapons.greatsword.GreatswordMomentumMode;

public final class GreatswordConfigListener {

    private final PepeForgePlugin plugin;

    public GreatswordConfigListener(PepeForgePlugin plugin) {
        this.plugin = plugin;
    }

    /** Handles a click on the shared section; {@code slot} is relative to the section offset. */
    public boolean handleClick(InventoryClickEvent event, int slot) {
        FileConfiguration config = plugin.getConfig();
        switch (slot) {
            case 18 -> {
                Greatsword.PROJECTILE_KNOCKBACK_IMMUNITY.reset(config);
                Greatsword.MICRO_DASH_ENABLED.reset(config);
                Greatsword.MICRO_DASH_STRENGTH.reset(config);
                Greatsword.MOMENTUM_MODE.reset(config);
                Greatsword.MOMENTUM_IDLE_TICKS.reset(config);
                Greatsword.MOMENTUM_CUE_ENABLED.reset(config);
                Greatsword.TWO_HANDED.reset(config);
            }
            case 19 -> Greatsword.PROJECTILE_KNOCKBACK_IMMUNITY.toggle(config);
            case 20 -> Greatsword.MICRO_DASH_ENABLED.toggle(config);
            case 21 -> Greatsword.MICRO_DASH_STRENGTH.adjust(config, event.isLeftClick());
            case 22 -> config.set(Greatsword.MOMENTUM_MODE.path(),
                    GreatswordConfig.configuredMode(config).next().name());
            case 23 -> {
                if (GreatswordConfig.configuredMode(config) != GreatswordMomentumMode.CONTINUOUS) {
                    return false;
                }
                Greatsword.MOMENTUM_IDLE_TICKS.adjust(config, event.isLeftClick());
            }
            case 24 -> Greatsword.MOMENTUM_CUE_ENABLED.toggle(config);
            case 25 -> Greatsword.TWO_HANDED.toggle(config);
            default -> {
                return false;
            }
        }
        plugin.saveConfig();
        return true;
    }
}
