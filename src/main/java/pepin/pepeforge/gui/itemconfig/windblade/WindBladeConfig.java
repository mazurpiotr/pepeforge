package pepin.pepeforge.gui.itemconfig.windblade;

import java.util.List;

import org.bukkit.inventory.Inventory;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.config.setting.ConfigSpec.WindBlade;
import pepin.pepeforge.gui.ConfigIconography;
import pepin.pepeforge.gui.ConfigText;
import pepin.pepeforge.gui.itemconfig.SettingButtons;

public class WindBladeConfig {

    private final PepeForgePlugin plugin;
    private final ConfigText text;

    public WindBladeConfig(PepeForgePlugin plugin, ConfigText text) {
        this.plugin = plugin;
        this.text = text;
    }

    /** Builds the shared settings into slots 18-21 of a section placed at {@code offset}. */
    public void build(Inventory inventory, int offset) {
        SettingButtons buttons = new SettingButtons(text, plugin.getConfig());
        inventory.setItem(offset + 18, buttons.reset(text.config("wind_blade.reset.title"),
                List.of(text.config("wind_blade.reset.lore"))));
        inventory.setItem(offset + 19, buttons.number(ConfigIconography.COOLDOWN, name("dash_cooldown"),
                WindBlade.DASH_COOLDOWN, millis -> text.unit("seconds", millis / 1000.0D)));
        inventory.setItem(offset + 20, buttons.number(ConfigIconography.STRENGTH, name("dash_strength"),
                WindBlade.DASH_STRENGTH, text::number));
        inventory.setItem(offset + 21, buttons.toggle(ConfigIconography.TOGGLE, name("dash_while_gliding"),
                WindBlade.DASH_WHILE_GLIDING,
                List.of(text.config("wind_blade.settings.dash_while_gliding.description"))));
    }

    private String name(String setting) {
        return text.config("wind_blade.settings." + setting + ".name");
    }
}
