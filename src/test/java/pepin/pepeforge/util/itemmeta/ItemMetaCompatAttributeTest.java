package pepin.pepeforge.util.itemmeta;

import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ItemMetaCompatAttributeTest {

    private static final NamespacedKey KEY = new NamespacedKey("pepeforge", "test_attack_damage");

    @Test
    void metaWithoutModifiersIsNotQueriedBecauseCraftBukkitThrows() {
        ItemMeta meta = mock(ItemMeta.class);
        when(meta.hasAttributeModifiers()).thenReturn(false);
        when(meta.getAttributeModifiers(any(Attribute.class))).thenThrow(new NullPointerException("attributeModifiers"));

        assertFalse(ItemMetaCompat.removeAttributeModifier(meta, Attribute.ATTACK_DAMAGE, KEY));
        verify(meta, never()).getAttributeModifiers(any(Attribute.class));
    }

    @Test
    void onlyTheModifierWithTheMatchingKeyIsRemoved() {
        AttributeModifier owned = modifier(KEY);
        AttributeModifier foreign = modifier(new NamespacedKey("other", "bonus"));
        ItemMeta meta = mock(ItemMeta.class);
        when(meta.hasAttributeModifiers()).thenReturn(true);
        when(meta.getAttributeModifiers(Attribute.ATTACK_DAMAGE)).thenReturn(List.of(owned, foreign));
        when(meta.removeAttributeModifier(Attribute.ATTACK_DAMAGE, owned)).thenReturn(true);

        assertTrue(ItemMetaCompat.removeAttributeModifier(meta, Attribute.ATTACK_DAMAGE, KEY));
        verify(meta).removeAttributeModifier(Attribute.ATTACK_DAMAGE, owned);
        verify(meta, never()).removeAttributeModifier(Attribute.ATTACK_DAMAGE, foreign);
    }

    private static AttributeModifier modifier(NamespacedKey key) {
        return new AttributeModifier(key, 1.0D, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND);
    }
}
