package pepin.pepeforge.recipe;

import java.util.Objects;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.inventory.PrepareGrindstoneEvent;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;
import pepin.pepeforge.item.service.ItemIdentificationService;

/**
 * Lets an anvil or a grindstone combine a PepeForge item only with another copy of the same item. Many
 * PepeForge items share a vanilla base item, so vanilla would otherwise merge, for example, a glaive with a
 * plain sword. Renaming, enchanted books and material repair stay available.
 */
public final class AnvilCombineListener implements Listener {

    private final ItemIdentificationService identification;

    public AnvilCombineListener(ItemIdentificationService identification) {
        this.identification = Objects.requireNonNull(identification);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        ItemStack left = event.getInventory().getItem(0);
        ItemStack right = event.getInventory().getItem(1);
        if (isEmpty(left) || isEmpty(right)) {
            return;
        }
        String leftId = identification.getItemId(left);
        String rightId = identification.getItemId(right);
        if (Objects.equals(leftId, rightId)) {
            return;
        }
        // A vanilla right-hand item that is not the same base item is a book or a repair material.
        if (rightId == null && (right.getType() == Material.ENCHANTED_BOOK || right.getType() != left.getType())) {
            return;
        }
        event.setResult(null);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPrepareGrindstone(PrepareGrindstoneEvent event) {
        ItemStack upper = event.getInventory().getItem(0);
        ItemStack lower = event.getInventory().getItem(1);
        if (isEmpty(upper) || isEmpty(lower)) {
            return;
        }
        if (!Objects.equals(identification.getItemId(upper), identification.getItemId(lower))) {
            event.setResult(null);
        }
    }

    private static boolean isEmpty(@Nullable ItemStack item) {
        return item == null || item.getType().isAir();
    }
}
