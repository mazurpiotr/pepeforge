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

    public void build(Inventory inventory) {
        SettingButtons buttons = new SettingButtons(text, plugin.getConfig());
        inventory.setItem(18, buttons.reset(text.config("wind_blade.reset.title"),
                List.of(text.config("wind_blade.reset.lore"))));
        inventory.setItem(19, buttons.number(ConfigIconography.COOLDOWN, name("dash_cooldown"),
                WindBlade.DASH_COOLDOWN, millis -> text.unit("seconds", ConfigText.number(millis / 1000.0D))));
        inventory.setItem(20, buttons.number(ConfigIconography.STRENGTH, name("dash_strength"),
                WindBlade.DASH_STRENGTH, ConfigText::number));
        inventory.setItem(21, buttons.toggle(ConfigIconography.TOGGLE, name("dash_while_gliding"),
                WindBlade.DASH_WHILE_GLIDING,
                List.of(text.config("wind_blade.settings.dash_while_gliding.description"))));
    }

    private String name(String setting) {
        return text.config("wind_blade.settings." + setting + ".name");
    }
}
