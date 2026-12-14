package pepin.pepeforge.gui.itemconfig.crescentkhopesh;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import pepin.pepeforge.weapons.crescentkhopesh.CrescentKhopeshSettings;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.gui.ConfigIconography;
import pepin.pepeforge.gui.ConfigText;
import pepin.pepeforge.weapons.crescentkhopesh.MoonstrikeMode;

public final class CrescentKhopeshConfig {

    private final PepeForgePlugin plugin;
    private final ConfigText text;

    public CrescentKhopeshConfig(PepeForgePlugin plugin, ConfigText text) {
        this.plugin = plugin;
        this.text = text;
    }

    public void build(Inventory inventory) {
        ItemStack reset = new ItemStack(ConfigIconography.RESET);
        ItemMeta resetMeta = reset.getItemMeta();
        if (resetMeta != null) {
            resetMeta.setDisplayName(text.config("crescent_khopesh.reset.title"));
            resetMeta.setLore(List.of(text.config("crescent_khopesh.reset.lore")));
            reset.setItemMeta(resetMeta);
        }
        inventory.setItem(18, reset);

        MoonstrikeMode mode = CrescentKhopeshSettings.fromConfig(plugin.getConfig()).mode();
        inventory.setItem(23, null);
        for (Setting setting : Setting.values()) {
            if (!setting.isAvailable(mode)) {
                continue;
            }
            ItemStack button = new ItemStack(setting.icon);
            ItemMeta meta = button.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(text.setting(
                        text.config("crescent_khopesh.settings." + setting.key + ".name"),
                        setting.format(text, setting.current(plugin.getConfig()))));
                List<String> lore = new ArrayList<>();
                lore.add(text.range(setting.format(text, setting.min), setting.format(text, setting.max)));
                lore.add(text.decrease(setting.format(text, setting.step)));
                lore.add(text.increase(setting.format(text, setting.step)));
                if (setting == Setting.SHIELD_CAP) {
                    lore.add(text.config("crescent_khopesh.settings.shield_absorption.grant"));
                    lore.add(text.config("crescent_khopesh.settings.shield_absorption.expiry"));
                }
                meta.setLore(lore);
                button.setItemMeta(meta);
            }
            inventory.setItem(setting.slot, button);
        }

        ItemStack modeButton = new ItemStack(ConfigIconography.TOGGLE);
        ItemMeta modeMeta = modeButton.getItemMeta();
        if (modeMeta != null) {
            modeMeta.setDisplayName(text.setting(
                    text.config("crescent_khopesh.settings.mode.name"), mode.name()));
            modeMeta.setLore(List.of(text.config("crescent_khopesh.settings.mode.switch"),
                    text.config("crescent_khopesh.settings.mode.dimensions")));
            modeButton.setItemMeta(modeMeta);
        }
        inventory.setItem(24, modeButton);
    }

    enum Setting {
        HITS(19, "hits_required", ConfigIconography.CHARGES,
                CrescentKhopeshSettings.DEFAULT_HITS_REQUIRED,
                CrescentKhopeshSettings.MIN_HITS_REQUIRED, CrescentKhopeshSettings.MAX_HITS_REQUIRED, 1, "hits", true),
        SHIELD_CAP(20, "shield_absorption", Material.GOLD_INGOT,
                CrescentKhopeshSettings.DEFAULT_SHIELD_ABSORPTION,
                CrescentKhopeshSettings.MIN_SHIELD_ABSORPTION, CrescentKhopeshSettings.MAX_SHIELD_ABSORPTION, 1, "hearts", false),
        RANGE(21, "wave_range", ConfigIconography.RANGE,
                CrescentKhopeshSettings.DEFAULT_WAVE_RANGE,
                CrescentKhopeshSettings.MIN_DIMENSION, CrescentKhopeshSettings.MAX_DIMENSION, 0.1, "blocks", false),
        WIDTH(22, "wave_width", ConfigIconography.RANGE,
                CrescentKhopeshSettings.DEFAULT_WAVE_WIDTH,
                CrescentKhopeshSettings.MIN_DIMENSION, CrescentKhopeshSettings.MAX_DIMENSION, 0.1, "blocks", false),
        SPEED(23, "wave_speed", ConfigIconography.STRENGTH,
                CrescentKhopeshSettings.DEFAULT_WAVE_SPEED,
                CrescentKhopeshSettings.MIN_WAVE_SPEED, CrescentKhopeshSettings.MAX_WAVE_SPEED, 0.05, "blocks_per_tick", false),
        SWEEP_RANGE(21, "sweep_range", ConfigIconography.RANGE,
                CrescentKhopeshSettings.DEFAULT_SWEEP_RANGE,
                CrescentKhopeshSettings.MIN_DIMENSION, CrescentKhopeshSettings.MAX_DIMENSION, 0.1, "blocks", false),
        SWEEP_WIDTH(22, "sweep_width", ConfigIconography.RANGE,
                CrescentKhopeshSettings.DEFAULT_SWEEP_WIDTH,
                CrescentKhopeshSettings.MIN_DIMENSION, CrescentKhopeshSettings.MAX_DIMENSION, 0.1, "blocks", false);

        final int slot;
        final String path;
        final String key;
        final Material icon;
        final double defaultValue;
        final double min;
        final double max;
        final double step;
        final String unit;
        final boolean integer;

        Setting(int slot, String key, Material icon, double defaultValue,
                double min, double max, double step, String unit, boolean integer) {
            this.slot = slot;
            this.path = CrescentKhopeshSettings.PREFIX + key;
            this.key = key;
            this.icon = icon;
            this.defaultValue = defaultValue;
            this.min = min;
            this.max = max;
            this.step = step;
            this.unit = unit;
            this.integer = integer;
        }

        double current(FileConfiguration config) {
            double value = integer ? config.getInt(path, (int) defaultValue) : config.getDouble(path, defaultValue);
            return Double.isFinite(value) ? Math.max(min, Math.min(max, value)) : defaultValue;
        }

        boolean isAvailable(MoonstrikeMode mode) {
            return switch (this) {
                case RANGE, WIDTH, SPEED -> mode == MoonstrikeMode.WAVE;
                case SWEEP_RANGE, SWEEP_WIDTH -> mode == MoonstrikeMode.SWEEP;
                default -> true;
            };
        }

        void save(FileConfiguration config, double value) {
            if (integer) {
                config.set(path, (int) value);
            } else {
                config.set(path, value);
            }
        }

        String format(ConfigText text, double value) {
            if (this == SHIELD_CAP) {
                value /= 2.0D;
            }
            return text.unit(unit,
                    integer ? Integer.toString((int) value) : String.format(Locale.ROOT, "%.2f", value));
        }
    }
}
