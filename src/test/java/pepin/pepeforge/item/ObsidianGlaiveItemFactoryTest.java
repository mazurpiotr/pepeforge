package pepin.pepeforge.item;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockito.MockedStatic;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.util.itemmeta.AttackAnimationCompat;
import pepin.pepeforge.util.itemmeta.AttackRangeCompat;
import pepin.pepeforge.util.itemmeta.ItemMetaCompat;
import pepin.pepeforge.weapons.obsidianglaive.ObsidianGlaiveDefinition;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ObsidianGlaiveItemFactoryTest {
    private JavaPlugin plugin;
    private PluginLang lang;
    private YamlConfiguration config;
    private ItemRuntime runtime;
    private ItemFactory factory;
    private MockedStatic<AttackAnimationCompat> animation;
    private MockedStatic<AttackRangeCompat> range;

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
        plugin = mock(JavaPlugin.class);
        lang = mock(PluginLang.class);
        config = new YamlConfiguration();
        config.set("translations.use_client_side", false);
        when(plugin.getName()).thenReturn("PepeForge");
        when(plugin.namespace()).thenReturn("pepeforge");
        when(plugin.getConfig()).thenReturn(config);
        when(plugin.getLogger()).thenReturn(mock(Logger.class));
        when(lang.getItemNameForLang(anyString(), anyString())).thenAnswer(call -> call.getArgument(0));
        when(lang.getItemLoreForLang(anyString(), anyString())).thenAnswer(call -> new ArrayList<>(
                List.of("---", "Attack", "Left-click", "One-Handed", "Rare", "---")));
        when(lang.getTextForLang(anyString(), anyString())).thenAnswer(call -> call.getArgument(0));
        animation = mockStatic(AttackAnimationCompat.class);
        animation.when(() -> AttackAnimationCompat.apply(any(ItemStack.class), anyBoolean())).thenReturn(true);
        range = mockStatic(AttackRangeCompat.class);
        range.when(() -> AttackRangeCompat.apply(any(ItemStack.class), anyDouble(), anyDouble(),
                anyDouble(), anyDouble(), anyDouble())).thenReturn(true);
        runtime = ItemFactoryTestSupport.createRuntime(plugin, lang, null);
        factory = runtime.factory();
    }

    @AfterEach
    void closeCompatibilityMocks() {
        range.close();
        animation.close();
    }

    @Test
    void canonicalItemHasLogicalIdentityModelAndDiamondSwordStats() {
        try (MockedStatic<ItemMetaCompat> metadata = mockStatic(ItemMetaCompat.class, CALLS_REAL_METHODS)) {
            ItemStack item = factory.create(ItemIds.OBSIDIAN_GLAIVE);

            assertNotNull(item);
            assertEquals(Material.DIAMOND_SWORD, item.getType());
            assertEquals(ItemIds.OBSIDIAN_GLAIVE, runtime.identification().getItemId(item));
            assertTrue(runtime.identification().matches(item, ItemIds.OBSIDIAN_GLAIVE));
            assertTrue(runtime.registry().itemIds().contains(ItemIds.OBSIDIAN_GLAIVE));
            assertTrue(runtime.availability().enabledItemIds().contains(ItemIds.OBSIDIAN_GLAIVE));
            assertEquals(7.0, 1 + modifierTotal(item, Attribute.ATTACK_DAMAGE));
            assertEquals(1.6, 4 + modifierTotal(item, Attribute.ATTACK_SPEED), 0.000001);
            assertFalse(((Damageable) item.getItemMeta()).hasMaxDamage());
            metadata.verify(() -> ItemMetaCompat.setItemModel(any(ItemMeta.class),
                    eq(ObsidianGlaiveDefinition.MODEL_KEY)), atLeastOnce());
            animation.verify(() -> AttackAnimationCompat.apply(item, false));
            range.verify(() -> AttackRangeCompat.apply(item, 0.0, 4.0, 0.0, 4.0, 0.3));
        }
    }

    @Test
    void disabledItemIsNotRecognizedAsActive() {
        ItemStack item = factory.create(ItemIds.OBSIDIAN_GLAIVE);
        config.set("items.obsidian_glaive.enabled", false);

        assertTrue(runtime.identification().matches(item, ItemIds.OBSIDIAN_GLAIVE));
        assertFalse(runtime.availability().isEnabled(ItemIds.OBSIDIAN_GLAIVE));
        assertFalse(runtime.availability().isRecipeEnabled(ItemIds.OBSIDIAN_GLAIVE));
        assertFalse(runtime.availability().enabledItemIds().contains(ItemIds.OBSIDIAN_GLAIVE));
    }

    private double modifierTotal(ItemStack item, Attribute attribute) {
        var modifiers = item.getItemMeta().getAttributeModifiers(attribute);
        return modifiers == null ? 0.0 : modifiers.stream().mapToDouble(AttributeModifier::getAmount).sum();
    }
}
