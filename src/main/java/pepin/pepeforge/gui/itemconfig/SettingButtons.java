package pepin.pepeforge.gui.itemconfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.DoubleFunction;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import pepin.pepeforge.config.setting.BooleanSetting;
import pepin.pepeforge.config.setting.NumberSetting;
import pepin.pepeforge.gui.ConfigIconography;
import pepin.pepeforge.gui.ConfigText;

/** Builds item configuration buttons whose value, range and default come from one shared setting. */
public final class SettingButtons {

    private final ConfigText text;
    private final ConfigurationSection config;

    public SettingButtons(ConfigText text, ConfigurationSection config) {
        this.text = Objects.requireNonNull(text, "text");
        this.config = Objects.requireNonNull(config, "config");
    }

    /** A numeric button: left-click decreases and right-click increases the value by one step. */
    public ItemStack number(Material icon, String name, NumberSetting setting, DoubleFunction<String> format,
                            List<String> description) {
        List<String> lore = new ArrayList<>(description);
        lore.add(text.range(format.apply(setting.min()), format.apply(setting.max())));
        lore.add(text.defaultValue(format.apply(setting.defaultValue())));
        lore.add(text.decrease(format.apply(setting.step())));
        lore.add(text.increase(format.apply(setting.step())));
        return button(new ItemStack(icon), text.setting(name, format.apply(setting.read(config))), lore);
    }

    public ItemStack number(Material icon, String name, NumberSetting setting, DoubleFunction<String> format) {
        return number(icon, name, setting, format, List.of());
    }

    /** A toggle drawn with the given icon. */
    public ItemStack toggle(Material icon, String name, BooleanSetting setting, List<String> description) {
        return button(new ItemStack(icon), text.toggle(name, setting.read(config)), toggleLore(setting, description));
    }

    /** A toggle drawn as a green or red banner. */
    public ItemStack stateToggle(String name, BooleanSetting setting, List<String> description) {
        boolean enabled = setting.read(config);
        String title = text.toggle(name, enabled);
        return button(ConfigIconography.createStateButton(enabled, title), title, toggleLore(setting, description));
    }

    /** The shared two-handed rule toggle of a weapon. */
    public ItemStack twoHanded(BooleanSetting setting) {
        return toggle(Material.SHIELD, text.common("two_handed.name"), setting,
                List.of(text.common("two_handed.description"), text.common("two_handed.balance")));
    }

    public ItemStack reset(String title, List<String> lore) {
        return button(new ItemStack(ConfigIconography.RESET), title, lore);
    }

    public static ItemStack button(ItemStack button, String title, List<String> lore) {
        ItemMeta meta = button.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(title);
            meta.setLore(lore);
            button.setItemMeta(meta);
        }
        return button;
    }

    private List<String> toggleLore(BooleanSetting setting, List<String> description) {
        List<String> lore = new ArrayList<>(description);
        lore.add(text.defaultValue(text.state(setting.defaultValue())));
        lore.add(text.common("click_toggle"));
        return lore;
    }
}
