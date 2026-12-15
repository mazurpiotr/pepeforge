package pepin.pepeforge.gui.itemconfig.emberfang;

import java.util.List;

import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.config.setting.ConfigSpec.Emberfang;
import pepin.pepeforge.gui.ConfigText;
import pepin.pepeforge.gui.itemconfig.SettingButtons;

public final class EmberfangConfig {

    private final PepeForgePlugin plugin;
    private final ConfigText text;

    public EmberfangConfig(PepeForgePlugin plugin, ConfigText text) {
        this.plugin = plugin;
        this.text = text;
    }

    public void build(Inventory inventory) {
        SettingButtons buttons = new SettingButtons(text, plugin.getConfig());
        inventory.setItem(18, buttons.reset(text.config("emberfang.reset.title"),
                List.of(text.config("emberfang.reset.lore"))));
        inventory.setItem(19, buttons.number(Material.MAGMA_CREAM,
                text.config("emberfang.settings.fire_damage.name"), Emberfang.FIRE_DAMAGE,
                value -> text.unit("hp", ConfigText.number(value))));
        inventory.setItem(20, buttons.number(Material.FLINT_AND_STEEL,
                text.config("emberfang.settings.ignite_chance.name"), Emberfang.IGNITE_CHANCE,
                value -> text.unit("percent", ConfigText.number(value)),
                List.of(text.config("emberfang.settings.ignite_chance.description"))));
        inventory.setItem(21, buttons.twoHanded(Emberfang.TWO_HANDED));
    }
}
