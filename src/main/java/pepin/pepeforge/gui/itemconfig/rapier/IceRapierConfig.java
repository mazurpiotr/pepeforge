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
import pepin.pepeforge.weapons.rapier.IceRapierSettings;

public final class IceRapierConfig {

    private final PepeForgePlugin plugin;
    private final ConfigText text;

    public IceRapierConfig(PepeForgePlugin plugin, ConfigText text) {
        this.plugin = plugin;
        this.text = text;
    }

    public void build(Inventory inventory) {
        inventory.setItem(18, button(ConfigIconography.RESET, text.config("ice_rapier.reset.title"),
                List.of(text.config("ice_rapier.reset.lore"), text.common("reload_to_apply"))));
        for (Setting setting : Setting.values()) {
            String base = "ice_rapier.settings." + setting.key;
            inventory.setItem(setting.slot, button(setting.icon,
                    text.setting(text.config(base + ".name"),
                            setting.format(text, setting.current(plugin.getConfig()))),
                    List.of(text.config(base + ".description"),
                            text.range(setting.format(text, setting.min), setting.format(text, setting.max)),
                            text.decrease("1"),
                            text.increase("1"),
                            text.common("reload_to_apply"))));
        }
    }

    private ItemStack button(Material material, String title, List<String> lore) {
        ItemStack button = new ItemStack(material);
        ItemMeta meta = button.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(title);
            meta.setLore(lore);
            button.setItemMeta(meta);
        }
        return button;
    }

    enum Setting {
        MIN_DAMAGE(19, "min_damage", Material.IRON_INGOT,
                IceRapierSettings.DEFAULT_MIN_DAMAGE, IceRapierSettings.MIN_DAMAGE,
                IceRapierSettings.MAX_DAMAGE, false, "hp"),
        MAX_DAMAGE(20, "max_damage", Material.DIAMOND,
                IceRapierSettings.DEFAULT_MAX_DAMAGE, IceRapierSettings.MIN_DAMAGE,
                IceRapierSettings.MAX_DAMAGE, false, "hp"),
        DURABILITY(21, "max_durability", Material.ANVIL,
                IceRapierSettings.DEFAULT_MAX_DURABILITY, IceRapierSettings.MIN_DURABILITY,
                IceRapierSettings.MAX_DURABILITY, true, "points"),
        FREEZE(22, "freeze_ticks", Material.POWDER_SNOW_BUCKET,
                IceRapierSettings.DEFAULT_FREEZE_TICKS, IceRapierSettings.MIN_FREEZE_TICKS,
                IceRapierSettings.MAX_FREEZE_TICKS, true, "ticks");

        final int slot;
        final String path;
        final String key;
        final Material icon;
        final double defaultValue;
        final double min;
        final double max;
        final boolean integer;
        final String unit;

        Setting(int slot, String key, Material icon, double defaultValue,
                double min, double max, boolean integer, String unit) {
            this.slot = slot;
            this.path = "mechanics.ice_rapier." + key;
            this.key = key;
            this.icon = icon;
            this.defaultValue = defaultValue;
            this.min = min;
            this.max = max;
            this.integer = integer;
            this.unit = unit;
        }

        double current(FileConfiguration config) {
            IceRapierSettings settings = IceRapierSettings.fromConfig(config);
            return switch (this) {
                case MIN_DAMAGE -> settings.minDamage();
                case MAX_DAMAGE -> settings.maxDamage();
                case DURABILITY -> settings.maxDurability();
                case FREEZE -> settings.freezeTicks();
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
            return text.unit(unit, integer ? Integer.toString((int) value) : String.format(Locale.ROOT, "%.2f", value));
        }
    }
}
