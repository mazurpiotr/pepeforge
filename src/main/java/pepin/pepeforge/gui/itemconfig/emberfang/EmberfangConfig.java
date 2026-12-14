package pepin.pepeforge.gui.itemconfig.emberfang;

import java.util.List;
import java.util.Locale;

import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import pepin.pepeforge.weapons.emberfang.EmberfangSettings;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.gui.ConfigIconography;
import pepin.pepeforge.gui.ConfigText;

public final class EmberfangConfig {

    private final PepeForgePlugin plugin;
    private final ConfigText text;

    public EmberfangConfig(PepeForgePlugin plugin, ConfigText text) {
        this.plugin = plugin;
        this.text = text;
    }

    public void build(Inventory inventory) {
        ItemStack resetButton = new ItemStack(ConfigIconography.RESET);
        ItemMeta resetMeta = resetButton.getItemMeta();
        if (resetMeta != null) {
            resetMeta.setDisplayName(text.config("emberfang.reset.title"));
            resetMeta.setLore(List.of(text.config("emberfang.reset.lore")));
            resetButton.setItemMeta(resetMeta);
        }
        inventory.setItem(18, resetButton);

        ItemStack damageButton = new ItemStack(Material.MAGMA_CREAM);
        ItemMeta damageMeta = damageButton.getItemMeta();
        if (damageMeta != null) {
            double fireDamage = plugin.getConfig().getDouble(
                    EmberfangSettings.FIRE_DAMAGE_CONFIG_PATH,
                    EmberfangSettings.DEFAULT_FIRE_DAMAGE);
            damageMeta.setDisplayName(text.setting(text.config("emberfang.settings.fire_damage.name"),
                    damage(fireDamage)));
            damageMeta.setLore(List.of(
                    text.range(damage(EmberfangSettings.MIN_FIRE_DAMAGE),
                            damage(EmberfangSettings.GUI_MAX_FIRE_DAMAGE)),
                    text.decrease(damage(EmberfangSettings.FIRE_DAMAGE_STEP)),
                    text.increase(damage(EmberfangSettings.FIRE_DAMAGE_STEP))));
            damageButton.setItemMeta(damageMeta);
        }
        inventory.setItem(19, damageButton);
    }

    private String damage(double damage) {
        return text.unit("hp", String.format(Locale.ROOT, "%.1f", damage));
    }
}
