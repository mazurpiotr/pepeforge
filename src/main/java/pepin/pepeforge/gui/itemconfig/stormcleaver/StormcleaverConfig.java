package pepin.pepeforge.gui.itemconfig.stormcleaver;

import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.gui.ConfigIconography;
import pepin.pepeforge.gui.ConfigText;
import pepin.pepeforge.weapons.stormcleaver.StormcleaverDefinition;

import java.util.List;

public class StormcleaverConfig {

    private final PepeForgePlugin plugin;
    private final ConfigText text;

    public StormcleaverConfig(PepeForgePlugin plugin, ConfigText text) {
        this.plugin = plugin;
        this.text = text;
    }

    public void build(Inventory inventory) {
        inventory.setItem(18, button(ConfigIconography.RESET, text.config("stormcleaver.reset.title"),
                List.of(text.config("stormcleaver.reset.lore"))));

        int charges = plugin.getConfig().getInt("mechanics.stormcleaver.charges_required",
                StormcleaverDefinition.DEFAULT_CHARGES_REQUIRED);
        inventory.setItem(19, button(ConfigIconography.CHARGES,
                text.setting(name("charges_required"), String.valueOf(charges)),
                List.of(text.decrease("1"), text.increase("1"))));

        double multiplier = plugin.getConfig().getDouble("mechanics.stormcleaver.jump_velocity_multiplier",
                StormcleaverDefinition.DEFAULT_JUMP_VELOCITY_MULTIPLIER);
        inventory.setItem(20, button(ConfigIconography.STRENGTH,
                text.setting(name("jump_multiplier"), String.valueOf(multiplier)),
                List.of(text.decrease("0.1"), text.increase("0.1"))));

        int decay = plugin.getConfig().getInt("mechanics.stormcleaver.charge_decay_interval",
                StormcleaverDefinition.DEFAULT_CHARGE_DECAY_INTERVAL);
        String decayStep = text.secondsAndTicks("0.5", "10");
        inventory.setItem(21, button(ConfigIconography.DECAY,
                text.setting(name("charge_decay"),
                        text.secondsAndTicks(String.valueOf(decay / 20.0D), String.valueOf(decay))),
                List.of(text.decrease(decayStep), text.increase(decayStep))));
    }

    private String name(String setting) {
        return text.config("stormcleaver.settings." + setting + ".name");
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
