package pepin.pepeforge.item;

import org.bukkit.inventory.ItemStack;

import java.util.Objects;
import java.util.function.Consumer;

public final class ItemFactory {

    private final ItemRegistry registry;
    private final Consumer<ItemStack> finisher;

    public ItemFactory(ItemRegistry registry) {
        this(registry, item -> { });
    }

    /** @param finisher applied to every created item, such as the configured lore and repair material */
    public ItemFactory(ItemRegistry registry, Consumer<ItemStack> finisher) {
        this.registry = Objects.requireNonNull(registry);
        this.finisher = Objects.requireNonNull(finisher);
    }

    public ItemStack create(String canonicalItemId) {
        ItemStack item = registry.requireCreator(canonicalItemId).create();
        finisher.accept(item);
        return item;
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
