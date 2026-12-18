package pepin.pepeforge.util.combat.paper;

import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.event.entity.EntityEquipmentChangedEvent;
import io.papermc.paper.event.entity.EntityEquipmentChangedEvent.EquipmentChange;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.inventory.EquipmentSlot;

public final class PaperEquipmentChangeListener implements Listener {
    private static final Set<DataComponentType> IGNORE_MAIN_HAND_COMPONENTS = Set.of(DataComponentTypes.DAMAGE);

    private final Consumer<Player> refresh;

    public PaperEquipmentChangeListener(Consumer<Player> refresh) {
        this.refresh = refresh;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onEquipmentChange(EntityEquipmentChangedEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        Map<EquipmentSlot, EquipmentChange> changes = event.getEquipmentChanges();
        EquipmentChange offHand = changes.get(EquipmentSlot.OFF_HAND);
        if (offHand != null && offHand.oldItem().isEmpty() != offHand.newItem().isEmpty()) {
            refresh.accept(player);
            return;
        }
        EquipmentChange mainHand = changes.get(EquipmentSlot.HAND);
        if (mainHand != null && !mainHand.oldItem().matchesWithoutData(
                mainHand.newItem(), IGNORE_MAIN_HAND_COMPONENTS, true)) {
            refresh.accept(player);
        }
    }
}
