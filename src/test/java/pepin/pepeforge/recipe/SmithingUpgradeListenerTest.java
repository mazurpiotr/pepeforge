package pepin.pepeforge.recipe;

import org.bukkit.Material;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.Attribute;
import org.bukkit.NamespacedKey;
import org.bukkit.event.inventory.PrepareSmithingEvent;
import org.bukkit.event.inventory.SmithItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.SmithingInventory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockbukkit.mockbukkit.MockBukkit;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.ItemIds;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.weapons.rapier.RapierItemUpdater;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SmithingUpgradeListenerTest {

    @BeforeAll
    static void startServer() {
        MockBukkit.mock();
    }

    @AfterAll
    static void stopServer() {
        MockBukkit.unmock();
    }

    static Stream<Arguments> upgrades() {
        return Stream.of(
                Arguments.of(ItemIds.DIAMOND_RAPIER, ItemIds.NETHERITE_RAPIER, Material.DIAMOND_SWORD),
                Arguments.of(ItemIds.DIAMOND_GREATSWORD, ItemIds.NETHERITE_GREATSWORD, Material.DIAMOND_SWORD),
                Arguments.of(ItemIds.DIAMOND_WIND_BLADE, ItemIds.NETHERITE_WIND_BLADE, Material.DIAMOND_SWORD),
                Arguments.of(ItemIds.DIAMOND_SCYTHE, ItemIds.NETHERITE_SCYTHE, Material.DIAMOND_HOE));
    }

    @ParameterizedTest
    @MethodSource("upgrades")
    void availableUpgradeProducesTheNetheriteTier(String baseId, String resultId, Material baseMaterial) {
        Fixture f = new Fixture(baseId, baseMaterial, true);

        f.listener.onPrepareSmithing(f.prepareEvent);

        verify(f.prepareEvent).setResult(f.result);
        verify(f.factory).create(resultId);
    }

    @ParameterizedTest
    @MethodSource("upgrades")
    void unavailableUpgradeIsBlockedInsteadOfFallingBackToVanilla(String baseId, String resultId,
            Material baseMaterial) {
        Fixture f = new Fixture(baseId, baseMaterial, false);

        f.listener.onPrepareSmithing(f.prepareEvent);
        f.listener.onSmithItem(f.smithEvent);

        verify(f.availability, atLeastOnce()).isUpgradeAvailable(baseId, resultId);
        assertEquals(Material.AIR, f.preparedResult().getType());
        verify(f.smithEvent).setCancelled(true);
        verify(f.factory, never()).create(anyString());
    }

    @Test
    void customItemWithoutAnUpgradeIsBlockedInsteadOfBecomingNetherite() {
        Fixture f = new Fixture(ItemIds.EMBERFANG, Material.DIAMOND_SWORD, true);

        f.listener.onPrepareSmithing(f.prepareEvent);

        assertEquals(Material.AIR, f.preparedResult().getType());
        verify(f.factory, never()).create(anyString());
    }

    @Test
    void upgradeKeepsDataTheBaseGainedButNotItsPepeForgeState() {
        NamespacedKey itemId = new NamespacedKey("pepeforge", "item_id");
        NamespacedKey foreignTag = new NamespacedKey("soulbound", "owner");
        NamespacedKey ownModifier = new NamespacedKey("pepeforge", "netherite_greatsword_attack_damage");
        NamespacedKey staleModifier = new NamespacedKey("pepeforge", "diamond_greatsword_attack_damage");
        NamespacedKey foreignModifier = new NamespacedKey("otherplugin", "luck");

        ItemStack base = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta baseMeta = base.getItemMeta();
        baseMeta.getPersistentDataContainer().set(itemId, PersistentDataType.STRING, ItemIds.DIAMOND_GREATSWORD);
        baseMeta.getPersistentDataContainer().set(foreignTag, PersistentDataType.STRING, "Steve");
        baseMeta.addAttributeModifier(Attribute.ATTACK_DAMAGE, new AttributeModifier(staleModifier, 6.0,
                AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND));
        baseMeta.addAttributeModifier(Attribute.LUCK, new AttributeModifier(foreignModifier, 1.0,
                AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.ANY));
        baseMeta.setUnbreakable(true);
        baseMeta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);
        ((Repairable) baseMeta).setRepairCost(7);
        ((Damageable) baseMeta).setDamage(12);
        baseMeta.addEnchant(Enchantment.SHARPNESS, 5, true);
        base.setItemMeta(baseMeta);

        ItemStack result = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta resultMeta = result.getItemMeta();
        resultMeta.getPersistentDataContainer().set(itemId, PersistentDataType.STRING, ItemIds.NETHERITE_GREATSWORD);
        resultMeta.addAttributeModifier(Attribute.ATTACK_DAMAGE, new AttributeModifier(ownModifier, 8.0,
                AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND));
        result.setItemMeta(resultMeta);

        SmithingUpgradeListener.copyPlayerData(base, result);

        ItemMeta upgraded = result.getItemMeta();
        assertEquals(ItemIds.NETHERITE_GREATSWORD,
                upgraded.getPersistentDataContainer().get(itemId, PersistentDataType.STRING));
        assertEquals("Steve", upgraded.getPersistentDataContainer().get(foreignTag, PersistentDataType.STRING));
        assertEquals(java.util.List.of(ownModifier), upgraded.getAttributeModifiers(Attribute.ATTACK_DAMAGE).stream()
                .map(AttributeModifier::getKey).toList());
        assertEquals(java.util.List.of(foreignModifier), upgraded.getAttributeModifiers(Attribute.LUCK).stream()
                .map(AttributeModifier::getKey).toList());
        assertTrue(upgraded.isUnbreakable());
        assertTrue(upgraded.hasItemFlag(ItemFlag.HIDE_UNBREAKABLE));
        assertEquals(7, ((Repairable) upgraded).getRepairCost());
        assertEquals(12, ((Damageable) upgraded).getDamage());
        assertEquals(5, upgraded.getEnchantLevel(Enchantment.SHARPNESS));
    }

    private static final class Fixture {
        final ItemFactory factory = mock(ItemFactory.class);
        final ItemAvailabilityService availability = mock(ItemAvailabilityService.class);
        final ItemStack result = new ItemStack(Material.NETHERITE_SWORD);
        final PrepareSmithingEvent prepareEvent = mock(PrepareSmithingEvent.class);
        final SmithItemEvent smithEvent = mock(SmithItemEvent.class);
        final SmithingUpgradeListener listener;

        Fixture(String baseId, Material baseMaterial, boolean upgradeAvailable) {
            ItemStack base = new ItemStack(baseMaterial);
            SmithingInventory inventory = mock(SmithingInventory.class);
            when(inventory.getItem(0)).thenReturn(new ItemStack(Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE));
            when(inventory.getItem(1)).thenReturn(base);
            when(inventory.getItem(2)).thenReturn(new ItemStack(Material.NETHERITE_INGOT));
            when(prepareEvent.getInventory()).thenReturn(inventory);
            when(smithEvent.getInventory()).thenReturn(inventory);
            ItemIdentificationService identification = mock(ItemIdentificationService.class);
            when(identification.getItemId(base)).thenReturn(baseId);
            when(availability.isUpgradeAvailable(anyString(), anyString())).thenReturn(upgradeAvailable);
            when(factory.create(anyString())).thenReturn(result);
            listener = new SmithingUpgradeListener(factory, identification, availability,
                    mock(RapierItemUpdater.class));
        }

        ItemStack preparedResult() {
            var captor = org.mockito.ArgumentCaptor.forClass(ItemStack.class);
            verify(prepareEvent).setResult(captor.capture());
            return captor.getValue();
        }
    }
}
