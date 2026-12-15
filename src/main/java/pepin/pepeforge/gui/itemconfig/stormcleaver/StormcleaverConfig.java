package pepin.pepeforge.gui.itemconfig.stormcleaver;

import java.util.List;

import org.bukkit.inventory.Inventory;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.config.setting.ConfigSpec.Stormcleaver;
import pepin.pepeforge.gui.ConfigIconography;
import pepin.pepeforge.gui.ConfigText;
import pepin.pepeforge.gui.itemconfig.SettingButtons;

public class StormcleaverConfig {

    private final PepeForgePlugin plugin;
    private final ConfigText text;

    public StormcleaverConfig(PepeForgePlugin plugin, ConfigText text) {
        this.plugin = plugin;
        this.text = text;
    }

    public void build(Inventory inventory) {
        SettingButtons buttons = new SettingButtons(text, plugin.getConfig());
        inventory.setItem(18, buttons.reset(text.config("stormcleaver.reset.title"),
                List.of(text.config("stormcleaver.reset.lore"))));
        inventory.setItem(19, buttons.number(ConfigIconography.CHARGES, name("charges_required"),
                Stormcleaver.CHARGES_REQUIRED, ConfigText::number));
        inventory.setItem(20, buttons.number(ConfigIconography.STRENGTH, name("jump_multiplier"),
                Stormcleaver.JUMP_VELOCITY_MULTIPLIER, ConfigText::number));
        inventory.setItem(21, buttons.number(ConfigIconography.DECAY, name("charge_decay"),
                Stormcleaver.CHARGE_DECAY_INTERVAL,
                ticks -> text.secondsAndTicks(ConfigText.number(ticks / 20.0D), ConfigText.number(ticks))));
    }

    private String name(String setting) {
        return text.config("stormcleaver.settings." + setting + ".name");
    }
}
