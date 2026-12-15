package pepin.pepeforge.gui.itemconfig.greatsword;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.gui.ConfigIconography;
import pepin.pepeforge.gui.ConfigText;
import pepin.pepeforge.weapons.greatsword.GreatswordDefinition;
import pepin.pepeforge.weapons.greatsword.GreatswordMomentumMode;
import pepin.pepeforge.weapons.greatsword.GreatswordSettings;

import java.util.List;
import java.util.Locale;

public final class GreatswordConfig {

    private final PepeForgePlugin plugin;
    private final ConfigText text;

    public GreatswordConfig(PepeForgePlugin plugin, ConfigText text) {
        this.plugin = plugin;
        this.text = text;
    }

    public void build(Inventory inventory) {
        inventory.setItem(18, button(ConfigIconography.RESET, text.config("greatsword.reset.title"),
                List.of(text.config("greatsword.reset.lore"))));

        boolean projectileImmunity = plugin.getConfig().getBoolean(
                "mechanics.greatsword.projectile_knockback_immunity",
                GreatswordDefinition.DEFAULT_PROJECTILE_KNOCKBACK_IMMUNITY);
        inventory.setItem(19, button(ConfigIconography.TOGGLE,
                text.toggle(name("projectile_immunity"), projectileImmunity),
                List.of(text.common("click_toggle"))));

        boolean microDash = plugin.getConfig().getBoolean(
                "mechanics.greatsword.micro_dash_enabled",
                GreatswordDefinition.DEFAULT_MICRO_DASH_ENABLED);
        inventory.setItem(20, button(ConfigIconography.TOGGLE,
                text.toggle(name("micro_dash"), microDash),
                List.of(text.common("click_toggle"))));

        double strength = plugin.getConfig().getDouble(
                "mechanics.greatsword.micro_dash_strength",
                GreatswordDefinition.DEFAULT_MICRO_DASH_STRENGTH);
        inventory.setItem(21, button(ConfigIconography.STRENGTH,
                text.setting(name("micro_dash_strength"), String.format(Locale.ROOT, "%.2f", strength)),
                List.of(text.decrease("0.05"), text.increase("0.05"))));

        GreatswordMomentumMode mode = configuredMode(plugin.getConfig());
        inventory.setItem(22, button(ConfigIconography.TOGGLE,
                text.setting(name("momentum_mode"), mode.name()),
                List.of(text.config("greatsword.settings.momentum_mode.window"),
                        text.config("greatsword.settings.momentum_mode.continuous"),
                        text.common("click_switch"))));

        boolean cue = plugin.getConfig().getBoolean(GreatswordDefinition.MOMENTUM_CUE_ENABLED_PATH,
                GreatswordDefinition.DEFAULT_MOMENTUM_CUE_ENABLED);
        inventory.setItem(24, button(ConfigIconography.TOGGLE,
                text.toggle(name("momentum_cue"), cue),
                List.of(text.config("greatsword.settings.momentum_cue.description"),
                        text.common("click_toggle"))));

        inventory.setItem(23, null);
        if (mode == GreatswordMomentumMode.CONTINUOUS) {
            int idleTicks = GreatswordSettings.clampIdleTicks(plugin.getConfig().getInt(
                    GreatswordDefinition.MOMENTUM_IDLE_TICKS_PATH,
                    GreatswordDefinition.DEFAULT_MOMENTUM_IDLE_TICKS));
            String step = String.valueOf(GreatswordDefinition.MOMENTUM_IDLE_TICKS_STEP);
            inventory.setItem(23, button(ConfigIconography.DECAY,
                    text.setting(name("momentum_idle"), ticks(idleTicks)),
                    List.of(text.range(ticks(GreatswordDefinition.MIN_MOMENTUM_IDLE_TICKS),
                                    ticks(GreatswordDefinition.MAX_MOMENTUM_IDLE_TICKS)),
                            text.decrease(text.unit("ticks", step)),
                            text.increase(text.unit("ticks", step)))));
        }
    }

    /** Returns the configured mode, showing the default for unknown values as the module does. */
    public static GreatswordMomentumMode configuredMode(FileConfiguration config) {
        GreatswordMomentumMode mode = GreatswordMomentumMode.parse(config.getString(
                GreatswordDefinition.MOMENTUM_MODE_PATH, GreatswordDefinition.DEFAULT_MOMENTUM_MODE.name()));
        return mode == null ? GreatswordDefinition.DEFAULT_MOMENTUM_MODE : mode;
    }

    private String name(String setting) {
        return text.config("greatsword.settings." + setting + ".name");
    }

    private String ticks(int ticks) {
        return text.unit("ticks", String.valueOf(ticks));
    }

    private static ItemStack button(Material material, String title, List<String> lore) {
        ItemStack button = new ItemStack(material);
        ItemMeta meta = button.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(title);
            meta.setLore(lore);
            button.setItemMeta(meta);
        }
        return button;
    }
}
