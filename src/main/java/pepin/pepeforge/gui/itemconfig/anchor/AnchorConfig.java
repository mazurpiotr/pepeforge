package pepin.pepeforge.gui.itemconfig.anchor;

import java.util.List;

import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.config.setting.ConfigSpec.Anchor;
import pepin.pepeforge.gui.ConfigIconography;
import pepin.pepeforge.gui.ConfigText;
import pepin.pepeforge.gui.itemconfig.SettingButtons;

public class AnchorConfig {

    private final PepeForgePlugin plugin;
    private final ConfigText text;

    public AnchorConfig(PepeForgePlugin plugin, ConfigText text) {
        this.plugin = plugin;
        this.text = text;
    }

    public void build(Inventory inventory) {
        SettingButtons buttons = new SettingButtons(text, plugin.getConfig());
        inventory.setItem(18, buttons.reset(text.config("anchor.reset.title"),
                List.of(text.config("anchor.reset.lore"))));
        inventory.setItem(19, buttons.toggle(ConfigIconography.TOGGLE, name("hook"), Anchor.HOOK_ENABLED,
                List.of(text.config("anchor.settings.hook.description"))));
        inventory.setItem(20, buttons.number(ConfigIconography.COOLDOWN, name("hook_cooldown"),
                Anchor.ABILITY_COOLDOWN, this::seconds));
        inventory.setItem(21, buttons.number(ConfigIconography.RANGE, name("range"), Anchor.ABILITY_RANGE,
                value -> text.unit("blocks", ConfigText.number(value))));
        inventory.setItem(22, SettingButtons.button(new ItemStack(Material.GRAY_STAINED_GLASS_PANE), " ", List.of()));
        inventory.setItem(23, buttons.toggle(Material.COBWEB, name("snare"), Anchor.SNARE_ENABLED,
                List.of(text.config("anchor.settings.snare.description"))));
        inventory.setItem(24, buttons.number(ConfigIconography.DURATION, name("snare_duration"),
                Anchor.SNARE_DURATION, ticks -> text.secondsAndTicks(
                        ConfigText.number(ticks / 20.0D), ConfigText.number(ticks))));
        inventory.setItem(25, buttons.number(ConfigIconography.COOLDOWN, name("snare_cooldown"),
                Anchor.SNARE_COOLDOWN, this::seconds));
    }

    private String seconds(double millis) {
        return text.unit("seconds", ConfigText.number(millis / 1000.0D));
    }

    private String name(String setting) {
        return text.config("anchor.settings." + setting + ".name");
    }
}
