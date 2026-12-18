package pepin.pepeforge.weapons.obsidianglaive;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockito.MockedStatic;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.ItemFactoryTestSupport;
import pepin.pepeforge.item.ItemIds;
import pepin.pepeforge.item.ItemMigrator;
import pepin.pepeforge.item.ItemRuntime;
import pepin.pepeforge.item.text.ItemTextRenderer;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.util.itemmeta.AttackAnimationCompat;
import pepin.pepeforge.util.itemmeta.AttackRangeCompat;
import pepin.pepeforge.util.itemmeta.ItemMetaCompat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ObsidianGlaiveItemStateTest {
    private JavaPlugin plugin;
    private PluginLang lang;
    private YamlConfiguration config;
    private ItemRuntime runtime;
    private ItemFactory factory;
    private ObsidianGlaiveItemState state;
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
        state = new ObsidianGlaiveItemState(plugin, ObsidianGlaiveSettings.fromConfig(config));
        runtime = ItemFactoryTestSupport.createRuntime(plugin, lang, null, new ItemTextRenderer(plugin, lang), state);
        factory = runtime.factory();
    }

    @AfterEach
    void closeCompatibilityMocks() {
        range.close();
        animation.close();
    }

    @Test
    void comboPreparesTwoWhacksThenNativeSpearAnimationAndReach() {
        ItemStack item = factory.create(ItemIds.OBSIDIAN_GLAIVE);

        state.prepare(item, 1);
        assertEquals(1, state.getStage(item));
        state.prepare(item, 2);
        assertEquals(2, state.getStage(item.clone()));
        animation.verify(() -> AttackAnimationCompat.apply(item, false));
        animation.verify(() -> AttackAnimationCompat.apply(item, true));
        range.verify(() -> AttackRangeCompat.apply(item, 0.0, 4.0, 0.0, 4.0, 0.3));
        range.verify(() -> AttackRangeCompat.apply(item, 0.0, 4.5, 0.0, 6.5, 0.125));
    }

    @Test
    void preparingCurrentStageDoesNotWriteItemMetadataOrCombatComponents() {
        ItemStack item = spy(factory.create(ItemIds.OBSIDIAN_GLAIVE));
        animation.clearInvocations();
        range.clearInvocations();
        try (MockedStatic<ItemMetaCompat> metadata = mockStatic(ItemMetaCompat.class, CALLS_REAL_METHODS)) {
            state.prepare(item, 0);
            state.prepare(item, 0);

            verify(item, never()).setItemMeta(any(ItemMeta.class));
            verify(item, never()).clone();
            verifyNoMetadataRewrite(metadata);
            animation.verifyNoInteractions();
            range.verifyNoInteractions();
        }
    }

    @Test
    void advancingBetweenCutsWritesOnlyTheComboStage() {
        ItemStack item = spy(factory.create(ItemIds.OBSIDIAN_GLAIVE));
        ItemMeta expected = item.getItemMeta();
        expected.getPersistentDataContainer().set(new NamespacedKey("pepeforge", "obsidian_glaive_stage"),
                PersistentDataType.INTEGER, 1);
        animation.clearInvocations();
        range.clearInvocations();
        try (MockedStatic<ItemMetaCompat> metadata = mockStatic(ItemMetaCompat.class, CALLS_REAL_METHODS)) {
            state.prepare(item, 1);

            assertEquals(expected, item.getItemMeta());
            verify(item).setItemMeta(any(ItemMeta.class));
            verify(item, never()).clone();
            verifyNoMetadataRewrite(metadata);
            animation.verifyNoInteractions();
            range.verifyNoInteractions();
        }
    }

    @Test
    void combatTransitionsDoNotRewriteConstantAttributesModelOrRevision() {
        ItemStack item = spy(factory.create(ItemIds.OBSIDIAN_GLAIVE));
        ItemMeta expected = item.getItemMeta();
        animation.clearInvocations();
        range.clearInvocations();
        try (MockedStatic<ItemMetaCompat> metadata = mockStatic(ItemMetaCompat.class, CALLS_REAL_METHODS)) {
            for (int stage : new int[]{0, 1, 1, 2, 2, 0, 0}) {
                state.prepare(item, stage);
            }

            assertEquals(expected, item.getItemMeta());
            verify(item, times(3)).setItemMeta(any(ItemMeta.class));
            verify(item, never()).clone();
            verifyNoMetadataRewrite(metadata);
            animation.verify(() -> AttackAnimationCompat.apply(item, true));
            animation.verify(() -> AttackAnimationCompat.apply(item, false));
            animation.verifyNoMoreInteractions();
            range.verify(() -> AttackRangeCompat.apply(item, 0.0, 4.5, 0.0, 6.5, 0.125));
            range.verify(() -> AttackRangeCompat.apply(item, 0.0, 4.0, 0.0, 4.0, 0.3));
            range.verifyNoMoreInteractions();
        }
    }

    @Test
    void startingCurrentEquipmentSessionOnlyRenewsTheToken() {
        ItemStack item = spy(factory.create(ItemIds.OBSIDIAN_GLAIVE));
        ItemMeta expected = item.getItemMeta();
        String previousIdentity = state.getIdentity(item);
        animation.clearInvocations();
        range.clearInvocations();
        try (MockedStatic<ItemMetaCompat> metadata = mockStatic(ItemMetaCompat.class, CALLS_REAL_METHODS)) {
            state.beginCombo(item);

            String identity = state.getIdentity(item);
            assertNotEquals(previousIdentity, identity);
            expected.getPersistentDataContainer().set(new NamespacedKey("pepeforge", "obsidian_glaive_identity"),
                    PersistentDataType.STRING, identity);
            assertEquals(expected, item.getItemMeta());
            verify(item).setItemMeta(any(ItemMeta.class));
            verify(item, never()).clone();
            verifyNoMetadataRewrite(metadata);
            animation.verifyNoInteractions();
            range.verifyNoInteractions();
        }
    }

    @Test
    void comboPreparationPreservesWearAppliedSinceThePreviousStage() {
        ItemStack item = factory.create(ItemIds.OBSIDIAN_GLAIVE);
        int damage = 0;
        for (int stage : new int[]{1, 2, 0, 1, 2, 0}) {
            ItemMeta meta = item.getItemMeta();
            ((Damageable) meta).setDamage(++damage);
            item.setItemMeta(meta);

            state.prepare(item, stage);

            assertEquals(damage, ((Damageable) item.getItemMeta()).getDamage());
        }
        assertFalse(((Damageable) item.getItemMeta()).hasMaxDamage());
    }

    @Test
    void twoHandedSuspensionRestoresDefaultReachOnceAndResumesTheFirstCut() {
        ItemStack item = spy(factory.create(ItemIds.OBSIDIAN_GLAIVE));
        state.prepare(item, 2);
        String identity = state.getIdentity(item);
        ItemMeta original = item.getItemMeta();
        animation.clearInvocations();
        range.clearInvocations();
        clearInvocations(item);
        try (MockedStatic<ItemMetaCompat> metadata = mockStatic(ItemMetaCompat.class, CALLS_REAL_METHODS)) {
            state.suspend(item);
            state.suspend(item);

            assertEquals(0, state.getStage(item));
            assertEquals(identity, state.getIdentity(item));
            assertTrue(state.hasCurrentRevision(item));
            verify(item).setItemMeta(any(ItemMeta.class));
            range.verify(() -> AttackRangeCompat.reset(item));
            animation.verify(() -> AttackAnimationCompat.apply(item, false));
            range.clearInvocations();
            animation.clearInvocations();

            state.prepare(item, 0);

            ItemMeta expected = original.clone();
            expected.getPersistentDataContainer().set(new NamespacedKey("pepeforge", "obsidian_glaive_stage"),
                    PersistentDataType.INTEGER, 0);
            assertEquals(expected, item.getItemMeta());
            range.verify(() -> AttackRangeCompat.apply(item, 0.0, 4.0, 0.0, 4.0, 0.3));
            animation.verify(() -> AttackAnimationCompat.apply(item, false));
            verifyNoMetadataRewrite(metadata);
            verify(item, never()).clone();
        }
    }

    @Test
    void suspensionRemovesOnlyTheOwnedFallbackRangeModifierAndPreservesWear() {
        range.when(() -> AttackRangeCompat.apply(any(ItemStack.class), anyDouble(), anyDouble(),
                anyDouble(), anyDouble(), anyDouble())).thenReturn(false);
        ItemStack item = factory.create(ItemIds.OBSIDIAN_GLAIVE);
        ItemMeta meta = item.getItemMeta();
        ((Damageable) meta).setDamage(17);
        meta.addAttributeModifier(Attribute.ENTITY_INTERACTION_RANGE, new AttributeModifier(
                new NamespacedKey("other", "reach"), 0.5,
                AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND));
        item.setItemMeta(meta);
        assertEquals(1.5D, modifierTotal(item, Attribute.ENTITY_INTERACTION_RANGE));

        state.suspend(item);

        assertEquals(0.5D, modifierTotal(item, Attribute.ENTITY_INTERACTION_RANGE));
        assertEquals(17, ((Damageable) item.getItemMeta()).getDamage());
        state.beginCombo(item);
        assertEquals(1.5D, modifierTotal(item, Attribute.ENTITY_INTERACTION_RANGE));
        assertEquals(17, ((Damageable) item.getItemMeta()).getDamage());
    }

    @Test
    void equippingCopiedRecipeResultsCreatesIndependentComboTokens() {
        ItemStack recipeResult = factory.create(ItemIds.OBSIDIAN_GLAIVE);
        ItemStack first = recipeResult.clone();
        ItemStack second = recipeResult.clone();
        assertEquals(state.getIdentity(first), state.getIdentity(second));

        state.beginCombo(first);
        state.prepare(first, 2);
        state.beginCombo(second);

        assertNotEquals(state.getIdentity(first), state.getIdentity(second));
        assertEquals(2, state.getStage(first));
        assertEquals(0, state.getStage(second));
        state.beginCombo(first);
        assertEquals(0, state.getStage(first));
    }

    @Test
    void stageChangesPreserveForeignAttributesEnchantmentsWearNameAndIdentity() {
        ItemStack item = factory.create(ItemIds.OBSIDIAN_GLAIVE);
        String identity = state.getIdentity(item);
        ItemMeta meta = item.getItemMeta();
        ItemMetaCompat.setDisplayName(meta, "Nightfall");
        ((Damageable) meta).setDamage(37);
        meta.addEnchant(Enchantment.SWEEPING_EDGE, 3, true);
        meta.addAttributeModifier(Attribute.ATTACK_DAMAGE, new AttributeModifier(
                new NamespacedKey("other", "bonus"), 2,
                AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND));
        item.setItemMeta(meta);

        for (int stage : new int[]{1, 2, 0, 1, 2}) {
            state.prepare(item, stage);
        }

        assertEquals(identity, state.getIdentity(item));
        assertEquals("Nightfall", ItemMetaCompat.getDisplayName(item.getItemMeta()));
        assertEquals(37, ((Damageable) item.getItemMeta()).getDamage());
        assertEquals(3, item.getEnchantmentLevel(Enchantment.SWEEPING_EDGE));
        assertEquals(2, item.getItemMeta().getAttributeModifiers(Attribute.ATTACK_DAMAGE).size());
        assertEquals(9, 1 + modifierTotal(item, Attribute.ATTACK_DAMAGE));
        assertEquals(1, item.getItemMeta().getAttributeModifiers(Attribute.ATTACK_SPEED).size());
    }

    @Test
    void reloadRefreshesOnceResetsComboAndPreservesWearAndIdentity() {
        ItemStack item = factory.create(ItemIds.OBSIDIAN_GLAIVE);
        state.prepare(item, 2);
        String identity = state.getIdentity(item);
        ItemMeta meta = item.getItemMeta();
        ((Damageable) meta).setDamage(53);
        item.setItemMeta(meta);
        assertFalse(state.refresh(item));
        config.set("mechanics.obsidian_glaive.damage", 10.0);
        assertEquals(7, 1 + modifierTotal(factory.create(ItemIds.OBSIDIAN_GLAIVE), Attribute.ATTACK_DAMAGE));
        ObsidianGlaiveItemState reloaded = new ObsidianGlaiveItemState(plugin, ObsidianGlaiveSettings.fromConfig(config));

        assertFalse(reloaded.hasCurrentRevision(item));
        assertTrue(reloaded.refresh(item));
        assertFalse(reloaded.refresh(item));
        assertTrue(reloaded.hasCurrentRevision(item));
        assertEquals(0, reloaded.getStage(item));
        assertEquals(10, 1 + modifierTotal(item, Attribute.ATTACK_DAMAGE));
        assertEquals(53, ((Damageable) item.getItemMeta()).getDamage());
        assertEquals(identity, reloaded.getIdentity(item));
    }

    @Test
    void disabledStabKeepsWhack() {
        config.set("mechanics.obsidian_glaive.stab_enabled", false);
        state = new ObsidianGlaiveItemState(plugin, ObsidianGlaiveSettings.fromConfig(config));
        runtime = ItemFactoryTestSupport.createRuntime(plugin, lang, null, new ItemTextRenderer(plugin, lang), state);
        factory = runtime.factory();
        ItemStack item = factory.create(ItemIds.OBSIDIAN_GLAIVE);

        state.prepare(item, 2);

        assertEquals(0, state.getStage(item));
        animation.verify(() -> AttackAnimationCompat.apply(item, true), never());
        range.verify(() -> AttackRangeCompat.apply(item, 0.0, 4.0, 0.0, 4.0, 0.3));
    }

    @Test
    void missingRangeComponentUsesOwnedFallbackWithoutStackingModifiers() {
        range.when(() -> AttackRangeCompat.apply(any(ItemStack.class), anyDouble(), anyDouble(),
                anyDouble(), anyDouble(), anyDouble())).thenReturn(false);
        ItemStack item = factory.create(ItemIds.OBSIDIAN_GLAIVE);
        assertEquals(4.0, 3 + modifierTotal(item, Attribute.ENTITY_INTERACTION_RANGE));

        state.prepare(item, 2);
        state.prepare(item, 2);

        assertEquals(4.5, 3 + modifierTotal(item, Attribute.ENTITY_INTERACTION_RANGE));
        assertEquals(1, item.getItemMeta().getAttributeModifiers(Attribute.ENTITY_INTERACTION_RANGE).size());
        verify(plugin.getLogger(), times(1)).warning(contains("attack range component API"));
    }

    @Test
    void newlyCreatedItemsHaveCurrentRevisionAndIndependentIdentities() {
        ItemStack first = factory.create(ItemIds.OBSIDIAN_GLAIVE);
        ItemStack second = factory.create(ItemIds.OBSIDIAN_GLAIVE);

        assertTrue(state.hasCurrentRevision(first));
        assertEquals(0, state.getStage(first));
        assertNotNull(state.getIdentity(first));
        assertNotEquals(state.getIdentity(first), state.getIdentity(second));
    }

    @Test
    void rawIdentityCanBePreparedAndRefreshedWhenItemIsDisabled() {
        config.set("items.obsidian_glaive.enabled", false);
        ItemStack item = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "item_id"),
                PersistentDataType.STRING, "obsidian_glaive");
        item.setItemMeta(meta);

        assertTrue(runtime.identification().matches(item, ItemIds.OBSIDIAN_GLAIVE));
        assertFalse(runtime.availability().isEnabled(ItemIds.OBSIDIAN_GLAIVE));
        assertFalse(state.hasCurrentRevision(item));
        assertTrue(state.refresh(item));
        assertFalse(state.refresh(item));
        assertTrue(state.hasCurrentRevision(item));
        assertNotNull(state.getIdentity(item));
        state.prepare(item, 2);
        assertEquals(2, state.getStage(item));
        state.suspend(item);
        assertEquals(0, state.getStage(item));
        String identity = state.getIdentity(item);
        state.beginCombo(item);
        assertNotEquals(identity, state.getIdentity(item));
    }

    @Test
    void nullAndUnrelatedItemsAreNotMutated() {
        ItemStack unrelated = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta meta = unrelated.getItemMeta();
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "item_id"),
                PersistentDataType.STRING, "rapier");
        unrelated.setItemMeta(meta);
        ItemStack expected = unrelated.clone();

        for (ItemStack item : new ItemStack[]{null, new ItemStack(Material.AIR), unrelated}) {
            assertNull(state.getIdentity(item));
            assertEquals(0, state.getStage(item));
            assertFalse(state.hasCurrentRevision(item));
            assertFalse(state.refresh(item));
            state.prepare(item, 2);
            state.beginCombo(item);
            state.suspend(item);
        }

        assertEquals(expected, unrelated);
        animation.verifyNoInteractions();
        range.verifyNoInteractions();
    }

    @Test
    void stagesAreClampedAndNewServiceHasIndependentRevisionWithSameSettings() {
        ItemStack item = factory.create(ItemIds.OBSIDIAN_GLAIVE);
        state.prepare(item, Integer.MAX_VALUE);
        assertEquals(2, state.getStage(item));
        state.prepare(item, Integer.MIN_VALUE);
        assertEquals(0, state.getStage(item));
        String identity = state.getIdentity(item);
        ObsidianGlaiveItemState reloaded = new ObsidianGlaiveItemState(plugin,
                ObsidianGlaiveSettings.fromConfig(config));

        assertFalse(reloaded.hasCurrentRevision(item));
        assertTrue(reloaded.refresh(item));
        assertFalse(state.hasCurrentRevision(item));
        assertTrue(reloaded.hasCurrentRevision(item));
        assertEquals(identity, reloaded.getIdentity(item));
    }

    @Test
    void migratorUsesSharedRevisionAndHonorsItsActiveFlagForDisabledItems() {
        ItemStack item = factory.create(ItemIds.OBSIDIAN_GLAIVE);
        ItemMigrator migrator = new ItemMigrator(plugin, factory, runtime.identification(), runtime.availability(),
                runtime.rapierUpdater(), runtime.solarShieldUpdater(), false, state);
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().remove(new NamespacedKey(plugin, "obsidian_glaive_revision"));
        item.setItemMeta(meta);
        config.set("items.obsidian_glaive.enabled", false);

        assertFalse(migrator.migrateItem(item));
        assertFalse(state.hasCurrentRevision(item));
        migrator.setActive(true);
        assertTrue(migrator.migrateItem(item));
        assertTrue(state.hasCurrentRevision(item));
        assertFalse(migrator.migrateItem(item));
        assertFalse(state.refresh(item));
    }

    private double modifierTotal(ItemStack item, Attribute attribute) {
        var modifiers = item.getItemMeta().getAttributeModifiers(attribute);
        return modifiers == null ? 0.0 : modifiers.stream().mapToDouble(AttributeModifier::getAmount).sum();
    }

    private static void verifyNoMetadataRewrite(MockedStatic<ItemMetaCompat> metadata) {
        metadata.verify(() -> ItemMetaCompat.addMainHandAttribute(
                any(ItemMeta.class), any(Attribute.class), anyString(), anyDouble()), never());
        metadata.verify(() -> ItemMetaCompat.setItemModel(any(ItemMeta.class), any(NamespacedKey.class)), never());
    }
}
