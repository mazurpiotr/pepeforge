package pepin.pepeforge.gui.itemconfig.crescentkhopesh;

import java.util.List;

import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.config.setting.ConfigSpec.CrescentKhopesh;
import pepin.pepeforge.config.setting.NumberSetting;
import pepin.pepeforge.gui.ConfigIconography;
import pepin.pepeforge.gui.ConfigText;
import pepin.pepeforge.gui.itemconfig.SettingButtons;
import pepin.pepeforge.weapons.crescentkhopesh.CrescentKhopeshSettings;
import pepin.pepeforge.weapons.crescentkhopesh.MoonstrikeMode;

public final class CrescentKhopeshConfig {

    private final PepeForgePlugin plugin;
    private final ConfigText text;

    public CrescentKhopeshConfig(PepeForgePlugin plugin, ConfigText text) {
        this.plugin = plugin;
        this.text = text;
    }

    public void build(Inventory inventory) {
        SettingButtons buttons = new SettingButtons(text, plugin.getConfig());
        inventory.setItem(18, buttons.reset(text.config("crescent_khopesh.reset.title"),
                List.of(text.config("crescent_khopesh.reset.lore"))));

        MoonstrikeMode mode = CrescentKhopeshSettings.fromConfig(plugin.getConfig()).mode();
        inventory.setItem(23, null);
        for (Setting setting : Setting.values()) {
            if (setting.isAvailable(mode)) {
                List<String> description = setting == Setting.SHIELD_CAP
                        ? List.of(text.config("crescent_khopesh.settings.shield_absorption.grant"),
                                text.config("crescent_khopesh.settings.shield_absorption.expiry"))
                        : List.of();
                inventory.setItem(setting.slot, buttons.number(setting.icon,
                        text.config("crescent_khopesh.settings." + setting.key + ".name"), setting.setting,
                        value -> text.unit(setting.unit,
                                ConfigText.number(setting == Setting.SHIELD_CAP ? value / 2.0D : value)),
                        description));
            }
        }

        inventory.setItem(24, SettingButtons.button(new ItemStack(ConfigIconography.TOGGLE),
                text.setting(text.config("crescent_khopesh.settings.mode.name"), mode.name()),
                List.of(text.config("crescent_khopesh.settings.mode.switch"),
                        text.config("crescent_khopesh.settings.mode.dimensions"),
                        text.defaultValue(CrescentKhopesh.MOONSTRIKE_MODE.defaultValue()))));
    }

    enum Setting {
        HITS(19, CrescentKhopesh.HITS_REQUIRED, "hits_required", ConfigIconography.CHARGES, "hits"),
        SHIELD_CAP(20, CrescentKhopesh.SHIELD_ABSORPTION, "shield_absorption", Material.GOLD_INGOT, "hearts"),
        RANGE(21, CrescentKhopesh.WAVE_RANGE, "wave_range", ConfigIconography.RANGE, "blocks"),
        WIDTH(22, CrescentKhopesh.WAVE_WIDTH, "wave_width", ConfigIconography.RANGE, "blocks"),
        SPEED(23, CrescentKhopesh.WAVE_SPEED, "wave_speed", ConfigIconography.STRENGTH, "blocks_per_tick"),
        SWEEP_RANGE(21, CrescentKhopesh.SWEEP_RANGE, "sweep_range", ConfigIconography.RANGE, "blocks"),
        SWEEP_WIDTH(22, CrescentKhopesh.SWEEP_WIDTH, "sweep_width", ConfigIconography.RANGE, "blocks");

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

        boolean isAvailable(MoonstrikeMode mode) {
            return switch (this) {
                case RANGE, WIDTH, SPEED -> mode == MoonstrikeMode.WAVE;
                case SWEEP_RANGE, SWEEP_WIDTH -> mode == MoonstrikeMode.SWEEP;
                default -> true;
            };
        }
    }
}
