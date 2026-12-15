package pepin.pepeforge.gui.itemconfig.rapier;

import java.util.List;

import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.config.setting.ConfigSpec.Rapier;
import pepin.pepeforge.config.setting.NumberSetting;
import pepin.pepeforge.gui.ConfigIconography;
import pepin.pepeforge.gui.ConfigText;
import pepin.pepeforge.gui.itemconfig.SettingButtons;

public final class RapierConfig {

    private final PepeForgePlugin plugin;
    private final ConfigText text;

    public RapierConfig(PepeForgePlugin plugin, ConfigText text) {
        this.plugin = plugin;
        this.text = text;
    }

    public void build(Inventory inventory) {
        SettingButtons buttons = new SettingButtons(text, plugin.getConfig());
        inventory.setItem(18, buttons.reset(text.config("rapier.reset.title"),
                List.of(text.config("rapier.reset.lore"))));
        inventory.setItem(13, buttons.stateToggle(text.config("rapier.settings.frontal_bonus.name"),
                Rapier.FRONTAL_BONUS_ENABLED, List.of(text.config("rapier.settings.frontal_bonus.description"))));
        for (Setting setting : Setting.values()) {
            inventory.setItem(setting.slot, buttons.number(setting.icon,
                    text.config("rapier.settings." + setting.key + ".name"), setting.setting,
                    value -> text.unit(setting.unit, ConfigText.number(value)),
                    List.of(text.config("rapier.family_description"))));
        }
    }

    enum Setting {
        IRON_DAMAGE(19, Rapier.IRON_DAMAGE, "iron_damage", Material.IRON_INGOT, "hp"),
        DIAMOND_DAMAGE(20, Rapier.DIAMOND_DAMAGE, "diamond_damage", Material.DIAMOND, "hp"),
        NETHERITE_DAMAGE(21, Rapier.NETHERITE_DAMAGE, "netherite_damage", Material.NETHERITE_INGOT, "hp"),
        SPEED(22, Rapier.ATTACK_SPEED, "attack_speed", ConfigIconography.STRENGTH, "attacks_per_second"),
        BONUS(24, Rapier.FRONTAL_BONUS_PERCENT, "frontal_bonus_percent", ConfigIconography.STRENGTH, "percent"),
        CONE(25, Rapier.FRONTAL_CONE_DEGREES, "frontal_cone", ConfigIconography.RANGE, "degrees");

        final int slot;
        final NumberSetting setting;
        final String key;
        final Material icon;
        final String unit;

        Setting(int slot, NumberSetting setting, String key, Material icon, String unit) {
            this.slot = slot;
            this.setting = setting;
            this.key = key;
            this.icon = icon;
            this.unit = unit;
        }
    }
}
