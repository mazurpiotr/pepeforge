package pepin.pepeforge.item;

import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import pepin.pepeforge.item.factory.BaseItemBuilder;
import pepin.pepeforge.item.factory.DefaultItemRegistryFactory;
import pepin.pepeforge.item.text.ItemTextRenderer;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.util.itemmeta.ItemMetaCompat;
import pepin.pepeforge.weapons.greatsword.GreatswordTier;
import pepin.pepeforge.weapons.crescentkhopesh.CrescentKhopeshSettings;
import pepin.pepeforge.weapons.crimsonsword.CrimsonSwordManager;
import pepin.pepeforge.weapons.emberfang.EmberfangItemUpdater;
import pepin.pepeforge.weapons.obsidianglaive.ObsidianGlaiveItemState;
import pepin.pepeforge.weapons.rapier.RapierItemUpdater;
import pepin.pepeforge.weapons.solarshield.SolarShieldVisualUpdater;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ItemFactoryIntegrationTest {

    private static final NamespacedKey ITEM_ID_KEY = new NamespacedKey("pepeforge", "item_id");

    private ItemRegistry registry;
    private ItemFactory factory;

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
        PluginLang lang = mock(PluginLang.class);
        when(lang.getItemNameForLang(anyString(), anyString())).thenAnswer(call -> call.getArgument(0));
        when(lang.getItemLoreForLang(anyString(), anyString())).thenAnswer(call -> lore());

        BaseItemBuilder builder = new BaseItemBuilder(ITEM_ID_KEY, lang, () -> false, () -> "en_us");
        ItemTextRenderer renderer = mock(ItemTextRenderer.class);
        when(renderer.formatNumber(anyDouble())).thenReturn("4");

        registry = DefaultItemRegistryFactory.create(
                builder,
                renderer,
                mock(ObsidianGlaiveItemState.class),
                mock(RapierItemUpdater.class),
                CrescentKhopeshSettings.fromConfig(new YamlConfiguration()),
                mock(CrimsonSwordManager.class),
                mock(SolarShieldVisualUpdater.class),
                mock(EmberfangItemUpdater.class));
        factory = new ItemFactory(registry);
    }

    @Test
    void createsEveryCanonicalItemWithItsRegisteredIdentity() {
        assertEquals(ItemIds.ALL, registry.itemIds());

        for (String itemId : ItemIds.ALL) {
            ItemStack item = factory.create(itemId);

            assertFalse(item.getType().isAir(), itemId);
            assertEquals(itemId, item.getItemMeta().getPersistentDataContainer()
                    .get(ITEM_ID_KEY, PersistentDataType.STRING), itemId);
        }
    }

    @Test
    void greatswordsUpdateOnlyTheirOwnSpeedModifierOnExistingWeapons() {
        ConfiguredItemUpdater updater = new ConfiguredItemUpdater(ITEM_ID_KEY, Map.of());
        for (GreatswordTier tier : GreatswordTier.values()) {
            ItemStack item = factory.create(tier.itemId());
            String name = tier.itemId() + "_attack_speed";
            Damageable meta = (Damageable) item.getItemMeta();
            assertEquals(-2.6D, meta.getAttributeModifiers(Attribute.ATTACK_SPEED).iterator().next().getAmount());
            ItemMetaCompat.removeAttributeModifier(meta, Attribute.ATTACK_SPEED, new NamespacedKey("pepeforge", name));
            ItemMetaCompat.addMainHandAttribute(meta, Attribute.ATTACK_SPEED, name, -0.5D);
            ItemMetaCompat.addMainHandAttribute(meta, Attribute.ATTACK_SPEED, "other_bonus", 0.25D);
            meta.setDamage(42);
            item.setItemMeta(meta);

            assertTrue(updater.refresh(item));
            assertFalse(updater.refresh(item));
            assertEquals(42, ((Damageable) item.getItemMeta()).getDamage());
            assertEquals(List.of(-2.6D, 0.25D), item.getItemMeta().getAttributeModifiers(Attribute.ATTACK_SPEED)
                    .stream().map(AttributeModifier::getAmount).sorted().toList());
        }
    }

    @Test
    void grantsAFullStackOfKnivesAndASingleWeapon() {
        ItemStack knives = factory.createGrant(ItemIds.THROWING_KNIFE);
        assertTrue(knives.getAmount() > 1);
        assertEquals(knives.getMaxStackSize(), knives.getAmount());

        assertEquals(1, factory.createGrant(ItemIds.ANCHOR).getAmount());
    }

    private List<String> lore() {
        List<String> lore = new ArrayList<>();
        for (int index = 1; index <= 20; index++) {
            lore.add("Lore " + index);
        }
        return lore;
    }
}
