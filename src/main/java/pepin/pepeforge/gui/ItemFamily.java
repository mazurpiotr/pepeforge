package pepin.pepeforge.gui;

import java.util.List;
import java.util.Optional;

import pepin.pepeforge.item.ItemIds;

/**
 * Tiered items that share one configuration screen. Tiers are ordered iron, diamond, netherite, and the
 * netherite tier represents the family in the main menu.
 */
public enum ItemFamily {
    RAPIER("rapier", ItemIds.IRON_RAPIER, ItemIds.DIAMOND_RAPIER, ItemIds.NETHERITE_RAPIER),
    WIND_BLADE("wind_blade", ItemIds.IRON_WIND_BLADE, ItemIds.DIAMOND_WIND_BLADE, ItemIds.NETHERITE_WIND_BLADE),
    GREATSWORD("greatsword", ItemIds.IRON_GREATSWORD, ItemIds.DIAMOND_GREATSWORD, ItemIds.NETHERITE_GREATSWORD),
    SCYTHE("scythe", ItemIds.IRON_SCYTHE, ItemIds.DIAMOND_SCYTHE, ItemIds.NETHERITE_SCYTHE);

    /** Language keys of the tiers, in the same order as {@link #tiers()}. */
    public static final List<String> TIER_KEYS = List.of("iron", "diamond", "netherite");

    private final String key;
    private final List<String> tiers;

    ItemFamily(String key, String iron, String diamond, String netherite) {
        this.key = key;
        this.tiers = List.of(iron, diamond, netherite);
    }

    /** The key under {@code messages.config.families}. */
    public String key() {
        return key;
    }

    public List<String> tiers() {
        return tiers;
    }

    /** The item shown for the whole family in the main menu. */
    public String iconItemId() {
        return tiers.getLast();
    }

    /** Whether the tier is made by a netherite smithing upgrade instead of a crafting recipe. */
    public boolean isUpgradeTier(String itemId) {
        return tiers.getLast().equals(itemId);
    }

    public static Optional<ItemFamily> of(String itemId) {
        for (ItemFamily family : values()) {
            if (family.tiers.contains(itemId)) {
                return Optional.of(family);
            }
        }
        return Optional.empty();
    }
}
