package pepin.pepeforge.gui.itemconfig.obsidianglaive;

import java.util.List;

import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.config.setting.ConfigSpec.ObsidianGlaive;
import pepin.pepeforge.gui.ConfigText;
import pepin.pepeforge.gui.itemconfig.SettingButtons;

public final class ObsidianGlaiveConfig {

    private final PepeForgePlugin plugin;
    private final ConfigText text;

    public ObsidianGlaiveConfig(PepeForgePlugin plugin, ConfigText text) {
        this.plugin = plugin;
        this.text = text;
    }

    public void build(Inventory inventory) {
        SettingButtons buttons = new SettingButtons(text, plugin.getConfig());
        inventory.setItem(18, buttons.reset(text.config("obsidian_glaive.reset.title"),
                List.of(text.config("obsidian_glaive.reset.lore"))));
        inventory.setItem(19, buttons.number(Material.DIAMOND_SWORD,
                text.config("obsidian_glaive.settings.damage.name"), ObsidianGlaive.DAMAGE,
                value -> text.unit("hp", ConfigText.number(value))));
        inventory.setItem(20, buttons.stateToggle(text.config("obsidian_glaive.settings.stab.name"),
                ObsidianGlaive.STAB_ENABLED, List.of(text.config("obsidian_glaive.settings.stab.description"))));
        inventory.setItem(21, buttons.stateToggle(text.config("obsidian_glaive.settings.stab_lift.name"),
                ObsidianGlaive.STAB_LIFT_ENABLED,
                List.of(text.config("obsidian_glaive.settings.stab_lift.description"))));
        inventory.setItem(22, buttons.twoHanded(ObsidianGlaive.TWO_HANDED));
    }
}
