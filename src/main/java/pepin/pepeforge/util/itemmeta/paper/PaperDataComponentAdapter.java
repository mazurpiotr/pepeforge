package pepin.pepeforge.util.itemmeta.paper;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;
import pepin.pepeforge.util.itemmeta.DataComponentAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Locale;
import pepin.pepeforge.item.text.RenderedItemText;

public final class PaperDataComponentAdapter implements DataComponentAdapter {

    @Override
    public boolean applyItemText(ItemStack item, RenderedItemText text) {
        Component name = null;
        if (!text.name().isEmpty()) {
            name = toComponent(text.name().getFirst());
            for (int index = 1; index < text.name().size(); index++) {
                name = name.append(toComponent(text.name().get(index)));
            }
        }
        List<Component> lore = text.lore().stream().map(PaperDataComponentAdapter::toComponent).toList();
        applyRawComponents(item, name, lore);
        return true;
    }

    public static Component toComponent(RenderedItemText.Part part) {
        Component component = part.translationKey() == null ? Component.text(part.fallback())
                : Component.translatable(part.translationKey(),
                        part.arguments().stream().map(PaperDataComponentAdapter::toComponent).toList());
        return part.color() == null ? component : component.color(parseColor(part.color()));
    }

    private static TextColor parseColor(String color) {
        TextColor parsed = color.startsWith("#") ? TextColor.fromHexString(color)
                : NamedTextColor.NAMES.value(color.toLowerCase(Locale.ROOT));
        return Objects.requireNonNull(parsed, "Unknown item text color: " + color);
    }

    @Override
    @SuppressWarnings("null")
    public void applyTranslatableItemTextData(ItemStack item, String nameTranslationKey, String nameColorName,
                                              List<String> loreTranslationKeys, List<String> loreColorNames) {
        Component nameComponent = createTranslatableComponent(nameTranslationKey, nameColorName);
        if (nameComponent != null) {
            item.setData(DataComponentTypes.ITEM_NAME, nameComponent);
        }
        if (loreTranslationKeys == null || loreTranslationKeys.isEmpty()) {
            return;
        }
        List<Component> loreComponents = new ArrayList<>();
        for (int i = 0; i < loreTranslationKeys.size(); i++) {
            String colorName = loreColorNames != null && i < loreColorNames.size() ? loreColorNames.get(i) : null;
            Component component = createTranslatableComponent(loreTranslationKeys.get(i), colorName);
            if (component != null) {
                loreComponents.add(component);
            }
        }
        @NonNull ItemLore itemLore = Objects.requireNonNull(ItemLore.lore(loreComponents));
        item.setData(DataComponentTypes.LORE, itemLore);
    }

    @SuppressWarnings("null")
    public static void applyRawComponents(ItemStack item, Component name, List<Component> lore) {
        if (name != null) {
            item.setData(DataComponentTypes.ITEM_NAME, name);
        }
        if (lore != null) {
            @NonNull ItemLore itemLore = Objects.requireNonNull(ItemLore.lore(lore));
            item.setData(DataComponentTypes.LORE, itemLore);
        }
    }

    @Override
    public void applyMaxStackSize(ItemStack item, int maxStackSize) {
        item.setData(DataComponentTypes.MAX_STACK_SIZE, maxStackSize);
    }

    private static Component createTranslatableComponent(String key, String colorName) {
        Component component = Component.translatable(Objects.requireNonNull(key));
        if (colorName == null || colorName.isBlank()) {
            return component;
        }
        TextColor color = colorName.startsWith("#")
                ? TextColor.fromHexString(colorName)
                : NamedTextColor.NAMES.value(colorName);
        return color == null ? component : component.color(color);
    }
}
