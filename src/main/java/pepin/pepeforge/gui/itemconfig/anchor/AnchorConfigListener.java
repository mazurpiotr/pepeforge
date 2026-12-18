package pepin.pepeforge.gui.itemconfig.anchor;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.inventory.InventoryClickEvent;

import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.config.setting.ConfigSpec.Anchor;

public class AnchorConfigListener {

    private final PepeForgePlugin plugin;

    public AnchorConfigListener(PepeForgePlugin plugin) {
        this.plugin = plugin;
    }

    public boolean handleClick(InventoryClickEvent event) {
        FileConfiguration config = plugin.getConfig();
        boolean decrease = event.isLeftClick();
        switch (event.getSlot()) {
            case 18 -> {
                Anchor.ABILITY_COOLDOWN.reset(config);
                Anchor.SNARE_DURATION.reset(config);
                Anchor.SNARE_COOLDOWN.reset(config);
                Anchor.ABILITY_RANGE.reset(config);
                Anchor.SNARE_ENABLED.reset(config);
                Anchor.HOOK_ENABLED.reset(config);
            }
            case 19 -> Anchor.HOOK_ENABLED.toggle(config);
            case 20 -> Anchor.ABILITY_COOLDOWN.adjust(config, decrease);
            case 21 -> Anchor.ABILITY_RANGE.adjust(config, decrease);
            case 23 -> Anchor.SNARE_ENABLED.toggle(config);
            case 24 -> Anchor.SNARE_DURATION.adjust(config, decrease);
            case 25 -> Anchor.SNARE_COOLDOWN.adjust(config, decrease);
            default -> {
                return false;
            }
        }
        plugin.saveConfig();
        return true;
    }
}
