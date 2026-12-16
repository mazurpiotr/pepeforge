package pepin.pepeforge.weapons.emberfang;

import org.bukkit.Material;
import pepin.pepeforge.item.text.ItemTextDefinition;
import org.bukkit.NamespacedKey;
import pepin.pepeforge.item.CustomModelDataIds;
import pepin.pepeforge.item.ItemIds;
import pepin.pepeforge.item.ItemNameColor;
import pepin.pepeforge.item.ItemRarity;

public final class EmberfangDefinition {

    public static final String ITEM_ID = ItemIds.EMBERFANG;
    public static final String LANG_PATH = "emberfang";
    public static final String TRANSLATION_KEY_BASE = "item.pepeforge.emberfang";
    public static final ItemNameColor NAME_COLOR = ItemNameColor.CRIMSON;
    public static final int LORE_LINE_COUNT = 9;
    public static final ItemRarity RARITY = ItemRarity.EPIC;
    public static final ItemTextDefinition TEXT = new ItemTextDefinition(
            LANG_PATH, TRANSLATION_KEY_BASE, RARITY, NAME_COLOR);
    public static final Material BASE_MATERIAL = Material.DIAMOND_SWORD;
    public static final NamespacedKey MODEL_KEY = new NamespacedKey("pepeforge", "emberfang");
    public static final NamespacedKey ATTACK_DAMAGE_MODIFIER_KEY =
            new NamespacedKey("pepeforge", "emberfang_attack_damage");
    public static final int CUSTOM_MODEL_DATA = CustomModelDataIds.EMBERFANG;
    public static final double ATTACK_DAMAGE_ATTRIBUTE = 4.0D;
    public static final double ATTACK_RANGE_BONUS = 0.25D;
    public static final double SELF_BURN_DAMAGE = 0.5D;
    public static final int SELF_BURN_INTERVAL_TICKS = 10;
    public static final double FIRE_PROTECTION_REDUCTION_PER_LEVEL = 0.08D;
    public static final double MAX_FIRE_PROTECTION_REDUCTION = 0.8D;
    public static final int IGNITE_DURATION_TICKS = 40;

    private EmberfangDefinition() {
    }
}
