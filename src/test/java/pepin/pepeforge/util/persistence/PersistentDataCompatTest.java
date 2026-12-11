package pepin.pepeforge.util.persistence;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import pepin.pepeforge.item.ItemRegistry;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.lang.PluginLang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;

class PersistentDataCompatTest {

    private JavaPlugin plugin;
    private NamespacedKey itemIdKey;

    @BeforeEach
    void setUp() {
        MockBukkit.mock();
        plugin = MockBukkit.createMockPlugin("pepeforge");
        itemIdKey = new NamespacedKey(plugin, "item_id");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void valueOfAnotherTypeReadsAsMissing() {
        PersistentDataContainer container = itemWithNumericId().getItemMeta().getPersistentDataContainer();

        assertNull(PersistentDataCompat.get(container, itemIdKey, PersistentDataType.STRING));
        assertEquals("fallback",
                PersistentDataCompat.getOrDefault(container, itemIdKey, PersistentDataType.STRING, "fallback"));
        assertEquals(1, PersistentDataCompat.get(container, itemIdKey, PersistentDataType.INTEGER));
    }

    @Test
    void numericItemIdIsNotACustomItem() {
        ItemIdentificationService identification = new ItemIdentificationService(plugin, mock(ItemRegistry.class),
                mock(PluginLang.class));
        ItemStack item = itemWithNumericId();

        assertNull(identification.getItemId(item));
        assertFalse(identification.matches(item, "katana"));
    }

    private ItemStack itemWithNumericId() {
        ItemStack item = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(itemIdKey, PersistentDataType.INTEGER, 1);
        item.setItemMeta(meta);
        return item;
    }
}
