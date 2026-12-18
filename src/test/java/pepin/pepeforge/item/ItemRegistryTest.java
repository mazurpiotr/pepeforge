package pepin.pepeforge.item;

import org.junit.jupiter.api.Test;
import pepin.pepeforge.item.factory.ItemCreator;
import pepin.pepeforge.item.factory.ItemSpec;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ItemRegistryTest {

    @Test
    void registryContainsExactlyAllCanonicalIdsInCanonicalOrder() {
        List<ItemCreator> reversedCreators = creatorsFor(ItemIds.ALL);
        Collections.reverse(reversedCreators);

        ItemRegistry registry = new ItemRegistry(reversedCreators);

        assertEquals(ItemIds.ALL, registry.itemIds());
        assertThrows(UnsupportedOperationException.class, () -> registry.itemIds().add("another_item"));
    }

    @Test
    void resolvesCaseInsensitiveUserInputButRejectsUnknownInput() {
        ItemRegistry registry = completeRegistry();

        assertEquals(ItemIds.CRESCENT_BOW, registry.resolveId("CRESCENT_BOW").orElseThrow());
        assertEquals(ItemIds.ICE_RAPIER, registry.resolveId("Ice_Rapier").orElseThrow());
        assertTrue(registry.resolveId("missing_item").isEmpty());
        assertTrue(registry.resolveId(null).isEmpty());
    }

    @Test
    void rejectsDuplicateIds() {
        List<ItemCreator> creators = creatorsFor(ItemIds.ALL);
        creators.add(creator(ItemIds.CRESCENT_BOW));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new ItemRegistry(creators));

        assertTrue(error.getMessage().contains("Duplicate item id: " + ItemIds.CRESCENT_BOW));
    }

    @Test
    void rejectsMissingCanonicalIds() {
        List<String> ids = new ArrayList<>(ItemIds.ALL);
        ids.remove(ItemIds.CRESCENT_BOW);
        List<ItemCreator> creators = creatorsFor(ids);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new ItemRegistry(creators));

        assertTrue(error.getMessage().contains("missing=[" + ItemIds.CRESCENT_BOW + "]"));
    }

    @Test
    void rejectsUnexpectedIds() {
        List<String> ids = new ArrayList<>(ItemIds.ALL);
        ids.remove(ItemIds.CRESCENT_BOW);
        ids.add("unexpected_item");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new ItemRegistry(creatorsFor(ids)));

        assertTrue(error.getMessage().contains("missing=[" + ItemIds.CRESCENT_BOW + "]"));
        assertTrue(error.getMessage().contains("unexpected=[unexpected_item]"));
    }

    @Test
    void unknownCanonicalIdsCannotBeRequired() {
        ItemRegistry registry = completeRegistry();

        assertFalse(registry.contains("missing_item"));
        assertFalse(registry.contains(null));
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> registry.requireCreator("missing_item"));
        assertEquals("Unknown item id: missing_item", error.getMessage());
    }

    private ItemRegistry completeRegistry() {
        return new ItemRegistry(creatorsFor(ItemIds.ALL));
    }

    private List<ItemCreator> creatorsFor(List<String> itemIds) {
        return new ArrayList<>(itemIds.stream().map(this::creator).toList());
    }

    private ItemCreator creator(String itemId) {
        ItemSpec spec = mock(ItemSpec.class);
        when(spec.itemId()).thenReturn(itemId);
        ItemCreator creator = mock(ItemCreator.class);
        when(creator.spec()).thenReturn(spec);
        return creator;
    }
}
