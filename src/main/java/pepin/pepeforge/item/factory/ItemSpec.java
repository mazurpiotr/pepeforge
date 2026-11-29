package pepin.pepeforge.item.factory;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import pepin.pepeforge.item.ItemNameColor;
import pepin.pepeforge.item.ItemRarity;

import java.util.List;
import java.util.Objects;

public record ItemSpec(
        @NonNull String itemId,
        @NonNull Material baseMaterial,
        @NonNull String langPath,
        @NonNull String translationKeyBase,
        int loreLineCount,
        @NonNull ItemRarity rarity,
        @NonNull ItemNameColor nameColor,
        int customModelData,
        @Nullable NamespacedKey modelKey,
        @NonNull List<@NonNull ItemAttributeSpec> attributes,
        int maxStackSize) {

    public ItemSpec {
        Objects.requireNonNull(itemId, "Item id");
        Objects.requireNonNull(baseMaterial, "Base material");
        Objects.requireNonNull(langPath, "Language path");
        Objects.requireNonNull(translationKeyBase, "Translation key base");
        Objects.requireNonNull(rarity, "Rarity");
        Objects.requireNonNull(nameColor, "Name color");
        attributes = List.copyOf(Objects.requireNonNull(attributes, "Attributes"));
        if (itemId.isBlank() || langPath.isBlank() || translationKeyBase.isBlank()) {
            throw new IllegalArgumentException("Item id and text paths must not be blank");
        }
        if (loreLineCount < 0 || customModelData < 0 || maxStackSize < 0) {
            throw new IllegalArgumentException("Item spec numeric values must not be negative");
        }
    }

    public ItemSpec(String itemId, Material baseMaterial, String langPath, String translationKeyBase,
                    int loreLineCount, ItemRarity rarity, ItemNameColor nameColor, int customModelData,
                    NamespacedKey modelKey, List<ItemAttributeSpec> attributes) {
        this(itemId, baseMaterial, langPath, translationKeyBase, loreLineCount, rarity, nameColor,
                customModelData, modelKey, attributes, 0);
    }
}
