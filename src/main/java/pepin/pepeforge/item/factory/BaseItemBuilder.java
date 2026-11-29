package pepin.pepeforge.item.factory;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jspecify.annotations.NonNull;
import pepin.pepeforge.item.ItemRarity;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.util.ColorUtil;
import pepin.pepeforge.util.env.ServerEnv;
import pepin.pepeforge.util.itemmeta.DataComponentCompat;
import pepin.pepeforge.util.itemmeta.ItemMetaCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class BaseItemBuilder {

    private static final @NonNull PersistentDataType<String, String> ITEM_ID_DATA_TYPE = Objects.requireNonNull(
            PersistentDataType.STRING);

    private final NamespacedKey itemIdKey;
    private final PluginLang lang;
    private final java.util.function.BooleanSupplier clientSideTranslations;
    private final java.util.function.Supplier<String> serverLanguage;

    public BaseItemBuilder(NamespacedKey itemIdKey, PluginLang lang,
                           java.util.function.BooleanSupplier clientSideTranslations,
                           java.util.function.Supplier<String> serverLanguage) {
        this.itemIdKey = Objects.requireNonNull(itemIdKey, "Item id key");
        this.lang = Objects.requireNonNull(lang, "Plugin language");
        this.clientSideTranslations = Objects.requireNonNull(clientSideTranslations, "Client translation setting");
        this.serverLanguage = Objects.requireNonNull(serverLanguage, "Server language");
    }

    public @NonNull ItemStack create(@NonNull ItemSpec spec) {
        Objects.requireNonNull(spec, "Item spec");
        ItemStack item = new ItemStack(spec.baseMaterial());
        ItemMeta meta = Objects.requireNonNull(item.getItemMeta(), "Item metadata");
        boolean useClientTranslations = clientSideTranslations.getAsBoolean()
                && ServerEnv.hasDataComponentApi();
        String language = Objects.requireNonNull(serverLanguage.get(), "Server language");
        String name = spec.nameColor().formatLegacy(lang.getItemNameForLang(spec.langPath(), language));
        List<String> lore = applyRarityColor(
                trimLore(lang.getItemLoreForLang(spec.langPath(), language), spec.loreLineCount()), spec.rarity());

        ItemMetaCompat.setItemName(meta, name);
        if (!useClientTranslations) {
            ItemMetaCompat.setDisplayName(meta, name);
        }
        ItemMetaCompat.setLore(meta, lore);
        if (spec.customModelData() > 0) {
            ItemMetaCompat.setCustomModelData(meta, spec.customModelData());
        }
        if (spec.modelKey() != null) {
            ItemMetaCompat.setItemModel(meta, spec.modelKey());
        }
        for (ItemAttributeSpec attribute : spec.attributes()) {
            ItemMetaCompat.addMainHandAttribute(meta, attribute.attribute(),
                    spec.itemId() + "_" + attribute.idSuffix(), attribute.value());
        }
        meta.getPersistentDataContainer().set(itemIdKey, ITEM_ID_DATA_TYPE, spec.itemId());
        item.setItemMeta(meta);

        if (spec.maxStackSize() > 0 && ServerEnv.hasDataComponentApi()) {
            DataComponentCompat.applyMaxStackSize(item, spec.maxStackSize());
        }
        if (useClientTranslations) {
            DataComponentCompat.applyTranslatableItemTextData(item,
                    spec.translationKeyBase() + ".name", spec.nameColor().colorName(),
                    buildLoreKeys(spec.translationKeyBase(), spec.loreLineCount()),
                    buildLoreColors(lore, spec.rarity()));
        }
        return item;
    }

    private List<String> buildLoreKeys(String baseKey, int count) {
        List<String> keys = new ArrayList<>(count);
        for (int index = 1; index <= count; index++) {
            keys.add(baseKey + ".lore." + index);
        }
        return keys;
    }

    private List<String> trimLore(List<String> lore, int maxLines) {
        return new ArrayList<>(lore.subList(0, Math.min(lore.size(), maxLines)));
    }

    private List<String> applyRarityColor(List<String> lore, ItemRarity rarity) {
        int rarityLineIndex = findRarityLineIndex(lore);
        if (rarityLineIndex >= 0 && rarityLineIndex < lore.size()) {
            lore.set(rarityLineIndex, rarity.formatLegacy(lore.get(rarityLineIndex)));
        }
        return lore;
    }

    private int findRarityLineIndex(List<String> lore) {
        if (lore.isEmpty()) {
            return -1;
        }
        int lastLineIndex = lore.size() - 1;
        return ColorUtil.stripLeadingColorCodes(lore.get(lastLineIndex)).matches("-+")
                ? lastLineIndex - 1
                : lastLineIndex;
    }

    private List<String> buildLoreColors(List<String> lore, ItemRarity rarity) {
        List<String> colors = new ArrayList<>(lore.size());
        int rarityLineIndex = findRarityLineIndex(lore);
        for (int index = 0; index < lore.size(); index++) {
            colors.add(index == rarityLineIndex ? rarity.colorName() : null);
        }
        return colors;
    }
}
