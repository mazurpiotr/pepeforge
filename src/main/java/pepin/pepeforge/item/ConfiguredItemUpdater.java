package pepin.pepeforge.item;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jspecify.annotations.Nullable;
import pepin.pepeforge.util.itemmeta.AttackAnimationCompat;
import pepin.pepeforge.util.itemmeta.ItemMetaCompat;
import pepin.pepeforge.util.itemmeta.RepairMaterialCompat;
import pepin.pepeforge.util.persistence.PersistentDataCompat;
import pepin.pepeforge.weapons.greatsword.GreatswordDefinition;
import pepin.pepeforge.weapons.greatsword.GreatswordTier;
import pepin.pepeforge.weapons.emberfang.EmberfangDefinition;
import pepin.pepeforge.weapons.katana.KatanaDefinition;

/**
 * Keeps the parts of an item that follow the configuration or the current release up to date: lore that names
 * configured values, the anvil repair material, attack range bonuses and the Greatsword's heavier swing. Items are refreshed when
 * they are created and when a player holds them.
 */
public final class ConfiguredItemUpdater {

    /** Repair materials that differ from the base item; an empty value removes material repair. */
    static final Map<String, Optional<Material>> REPAIR_MATERIALS = Map.of(
            ItemIds.ICE_RAPIER, Optional.of(Material.ICE),
            ItemIds.CRESCENT_KHOPESH, Optional.of(Material.AMETHYST_SHARD),
            ItemIds.CRESCENT_SPEAR, Optional.of(Material.AMETHYST_SHARD),
            ItemIds.CRESCENT_BOW, Optional.of(Material.AMETHYST_SHARD),
            ItemIds.OBSIDIAN_GLAIVE, Optional.of(Material.OBSIDIAN),
            ItemIds.EMBERFANG, Optional.of(Material.MAGMA_BLOCK),
            ItemIds.STORMCLEAVER, Optional.of(Material.IRON_INGOT),
            ItemIds.SOLAR_SHIELD, Optional.of(Material.GOLD_INGOT),
            ItemIds.CRIMSON_SWORD, Optional.empty());

    /** Item attack range bonuses; existing items made with an older value are brought up to date. */
    static final Map<String, Double> RANGE_BONUSES = Map.of(
            ItemIds.KATANA, KatanaDefinition.ATTACK_RANGE_BONUS,
            ItemIds.EMBERFANG, EmberfangDefinition.ATTACK_RANGE_BONUS);

    private final NamespacedKey itemIdKey;
    private final Map<String, Consumer<ItemStack>> textRenderers;

    public ConfiguredItemUpdater(NamespacedKey itemIdKey, Map<String, Consumer<ItemStack>> textRenderers) {
        this.itemIdKey = Objects.requireNonNull(itemIdKey);
        this.textRenderers = Map.copyOf(textRenderers);
    }

    /** Updates the item in place and returns whether anything changed. */
    public boolean refresh(@Nullable ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        String itemId = PersistentDataCompat.get(item.getItemMeta().getPersistentDataContainer(),
                itemIdKey, PersistentDataType.STRING);
        if (itemId == null) {
            return false;
        }
        Consumer<ItemStack> renderer = textRenderers.get(itemId);
        Optional<Material> repairMaterial = REPAIR_MATERIALS.get(itemId);
        boolean greatsword = GreatswordTier.fromItemId(itemId) != null;
        Double rangeBonus = RANGE_BONUSES.get(itemId);
        if (renderer == null && repairMaterial == null && !greatsword && rangeBonus == null) {
            return false;
        }
        ItemStack before = item.clone();
        if (renderer != null) {
            renderer.accept(item);
        }
        if (repairMaterial != null) {
            RepairMaterialCompat.apply(item, repairMaterial.orElse(null));
        }
        if (rangeBonus != null) {
            applyAttribute(item, Attribute.ENTITY_INTERACTION_RANGE, itemId + "_attack_range", rangeBonus);
        }
        if (greatsword) {
            applyAttribute(item, Attribute.ATTACK_SPEED, itemId + "_attack_speed", GreatswordDefinition.ATTACK_SPEED_MODIFIER);
            AttackAnimationCompat.applyWhack(item, GreatswordDefinition.SWING_DURATION_TICKS);
        }
        return !before.equals(item);
    }

    private static void applyAttribute(ItemStack item, Attribute attribute, String name, double amount) {
        ItemMeta meta = item.getItemMeta();
        NamespacedKey key = new NamespacedKey("pepeforge", name);
        var modifiers = meta.hasAttributeModifiers() ? meta.getAttributeModifiers(attribute) : null;
        if (modifiers != null && modifiers.stream().anyMatch(modifier ->
                key.equals(modifier.getKey()) && modifier.getAmount() == amount)) {
            return;
        }
        ItemMetaCompat.removeAttributeModifier(meta, attribute, key);
        ItemMetaCompat.addMainHandAttribute(meta, attribute, name, amount);
        item.setItemMeta(meta);
    }
}
