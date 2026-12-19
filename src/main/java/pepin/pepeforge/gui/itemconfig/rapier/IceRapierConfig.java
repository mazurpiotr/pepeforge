package pepin.pepeforge.gui.itemconfig.rapier;

import java.util.List;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.Inventory;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.config.setting.ConfigSpec.IceRapier;
import pepin.pepeforge.config.setting.NumberSetting;
import pepin.pepeforge.gui.ConfigIconography;
import pepin.pepeforge.gui.ConfigText;
import pepin.pepeforge.gui.itemconfig.SettingButtons;
import pepin.pepeforge.weapons.rapier.IceRapierSettings;

public final class IceRapierConfig {
    static final int HIT_SOUND_SLOT = 23;

    private final PepeForgePlugin plugin;
    private final ConfigText text;

    public IceRapierConfig(PepeForgePlugin plugin, ConfigText text) {
        this.plugin = plugin;
        this.text = text;
    }

    public void build(Inventory inventory) {
        SettingButtons buttons = new SettingButtons(text, plugin.getConfig());
        inventory.setItem(18, buttons.reset(text.config("ice_rapier.reset.title"),
                List.of(text.config("ice_rapier.reset.lore"), text.common("reload_to_apply"))));
        for (Setting setting : Setting.values()) {
            String base = "ice_rapier.settings." + setting.key;
            inventory.setItem(setting.slot, buttons.number(setting.icon, text.config(base + ".name"),
                    setting.setting, value -> text.unit(setting.unit, value),
                    List.of(text.config(base + ".description"), text.common("reload_to_apply"))));
        }
        inventory.setItem(HIT_SOUND_SLOT, buttons.toggle(ConfigIconography.TOGGLE,
                text.config("ice_rapier.settings.hit_sound.name"), IceRapier.HIT_SOUND,
                List.of(text.config("ice_rapier.settings.hit_sound.description"), text.common("reload_to_apply"))));
    }

    enum Setting {
        MIN_DAMAGE(19, IceRapier.MIN_DAMAGE, "min_damage", Material.IRON_INGOT, "hp"),
        MAX_DAMAGE(20, IceRapier.MAX_DAMAGE, "max_damage", Material.DIAMOND, "hp"),
        DURABILITY(21, IceRapier.MAX_DURABILITY, "max_durability", Material.ANVIL, "points"),
        FREEZE(22, IceRapier.FREEZE_TICKS, "freeze_ticks", Material.POWDER_SNOW_BUCKET, "ticks");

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

        /** Applies one click and keeps the minimum damage at or below the maximum damage. */
        void adjust(FileConfiguration config, boolean decrease) {
            IceRapierSettings current = IceRapierSettings.fromConfig(config);
            IceRapier.MIN_DAMAGE.write(config, current.minDamage());
            IceRapier.MAX_DAMAGE.write(config, current.maxDamage());
            setting.adjust(config, decrease);
            if (this == MIN_DAMAGE && setting.read(config) > current.maxDamage()) {
                setting.write(config, current.maxDamage());
            } else if (this == MAX_DAMAGE && setting.read(config) < current.minDamage()) {
                setting.write(config, current.minDamage());
            }
        }
    }
}
