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

    /** Creates the item as a full stack, as handed out by {@code /pepeforge give} and the items menu. */
    public ItemStack createGrant(String canonicalItemId) {
        return asFullStack(create(canonicalItemId));
    }

    /** Sets the amount to the item's maximum stack size; unstackable weapons and tools stay at one. */
    public static ItemStack asFullStack(ItemStack item) {
        item.setAmount(Math.max(1, item.getMaxStackSize()));
        return item;
    }
}
