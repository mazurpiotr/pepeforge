package pepin.pepeforge.item.text;

import java.util.Map;
import java.util.Objects;
import pepin.pepeforge.item.ItemNameColor;
import pepin.pepeforge.item.ItemRarity;

public record ItemTextDefinition(String langPath, String translationKeyBase, ItemRarity rarity,
                                 ItemNameColor nameColor, Map<Integer, String> loreKeys,
                                 Map<Integer, String> clientColors) {
    public ItemTextDefinition {
        Objects.requireNonNull(langPath);
        Objects.requireNonNull(translationKeyBase);
        Objects.requireNonNull(rarity);
        Objects.requireNonNull(nameColor);
        loreKeys = Map.copyOf(loreKeys);
        clientColors = Map.copyOf(clientColors);
    }

    public ItemTextDefinition(String langPath, String translationKeyBase, ItemRarity rarity,
                              ItemNameColor nameColor) {
        this(langPath, translationKeyBase, rarity, nameColor, Map.of(), Map.of());
    }

    public String loreKey(int index) {
        return translationKeyBase + ".lore." + loreKeys.getOrDefault(index, String.valueOf(index + 1));
    }
}
