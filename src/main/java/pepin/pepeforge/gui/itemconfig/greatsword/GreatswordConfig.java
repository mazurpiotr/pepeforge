package pepin.pepeforge.gui.itemconfig.greatsword;

import java.util.List;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.config.setting.ConfigSpec.Greatsword;
import pepin.pepeforge.gui.ConfigIconography;
import pepin.pepeforge.gui.ConfigText;
import pepin.pepeforge.gui.itemconfig.SettingButtons;
import pepin.pepeforge.weapons.greatsword.GreatswordDefinition;
import pepin.pepeforge.weapons.greatsword.GreatswordMomentumMode;

public final class GreatswordConfig {

    private final PepeForgePlugin plugin;
    private final ConfigText text;

    public GreatswordConfig(PepeForgePlugin plugin, ConfigText text) {
        this.plugin = plugin;
        this.text = text;
    }

    /** Builds the shared settings into slots 18-25 of a section placed at {@code offset}. */
    public void build(Inventory inventory, int offset) {
        SettingButtons buttons = new SettingButtons(text, plugin.getConfig());
        inventory.setItem(offset + 18, buttons.reset(text.config("greatsword.reset.title"),
                List.of(text.config("greatsword.reset.lore"))));
        inventory.setItem(offset + 19, buttons.toggle(ConfigIconography.TOGGLE, name("projectile_immunity"),
                Greatsword.PROJECTILE_KNOCKBACK_IMMUNITY, List.of()));
        inventory.setItem(offset + 20, buttons.toggle(ConfigIconography.TOGGLE, name("micro_dash"),
                Greatsword.MICRO_DASH_ENABLED, List.of()));
        inventory.setItem(offset + 21, buttons.number(ConfigIconography.STRENGTH, name("micro_dash_strength"),
                Greatsword.MICRO_DASH_STRENGTH, text::number));

        GreatswordMomentumMode mode = configuredMode(plugin.getConfig());
        inventory.setItem(offset + 22, SettingButtons.button(new ItemStack(ConfigIconography.TOGGLE),
                text.setting(name("momentum_mode"), mode.name()),
                List.of(text.config("greatsword.settings.momentum_mode.window"),
                        text.config("greatsword.settings.momentum_mode.continuous"),
                        text.defaultValue(Greatsword.MOMENTUM_MODE.defaultValue()),
                        text.common("click_switch"))));

        inventory.setItem(offset + 23, null);
        if (mode == GreatswordMomentumMode.CONTINUOUS) {
            inventory.setItem(offset + 23, buttons.number(ConfigIconography.DECAY, name("momentum_idle"),
                    Greatsword.MOMENTUM_IDLE_TICKS, ticks -> text.unit("ticks", ticks)));
        }
        inventory.setItem(offset + 24, buttons.toggle(ConfigIconography.TOGGLE, name("momentum_cue"),
                Greatsword.MOMENTUM_CUE_ENABLED,
                List.of(text.config("greatsword.settings.momentum_cue.description"))));
        inventory.setItem(offset + 25, buttons.twoHanded(Greatsword.TWO_HANDED));
    }

    /** Returns the configured mode, showing the default for unknown values as the module does. */
    public static GreatswordMomentumMode configuredMode(FileConfiguration config) {
        GreatswordMomentumMode mode = GreatswordMomentumMode.parse(config.getString(
                Greatsword.MOMENTUM_MODE.path(), Greatsword.MOMENTUM_MODE.defaultValue()));
        return mode == null ? GreatswordDefinition.DEFAULT_MOMENTUM_MODE : mode;
    }

    private String name(String setting) {
        return text.config("greatsword.settings." + setting + ".name");
    }
}
