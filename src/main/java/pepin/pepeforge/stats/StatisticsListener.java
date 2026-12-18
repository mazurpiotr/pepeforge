package pepin.pepeforge.stats;

import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.SmithItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.util.scheduler.SchedulerCompat;

/**
 * Counts craft operations, not produced items: a recipe that yields four knives counts once per craft.
 */
public class StatisticsListener implements Listener {

    private final JavaPlugin plugin;
    private final StatisticsManager statsManager;
    private final ItemIdentificationService itemIdentification;

    public StatisticsListener(JavaPlugin plugin, StatisticsManager statsManager,
            ItemIdentificationService itemIdentification) {
        this.plugin = plugin;
        this.statsManager = statsManager;
        this.itemIdentification = itemIdentification;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCraftItem(CraftItemEvent event) {
        ItemStack result = event.getCurrentItem();
        if (result == null || result.getType().isAir()) {
            return;
        }
        String itemId = itemIdentification.getItemId(result);
        if (itemId == null) {
            return;
        }
        if (event.isShiftClick() && event.getWhoClicked() instanceof Player player) {
            countShiftCraft(player, itemId, result.getAmount());
            return;
        }
        if (canTakeResult(event, result)) {
            statsManager.incrementCrafted(itemId);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSmithItem(SmithItemEvent event) {
        ItemStack result = event.getCurrentItem();
        if (result == null || result.getType().isAir()) {
            if (event.getInventory().getResult() != null) {
                result = event.getInventory().getResult();
            }
        }
        if (result != null) {
            String itemId = itemIdentification.getItemId(result);
            if (itemId != null) {
                statsManager.incrementCrafted(itemId);
            }
        }
    }

    /**
     * A shift-click crafts as often as the ingredients and free inventory space allow, which is only known after
     * the server applied it, so the crafts are derived from the inventory change on the next tick.
     */
    private void countShiftCraft(Player player, String itemId, int resultAmount) {
        int before = countInInventory(player, itemId);
        int perCraft = Math.max(1, resultAmount);
        Runnable count = () -> {
            if (!player.isOnline()) {
                return;
            }
            int crafts = (countInInventory(player, itemId) - before) / perCraft;
            if (crafts > 0) {
                statsManager.incrementCrafted(itemId, crafts);
            }
        };
        SchedulerCompat.runLaterForPlayer(player, plugin, count, 1L);
    }

    private int countInInventory(HumanEntity player, String itemId) {
        int amount = 0;
        for (ItemStack stack : player.getInventory().getStorageContents()) {
            if (stack != null && !stack.getType().isAir() && itemId.equals(itemIdentification.getItemId(stack))) {
                amount += stack.getAmount();
            }
        }
        return amount;
    }

    /** Whether vanilla moves the result for a click that is not a shift-click. */
    private static boolean canTakeResult(CraftItemEvent event, ItemStack result) {
        ClickType click = event.getClick();
        if (click == ClickType.NUMBER_KEY) {
            ItemStack target = event.getWhoClicked().getInventory().getItem(event.getHotbarButton());
            return target == null || target.getType().isAir();
        }
        if (click != ClickType.LEFT && click != ClickType.RIGHT) {
            return true;
        }
        ItemStack cursor = event.getCursor();
        if (cursor == null || cursor.getType().isAir()) {
            return true;
        }
        return cursor.isSimilar(result) && cursor.getAmount() + result.getAmount() <= cursor.getMaxStackSize();
    }
}
