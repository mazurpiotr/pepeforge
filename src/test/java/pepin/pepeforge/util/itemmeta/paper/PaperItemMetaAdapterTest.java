package pepin.pepeforge.util.itemmeta.paper;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaperItemMetaAdapterTest {

    private final PaperItemMetaAdapter adapter = new PaperItemMetaAdapter();

    @BeforeEach
    void setUp() {
        MockBukkit.mock();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void customNameIsCopiedWithHexColourAndHoverEvent() {
        Component name = Component.text("Duelist", TextColor.color(0x12AB34))
                .hoverEvent(HoverEvent.showText(Component.text("Forged by Steve")));
        ItemMeta source = meta(Material.DIAMOND_SWORD);
        source.customName(name);
        ItemMeta target = meta(Material.NETHERITE_SWORD);

        assertTrue(adapter.copyCustomName(source, target));

        assertEquals(name, target.customName());
    }

    @Test
    void nameEqualToTheItemNameIsNotTreatedAsCustom() {
        ItemMeta source = meta(Material.DIAMOND_SWORD);
        adapter.setItemName(source, "§bDiamond Greatsword");
        adapter.setDisplayName(source, "§bDiamond Greatsword");
        ItemMeta target = meta(Material.NETHERITE_SWORD);

        assertFalse(adapter.copyCustomName(source, target));

        assertNull(target.customName());
    }

    @Test
    void legacyTextKeepsHexColours() {
        ItemMeta meta = meta(Material.DIAMOND_SWORD);
        String hexName = "§x§1§2§a§b§3§4Duelist";

        adapter.setDisplayName(meta, hexName);

        assertEquals(TextColor.color(0x12AB34), meta.customName().color());
        assertEquals(hexName, adapter.getDisplayName(meta));
    }

    private static ItemMeta meta(Material material) {
        return new ItemStack(material).getItemMeta();
    }
}
