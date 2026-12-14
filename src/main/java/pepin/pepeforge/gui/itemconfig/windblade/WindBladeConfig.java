package pepin.pepeforge.gui.itemconfig.windblade;

import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.gui.ConfigIconography;
import pepin.pepeforge.gui.ConfigText;
import pepin.pepeforge.weapons.windblade.WindBladeTier;

import java.util.List;

public class WindBladeConfig {

    private final PepeForgePlugin plugin;
    private final ConfigText text;

    public WindBladeConfig(PepeForgePlugin plugin, ConfigText text) {
        this.plugin = plugin;
        this.text = text;
    }

    public void build(Inventory inventory) {
        inventory.setItem(18, button(ConfigIconography.RESET, text.config("wind_blade.reset.title"),
                List.of(text.config("wind_blade.reset.lore"))));

        double cooldown = plugin.getConfig().getLong("mechanics.wind_blade.dash_cooldown",
                WindBladeTier.DEFAULT_DASH_COOLDOWN_MILLIS) / 1000.0D;
        String cooldownStep = text.unit("seconds", "0.5");
        inventory.setItem(19, button(ConfigIconography.COOLDOWN,
                text.setting(name("dash_cooldown"), text.unit("seconds", String.valueOf(cooldown))),
                List.of(text.decrease(cooldownStep), text.increase(cooldownStep))));

        double strength = plugin.getConfig().getDouble("mechanics.wind_blade.dash_strength",
                WindBladeTier.DEFAULT_DASH_STRENGTH);
        inventory.setItem(20, button(ConfigIconography.STRENGTH,
                text.setting(name("dash_strength"), String.valueOf(strength)),
                List.of(text.decrease("0.1"), text.increase("0.1"))));

        boolean gliding = plugin.getConfig().getBoolean("mechanics.wind_blade.dash_while_gliding",
                WindBladeTier.DEFAULT_DASH_WHILE_GLIDING);
        inventory.setItem(21, button(ConfigIconography.TOGGLE,
                text.toggle(name("dash_while_gliding"), gliding),
                List.of(text.config("wind_blade.settings.dash_while_gliding.description"))));
    }

    private String name(String setting) {
        return text.config("wind_blade.settings." + setting + ".name");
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
