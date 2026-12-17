package pepin.pepeforge.gui.itemconfig.rapier;

import java.util.List;

import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.config.setting.ConfigSpec.Rapier;
import pepin.pepeforge.config.setting.NumberSetting;
import pepin.pepeforge.gui.ConfigIconography;
import pepin.pepeforge.gui.ConfigText;
import pepin.pepeforge.gui.itemconfig.SettingButtons;
import pepin.pepeforge.item.ItemIds;

/**
 * Rapier family settings. The shared settings use slots 18-22 of a section placed at {@code offset}; the damage
 * of each tier is shown in that tier's row of the family menu.
 */
public final class RapierConfig {

    static final int RESET_SLOT = 18;
    static final int FRONTAL_BONUS_SLOT = 20;

    private final PepeForgePlugin plugin;
    private final ConfigText text;

    public RapierConfig(PepeForgePlugin plugin, ConfigText text) {
        this.plugin = plugin;
        this.text = text;
    }

    public void build(Inventory inventory, int offset) {
        SettingButtons buttons = new SettingButtons(text, plugin.getConfig());
        inventory.setItem(offset + RESET_SLOT, buttons.reset(text.config("rapier.reset.title"),
                List.of(text.config("rapier.reset.lore"))));
        inventory.setItem(offset + FRONTAL_BONUS_SLOT, buttons.stateToggle(
                text.config("rapier.settings.frontal_bonus.name"), Rapier.FRONTAL_BONUS_ENABLED,
                List.of(text.config("rapier.settings.frontal_bonus.description"))));
        for (Setting setting : Setting.values()) {
            inventory.setItem(offset + setting.slot, buttons.number(setting.icon,
                    text.config("rapier.settings." + setting.key + ".name"), setting.setting,
                    value -> text.unit(setting.unit, value)));
        }
    }

    /** The damage button of one rapier tier. */
    public ItemStack damageButton(String tierId) {
        Damage damage = Damage.of(tierId);
        return new SettingButtons(text, plugin.getConfig()).number(damage.icon,
                text.config("rapier.settings." + damage.key + ".name"), damage.setting,
                value -> text.unit("hp", value));
    }

    enum Setting {
        SPEED(19, Rapier.ATTACK_SPEED, "attack_speed", ConfigIconography.STRENGTH, "attacks_per_second"),
        BONUS(21, Rapier.FRONTAL_BONUS_PERCENT, "frontal_bonus_percent", ConfigIconography.STRENGTH, "percent"),
        CONE(22, Rapier.FRONTAL_CONE_DEGREES, "frontal_cone", ConfigIconography.RANGE, "degrees");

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

    enum Damage {
        IRON(ItemIds.IRON_RAPIER, Rapier.IRON_DAMAGE, "iron_damage", Material.IRON_INGOT),
        DIAMOND(ItemIds.DIAMOND_RAPIER, Rapier.DIAMOND_DAMAGE, "diamond_damage", Material.DIAMOND),
        NETHERITE(ItemIds.NETHERITE_RAPIER, Rapier.NETHERITE_DAMAGE, "netherite_damage", Material.NETHERITE_INGOT);

        final String tierId;
        final NumberSetting setting;
        final String key;
        final Material icon;

        Damage(String tierId, NumberSetting setting, String key, Material icon) {
            this.tierId = tierId;
            this.setting = setting;
            this.key = key;
            this.icon = icon;
        }

        static Damage of(String tierId) {
            for (Damage damage : values()) {
                if (damage.tierId.equals(tierId)) {
                    return damage;
                }
            }
            throw new IllegalArgumentException("Not a rapier tier: " + tierId);
        }
    }
}
