package pepin.pepeforge.util.itemmeta;

import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import pepin.pepeforge.util.env.AdventureReflect;
import pepin.pepeforge.util.env.PlatformAdapters;
import pepin.pepeforge.util.env.ServerEnv;
import pepin.pepeforge.util.itemmeta.spigot.SpigotItemMetaAdapter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

public final class ItemMetaCompat {

    private static final ItemMetaAdapter ADAPTER = createAdapter();

    private ItemMetaCompat() {
    }

    public static void setDisplayName(ItemMeta meta, String name) {
        ADAPTER.setDisplayName(meta, name);
    }


    public static void setItemName(ItemMeta meta, String name) {
        ADAPTER.setItemName(meta, name);
    }


    public static String getDisplayName(ItemMeta meta) {
        return ADAPTER.getDisplayName(meta);
    }


    public static String getItemName(ItemMeta meta) {
        return ADAPTER.getItemName(meta);
    }


    /** Copies a name the player gave the item, keeping all formatting the platform supports. */
    public static boolean copyCustomName(ItemMeta source, ItemMeta target) {
        return ADAPTER.copyCustomName(source, target);
    }

    public static void setLore(ItemMeta meta, List<String> lore) {
        ADAPTER.setLore(meta, lore);
    }


    public static void setCustomModelData(ItemMeta meta, int value) {
        CustomModelDataComponent component = meta.getCustomModelDataComponent();
        component.setFloats(List.of((float) value));
        meta.setCustomModelDataComponent(component);
    }

    public static boolean hasCustomModelData(ItemMeta meta, int targetData) {
        if (!meta.hasCustomModelDataComponent()) {
            return false;
        }
        List<Float> floats = meta.getCustomModelDataComponent().getFloats();
        return !floats.isEmpty() && floats.get(0) == (float) targetData;
    }

    public static void addMainHandAttribute(ItemMeta meta, Attribute attribute, String name, double amount) {
        NamespacedKey key = new NamespacedKey("pepeforge", name.toLowerCase(Locale.ROOT).replace(' ', '_'));
        meta.addAttributeModifier(
                attribute,
                new AttributeModifier(key, amount, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND)
        );
    }

    /**
     * Removes the modifiers of {@code attribute} identified by {@code key}.
     *
     * <p>CraftBukkit's {@code getAttributeModifiers(Attribute)} throws when the meta has no modifiers at all, so
     * the lookup is guarded by {@link ItemMeta#hasAttributeModifiers()}.
     *
     * @return whether any modifier was removed
     */
    public static boolean removeAttributeModifier(ItemMeta meta, Attribute attribute, NamespacedKey key) {
        if (!meta.hasAttributeModifiers()) {
            return false;
        }
        Collection<AttributeModifier> modifiers = meta.getAttributeModifiers(attribute);
        if (modifiers == null) {
            return false;
        }
        boolean removed = false;
        for (AttributeModifier modifier : new ArrayList<>(modifiers)) {
            if (key.equals(modifier.getKey())) {
                removed |= meta.removeAttributeModifier(attribute, modifier);
            }
        }
        return removed;
    }

    public static void setItemModel(ItemMeta meta, NamespacedKey itemModelKey) {
        meta.setItemModel(itemModelKey);
    }

    private static ItemMetaAdapter createAdapter() {
        if (ServerEnv.hasDataComponentApi() && AdventureReflect.isSupported()) {
            return PlatformAdapters.load(ItemMetaAdapter.class,
                    "pepin.pepeforge.util.itemmeta.paper.PaperItemMetaAdapter",
                    "Could not initialize Paper item text; using the Spigot implementation.",
                    SpigotItemMetaAdapter::new);
        }
        return new SpigotItemMetaAdapter();
    }
}
