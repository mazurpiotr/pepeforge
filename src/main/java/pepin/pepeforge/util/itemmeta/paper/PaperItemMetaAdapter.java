package pepin.pepeforge.util.itemmeta.paper;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.inventory.meta.ItemMeta;
import pepin.pepeforge.util.itemmeta.ItemMetaAdapter;

import java.util.List;
import java.util.stream.Collectors;

public final class PaperItemMetaAdapter implements ItemMetaAdapter {

    /** Section-sign legacy text that keeps hex colours in Spigot's {@code §x§r§r§g§g§b§b} form. */
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.builder()
            .character(LegacyComponentSerializer.SECTION_CHAR)
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    @Override
    public void setDisplayName(ItemMeta meta, String name) {
        meta.customName(parse(name));
    }

    @Override
    public void setItemName(ItemMeta meta, String name) {
        meta.itemName(parse(name));
    }

    @Override
    public String getDisplayName(ItemMeta meta) {
        Component component = meta.customName();
        return component == null ? null : serialize(component);
    }

    @Override
    public String getItemName(ItemMeta meta) {
        Component component = meta.itemName();
        return component == null ? null : serialize(component);
    }

    @Override
    public void setLore(ItemMeta meta, List<String> lore) {
        if (lore == null) {
            meta.lore(null);
            return;
        }
        meta.lore(lore.stream().map(PaperItemMetaAdapter::parse).collect(Collectors.toList()));
    }

    @Override
    public boolean copyCustomName(ItemMeta source, ItemMeta target) {
        Component name = source.customName();
        Component itemName = source.hasItemName() ? source.itemName() : null;
        if (name == null || name.equals(itemName)) {
            return false;
        }
        // The component itself keeps hex colours, fonts and hover or click events.
        target.customName(name);
        return true;
    }

    private static Component parse(String text) {
        return text == null ? null : LEGACY.deserialize(text);
    }

    private static String serialize(Component component) {
        return component == null ? null : LEGACY.serialize(component);
    }
}