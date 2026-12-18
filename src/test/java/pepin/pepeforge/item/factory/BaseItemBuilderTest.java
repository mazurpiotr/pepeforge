package pepin.pepeforge.item.factory;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockito.MockedStatic;
import pepin.pepeforge.item.ItemNameColor;
import pepin.pepeforge.item.ItemRarity;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.util.env.ServerEnv;
import pepin.pepeforge.util.itemmeta.DataComponentCompat;
import pepin.pepeforge.util.itemmeta.ItemMetaCompat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

class BaseItemBuilderTest {

    private static final NamespacedKey ITEM_ID_KEY = new NamespacedKey("pepeforge", "item_id");
    private static final NamespacedKey MODEL_KEY = new NamespacedKey("pepeforge", "test_blade");

    private PluginLang lang;

    @BeforeAll
    static void startServer() {
        MockBukkit.mock();
    }

    @AfterAll
    static void stopServer() {
        MockBukkit.unmock();
    }

    @BeforeEach
    void setUp() {
        lang = mock(PluginLang.class);
        when(lang.getItemNameForLang("test_blade", "en_us")).thenReturn("Test Blade");
        when(lang.getItemLoreForLang("test_blade", "en_us"))
                .thenAnswer(call -> new ArrayList<>(List.of("First line", "Rare", "---")));
    }

    @Test
    void buildsFallbackMetadataIdentityModelAttributesAndRarityColor() {
        BaseItemBuilder builder = new BaseItemBuilder(ITEM_ID_KEY, lang, () -> false, () -> "en_us");
        ItemSpec spec = spec(0);

        try (MockedStatic<ItemMetaCompat> metadata = mockStatic(ItemMetaCompat.class, CALLS_REAL_METHODS)) {
            ItemStack item = builder.create(spec);
            ItemMeta meta = item.getItemMeta();

            assertEquals(Material.DIAMOND_SWORD, item.getType());
            assertEquals(ItemNameColor.DIAMOND.formatLegacy("Test Blade"), ItemMetaCompat.getItemName(meta));
            assertEquals(ItemNameColor.DIAMOND.formatLegacy("Test Blade"), ItemMetaCompat.getDisplayName(meta));
            assertEquals(List.of("First line", ItemRarity.EPIC.formatLegacy("Rare"), "---"), meta.getLore());
            assertEquals("test_blade",
                    meta.getPersistentDataContainer().get(ITEM_ID_KEY, PersistentDataType.STRING));

            Collection<AttributeModifier> attributeModifiers = meta.getAttributeModifiers(Attribute.ATTACK_DAMAGE);
            assertNotNull(attributeModifiers);
            List<AttributeModifier> modifiers = new ArrayList<>(attributeModifiers);
            assertEquals(1, modifiers.size());
            assertEquals(6.0D, modifiers.getFirst().getAmount());
            assertEquals(new NamespacedKey("pepeforge", "test_blade_attack_damage"),
                    modifiers.getFirst().getKey());
            metadata.verify(() -> ItemMetaCompat.setCustomModelData(any(ItemMeta.class), eq(1234)), times(1));
            metadata.verify(() -> ItemMetaCompat.setItemModel(any(ItemMeta.class), eq(MODEL_KEY)), times(1));
        }
    }

    @Test
    void appliesStackLimitAndClientTranslationDataWhenSupported() {
        BaseItemBuilder builder = new BaseItemBuilder(ITEM_ID_KEY, lang, () -> true, () -> "en_us");

        try (MockedStatic<ServerEnv> environment = mockStatic(ServerEnv.class);
                MockedStatic<DataComponentCompat> components = mockStatic(DataComponentCompat.class)) {
            environment.when(ServerEnv::hasDataComponentApi).thenReturn(true);

            ItemStack item = builder.create(spec(16));

            components.verify(() -> DataComponentCompat.applyMaxStackSize(item, 16), times(1));
            components.verify(() -> DataComponentCompat.applyTranslatableItemTextData(
                    item,
                    "item.pepeforge.test_blade.name",
                    ItemNameColor.DIAMOND.colorName(),
                    List.of(
                            "item.pepeforge.test_blade.lore.1",
                            "item.pepeforge.test_blade.lore.2",
                            "item.pepeforge.test_blade.lore.3"),
                    Arrays.asList(null, ItemRarity.EPIC.colorName(), null)), times(1));
        }
    }

    private ItemSpec spec(int maxStackSize) {
        return new ItemSpec(
                "test_blade",
                Material.DIAMOND_SWORD,
                "test_blade",
                "item.pepeforge.test_blade",
                3,
                ItemRarity.EPIC,
                ItemNameColor.DIAMOND,
                1234,
                MODEL_KEY,
                List.of(new ItemAttributeSpec(Attribute.ATTACK_DAMAGE, "attack_damage", 6.0D)),
                maxStackSize);
    }
}
