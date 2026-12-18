package pepin.pepeforge.gui.itemconfig;

import java.util.List;
import java.util.Map;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.config.setting.BooleanSetting;
import pepin.pepeforge.config.setting.ConfigSetting;
import pepin.pepeforge.config.setting.ConfigSpec;
import pepin.pepeforge.config.setting.NumberSetting;
import pepin.pepeforge.gui.ConfigIconography;
import pepin.pepeforge.gui.ConfigText;
import pepin.pepeforge.item.ItemIds;

/**
 * Item configuration screens that only list plain options. Each option has its name and description under
 * {@code messages.config.<group>.settings.<key>}, and the reset button under {@code messages.config.<group>.reset}.
 */
public final class SimpleOptionsConfig {

    private static final String SECONDS_AND_TICKS = "seconds_ticks";

    private sealed interface Entry permits NumberEntry, ToggleEntry, TwoHandedEntry {
        int slot();

        ConfigSetting setting();
    }

    private record NumberEntry(int slot, Material icon, String key, NumberSetting setting, String unit)
            implements Entry {
    }

    private record ToggleEntry(int slot, Material icon, String key, BooleanSetting setting) implements Entry {
    }

    private record TwoHandedEntry(int slot, BooleanSetting setting) implements Entry {
    }

    private record Screen(String group, List<Entry> entries) {
    }

    private static final Screen CRIMSON_SWORD = new Screen("crimson_sword", List.of(
            new NumberEntry(19, Material.EXPERIENCE_BOTTLE, "xp_multiplier",
                    ConfigSpec.CrimsonSword.XP_MULTIPLIER, "multiplier")));
    private static final Screen KATANA = new Screen("katana", List.of(
            new NumberEntry(19, ConfigIconography.COOLDOWN, "parry_cooldown",
                    ConfigSpec.Katana.PARRY_COOLDOWN, SECONDS_AND_TICKS),
            new TwoHandedEntry(20, ConfigSpec.Katana.TWO_HANDED)));
    private static final Screen SOLAR_SHIELD = new Screen("solar_shield", List.of(
            new NumberEntry(19, Material.SUNFLOWER, "charge_seconds",
                    ConfigSpec.SolarShield.CHARGE_SECONDS, "seconds"),
            new NumberEntry(20, Material.BLAZE_POWDER, "retaliation_fire_seconds",
                    ConfigSpec.SolarShield.RETALIATION_FIRE_SECONDS, "seconds")));
    private static final Screen THROWING_KNIFE = new Screen("throwing_knife", List.of(
            new NumberEntry(19, Material.IRON_SWORD, "damage", ConfigSpec.ThrowingKnife.DAMAGE, "hp"),
            new NumberEntry(20, ConfigIconography.COOLDOWN, "cooldown",
                    ConfigSpec.ThrowingKnife.COOLDOWN_MS, "milliseconds")));
    private static final Screen CRESCENT_BOW = new Screen("crescent_bow", List.of(
            new NumberEntry(19, Material.ARROW, "side_arrow_spread",
                    ConfigSpec.CrescentBow.SIDE_ARROW_SPREAD, "degrees")));
    private static final Screen SCYTHE = new Screen("scythe", List.of(
            new ToggleEntry(19, Material.WHEAT_SEEDS, "replant", ConfigSpec.Scythe.REPLANT_ENABLED)));

    private static final Map<String, Screen> SCREENS = Map.of(
            ItemIds.CRIMSON_SWORD, CRIMSON_SWORD,
            ItemIds.KATANA, KATANA,
            ItemIds.SOLAR_SHIELD, SOLAR_SHIELD,
            ItemIds.THROWING_KNIFE, THROWING_KNIFE,
            ItemIds.CRESCENT_BOW, CRESCENT_BOW,
            ItemIds.IRON_SCYTHE, SCYTHE,
            ItemIds.DIAMOND_SCYTHE, SCYTHE,
            ItemIds.NETHERITE_SCYTHE, SCYTHE);

    private SimpleOptionsConfig() {
    }

    public static boolean has(String itemId) {
        return SCREENS.containsKey(itemId);
    }

    /** Builds the options of {@code itemId} into slots 18-25 of a section placed at {@code offset}. */
    public static void build(String itemId, PepeForgePlugin plugin, ConfigText text, Inventory inventory,
                             int offset) {
        Screen screen = SCREENS.get(itemId);
        if (screen == null) {
            return;
        }
        SettingButtons buttons = new SettingButtons(text, plugin.getConfig());
        String base = screen.group + ".";
        inventory.setItem(offset + 18, buttons.reset(text.config(base + "reset.title"),
                List.of(text.config(base + "reset.lore"))));
        for (Entry entry : screen.entries) {
            inventory.setItem(offset + entry.slot(), button(entry, base, buttons, text));
        }
    }

    /** Handles a click on the options section; {@code slot} is relative to the section offset. */
    public static boolean handleClick(String itemId, PepeForgePlugin plugin, InventoryClickEvent event, int slot) {
        Screen screen = SCREENS.get(itemId);
        if (screen == null || (!event.isLeftClick() && !event.isRightClick())) {
            return false;
        }
        FileConfiguration config = plugin.getConfig();
        if (slot == 18) {
            screen.entries.forEach(entry -> entry.setting().reset(config));
            plugin.saveConfig();
            return true;
        }
        Entry clicked = find(screen, slot);
        if (clicked == null) {
            return false;
        }
        if (clicked.setting() instanceof NumberSetting number) {
            number.adjust(config, event.isLeftClick());
        } else if (clicked.setting() instanceof BooleanSetting toggle) {
            toggle.toggle(config);
        }
        plugin.saveConfig();
        return true;
    }

    private static @Nullable Entry find(Screen screen, int slot) {
        for (Entry entry : screen.entries) {
            if (entry.slot() == slot) {
                return entry;
            }
        }
        return null;
    }

    private static ItemStack button(Entry entry, String base, SettingButtons buttons, ConfigText text) {
        return switch (entry) {
            case NumberEntry number -> buttons.number(number.icon, text.config(base + "settings." + number.key + ".name"),
                    number.setting, value -> format(text, number.unit, value),
                    List.of(text.config(base + "settings." + number.key + ".description")));
            case ToggleEntry toggle -> buttons.toggle(toggle.icon,
                    text.config(base + "settings." + toggle.key + ".name"), toggle.setting,
                    List.of(text.config(base + "settings." + toggle.key + ".description")));
            case TwoHandedEntry twoHanded -> buttons.twoHanded(twoHanded.setting);
        };
    }

    private static String format(ConfigText text, String unit, double value) {
        if (SECONDS_AND_TICKS.equals(unit)) {
            return text.secondsAndTicks(value);
        }
        return text.unit(unit, value);
    }
}
