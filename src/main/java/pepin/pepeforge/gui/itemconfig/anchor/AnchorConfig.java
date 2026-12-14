package pepin.pepeforge.gui.itemconfig.anchor;

import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.gui.ConfigIconography;
import pepin.pepeforge.gui.ConfigText;
import pepin.pepeforge.weapons.anchor.AnchorDefinition;

import java.util.List;

public class AnchorConfig {

    private final PepeForgePlugin plugin;
    private final ConfigText text;

    public AnchorConfig(PepeForgePlugin plugin, ConfigText text) {
        this.plugin = plugin;
        this.text = text;
    }

    public void build(Inventory inventory) {
        inventory.setItem(18, button(ConfigIconography.RESET, text.config("anchor.reset.title"),
                List.of(text.config("anchor.reset.lore"))));

        boolean hookEnabled = plugin.getConfig()
                .getBoolean("mechanics.anchor.hook_enabled", AnchorDefinition.DEFAULT_HOOK_ENABLED);
        inventory.setItem(19, button(ConfigIconography.TOGGLE,
                text.toggle(name("hook"), hookEnabled),
                List.of(text.config("anchor.settings.hook.description"))));

        double hookCooldown = plugin.getConfig()
                .getLong("mechanics.anchor.ability_cooldown", AnchorDefinition.DEFAULT_ABILITY_COOLDOWN_MILLIS)
                / 1000.0;
        inventory.setItem(20, button(ConfigIconography.COOLDOWN,
                text.setting(name("hook_cooldown"), text.unit("seconds", String.valueOf(hookCooldown))),
                adjustments(text.unit("seconds", "0.5"))));

        double range = plugin.getConfig()
                .getDouble("mechanics.anchor.ability_range", AnchorDefinition.DEFAULT_ABILITY_RANGE);
        inventory.setItem(21, button(ConfigIconography.RANGE,
                text.setting(name("range"), text.unit("blocks", String.valueOf(range))),
                adjustments(text.unit("blocks", "1.0"))));

        inventory.setItem(22, button(Material.GRAY_STAINED_GLASS_PANE, " ", List.of()));

        boolean snareEnabled = plugin.getConfig()
                .getBoolean("mechanics.anchor.snare_enabled", AnchorDefinition.DEFAULT_SNARE_ENABLED);
        inventory.setItem(23, button(Material.COBWEB,
                text.toggle(name("snare"), snareEnabled),
                List.of(text.config("anchor.settings.snare.description"))));

        int snareDuration = plugin.getConfig()
                .getInt("mechanics.anchor.snare_duration", AnchorDefinition.DEFAULT_SNARE_DURATION_TICKS);
        inventory.setItem(24, button(ConfigIconography.DURATION,
                text.setting(name("snare_duration"),
                        text.secondsAndTicks(String.valueOf(snareDuration / 20.0), String.valueOf(snareDuration))),
                adjustments(text.secondsAndTicks("0.5", "10"))));

        double snareCooldown = plugin.getConfig()
                .getLong("mechanics.anchor.snare_cooldown", AnchorDefinition.DEFAULT_SNARE_COOLDOWN_MILLIS)
                / 1000.0;
        inventory.setItem(25, button(ConfigIconography.COOLDOWN,
                text.setting(name("snare_cooldown"), text.unit("seconds", String.valueOf(snareCooldown))),
                adjustments(text.unit("seconds", "1.0"))));
    }

    private String name(String setting) {
        return text.config("anchor.settings." + setting + ".name");
    }

    private List<String> adjustments(String step) {
        return List.of(text.decrease(step), text.increase(step));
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
