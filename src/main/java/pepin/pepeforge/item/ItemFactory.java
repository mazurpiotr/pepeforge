package pepin.pepeforge.item;

import org.bukkit.inventory.ItemStack;

import java.util.Objects;

public final class ItemFactory {

    private final ItemRegistry registry;

    public ItemFactory(ItemRegistry registry) {
        this.registry = Objects.requireNonNull(registry);
    }

    public ItemStack create(String canonicalItemId) {
        return registry.requireCreator(canonicalItemId).create();
    }
}
