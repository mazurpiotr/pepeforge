package pepin.pepeforge.weapons.emberfang;

import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.item.text.ItemTextData;
import pepin.pepeforge.item.text.ItemTextRenderer;
import pepin.pepeforge.item.text.TextValue;
import pepin.pepeforge.util.itemmeta.ItemMetaCompat;

import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;

public final class EmberfangItemUpdater {
    private final NamespacedKey itemIdKey;
    private final ItemTextRenderer textRenderer;
    private final EmberfangSettings settings;

    public EmberfangItemUpdater(JavaPlugin plugin, ItemTextRenderer textRenderer, EmberfangSettings settings) {
        this.itemIdKey = new NamespacedKey(Objects.requireNonNull(plugin), "item_id");
        this.textRenderer = Objects.requireNonNull(textRenderer);
        this.settings = Objects.requireNonNull(settings);
    }

    public boolean updateText(ItemStack item) {
        if (item == null || !item.hasItemMeta() || !EmberfangDefinition.ITEM_ID.equals(
                item.getItemMeta().getPersistentDataContainer().get(itemIdKey, PersistentDataType.STRING))) return false;
        textRenderer.apply(item, EmberfangDefinition.TEXT, ItemTextData.values(Map.of(
                "fire_damage", TextValue.literal(textRenderer.formatNumber(settings.fireDamage())).colored("dark_aqua"))));
        updateAttackDamage(item);
        return true;
    }

    public void updateAttackDamage(ItemStack item) {
        if (item == null || !item.hasItemMeta() || !EmberfangDefinition.ITEM_ID.equals(
                item.getItemMeta().getPersistentDataContainer().get(itemIdKey, PersistentDataType.STRING))) return;
        ItemMeta meta = item.getItemMeta();
        var existing = meta.getAttributeModifiers(Attribute.ATTACK_DAMAGE);
        if (existing != null) for (AttributeModifier modifier : new ArrayList<>(existing)) {
            if (EmberfangDefinition.ATTACK_DAMAGE_MODIFIER_KEY.equals(modifier.getKey())) {
                meta.removeAttributeModifier(Attribute.ATTACK_DAMAGE, modifier);
            }
        }
        ItemMetaCompat.addMainHandAttribute(meta, Attribute.ATTACK_DAMAGE,
                EmberfangDefinition.ITEM_ID + "_attack_damage", EmberfangDefinition.ATTACK_DAMAGE_ATTRIBUTE);
        item.setItemMeta(meta);
    }
}
