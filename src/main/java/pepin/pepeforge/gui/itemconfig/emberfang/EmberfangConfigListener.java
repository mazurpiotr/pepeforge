package pepin.pepeforge.gui.itemconfig.emberfang;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.inventory.InventoryClickEvent;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.config.setting.ConfigSpec.Emberfang;

public final class EmberfangConfigListener {

    private final PepeForgePlugin plugin;

    public EmberfangConfigListener(PepeForgePlugin plugin) {
        this.plugin = plugin;
    }

    public boolean handleClick(InventoryClickEvent event) {
        FileConfiguration config = plugin.getConfig();
        switch (event.getSlot()) {
            case 18 -> {
                Emberfang.FIRE_DAMAGE.reset(config);
                Emberfang.IGNITE_CHANCE.reset(config);
                Emberfang.TWO_HANDED.reset(config);
            }
            case 19 -> Emberfang.FIRE_DAMAGE.adjust(config, event.isLeftClick());
            case 20 -> Emberfang.IGNITE_CHANCE.adjust(config, event.isLeftClick());
            case 21 -> Emberfang.TWO_HANDED.toggle(config);
            default -> {
                return false;
            }
        }
        plugin.saveConfig();
        return true;
    }
}
