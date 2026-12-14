package pepin.pepeforge.gui.itemconfig.rapier;

import java.util.List;
import java.util.Locale;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.gui.ConfigIconography;
import pepin.pepeforge.gui.ConfigText;
import pepin.pepeforge.weapons.rapier.RapierSettings;

public final class RapierConfig {

    static final String BONUS_ENABLED_PATH = "mechanics.rapier.frontal_bonus_enabled";
    private final PepeForgePlugin plugin;
    private final ConfigText text;

    public RapierConfig(PepeForgePlugin plugin, ConfigText text) {
        this.plugin = plugin;
        this.text = text;
    }

    public void build(Inventory inventory) {
        inventory.setItem(18, button(ConfigIconography.RESET, text.config("rapier.reset.title"),
                List.of(text.config("rapier.reset.lore"))));
        boolean bonusEnabled = plugin.getConfig().getBoolean(BONUS_ENABLED_PATH,
                RapierSettings.DEFAULT_FRONTAL_BONUS_ENABLED);
        String bonusTitle = text.toggle(text.config("rapier.settings.frontal_bonus.name"), bonusEnabled);
        inventory.setItem(13, button(ConfigIconography.createStateButton(bonusEnabled, bonusTitle), bonusTitle,
                List.of(text.config("rapier.settings.frontal_bonus.description"))));
        for (Setting setting : Setting.values()) {
            inventory.setItem(setting.slot, button(setting.icon,
                    text.setting(text.config("rapier.settings." + setting.key + ".name"),
                            setting.format(text, setting.current(plugin.getConfig()))),
                    List.of(text.config("rapier.family_description"),
                            text.range(setting.format(text, setting.min), setting.format(text, setting.max)),
                            text.decrease(setting.format(text, setting.step)),
                            text.increase(setting.format(text, setting.step)))));
        }
    }

    private ItemStack button(Material material, String title, List<String> lore) {
        return button(new ItemStack(material), title, lore);
    }

    private ItemStack button(ItemStack button, String title, List<String> lore) {
        ItemMeta meta = button.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(title);
            meta.setLore(lore);
            button.setItemMeta(meta);
        }
        return button;
    }

    enum Setting {
        IRON_DAMAGE(19, "damage.iron", "iron_damage", Material.IRON_INGOT,
                RapierSettings.DEFAULT_IRON_DAMAGE, RapierSettings.MIN_DAMAGE, RapierSettings.MAX_DAMAGE, 1, "hp", false),
        DIAMOND_DAMAGE(20, "damage.diamond", "diamond_damage", Material.DIAMOND,
                RapierSettings.DEFAULT_DIAMOND_DAMAGE, RapierSettings.MIN_DAMAGE, RapierSettings.MAX_DAMAGE, 1, "hp", false),
        NETHERITE_DAMAGE(21, "damage.netherite", "netherite_damage", Material.NETHERITE_INGOT,
                RapierSettings.DEFAULT_NETHERITE_DAMAGE, RapierSettings.MIN_DAMAGE, RapierSettings.MAX_DAMAGE, 1, "hp", false),
        SPEED(22, "attack_speed", "attack_speed", ConfigIconography.STRENGTH,
                RapierSettings.DEFAULT_ATTACK_SPEED, RapierSettings.MIN_ATTACK_SPEED,
                RapierSettings.MAX_ATTACK_SPEED, 0.1, "attacks_per_second", false),
        BONUS(24, "frontal_bonus_percent", "frontal_bonus_percent", ConfigIconography.STRENGTH,
                RapierSettings.DEFAULT_FRONTAL_BONUS_PERCENT, RapierSettings.MIN_FRONTAL_BONUS_PERCENT,
                RapierSettings.MAX_FRONTAL_BONUS_PERCENT, 1, "percent", false),
        CONE(25, "frontal_cone_degrees", "frontal_cone", ConfigIconography.RANGE,
                RapierSettings.DEFAULT_FRONTAL_CONE_DEGREES, RapierSettings.MIN_FRONTAL_CONE_DEGREES,
                RapierSettings.MAX_FRONTAL_CONE_DEGREES, 1, "degrees", false);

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

        Setting(int slot, String pathKey, String key, Material icon, double defaultValue,
                double min, double max, double step, String unit, boolean integer) {
            this.slot = slot;
            this.path = "mechanics.rapier." + pathKey;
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
            double value = config.getDouble(path, defaultValue);
            double bounded = Double.isFinite(value) ? Math.max(min, Math.min(max, value)) : defaultValue;
            return integer ? (int) bounded : bounded;
        }

        void save(FileConfiguration config, double value) {
            if (integer) {
                config.set(path, (int) value);
            } else {
                config.set(path, value);
            }
        }

        String format(ConfigText text, double value) {
            return text.unit(unit, integer ? Integer.toString((int) value) : String.format(Locale.ROOT, "%.2f", value));
        }
    }
}
