package pepin.pepeforge.weapons.obsidianglaive.compat;

import io.papermc.paper.event.player.PrePlayerAttackEntityEvent;
import io.papermc.paper.event.entity.EntityKnockbackEvent;
import io.papermc.paper.event.entity.EntityPushedByEntityAttackEvent;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.util.scheduler.SchedulerCompat;

public final class PaperGlaiveCombatAdapter extends BukkitGlaiveCombatAdapter {
    private final Map<UUID, Snapshot> snapshots = new ConcurrentHashMap<>();

    public PaperGlaiveCombatAdapter(JavaPlugin plugin, ItemIdentificationService identification,
            ItemAvailabilityService availability, NativeGlaiveCombat nativeCombat) {
        super(plugin, identification, availability, nativeCombat, false);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onNativeKnockback(EntityKnockbackEvent event) {
        if (nativeKnockback != null && event instanceof EntityPushedByEntityAttackEvent attack) {
            nativeKnockback.observe(event.getEntity(), attack.getPushedBy(), event.getCause().name(),
                    event, event.getKnockback());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public synchronized void onPreAttack(PrePlayerAttackEntityEvent event) {
        Player player = event.getPlayer();
        if (!running || !SchedulerCompat.isOwnedByCurrentRegion(player)) {
            return;
        }
        snapshots.remove(player.getUniqueId());
        if (event.isCancelled() || !event.willAttack()
                || !(event.getAttacked() instanceof LivingEntity primary) || !canCapture(player, primary)) {
            return;
        }
        snapshots.put(player.getUniqueId(), new Snapshot(primary.getUniqueId(), player.getTicksLived(),
                snapshot(player, primary, player.getCooledAttackStrength(0.5F))));
    }

    @Override
    public Attack capture(Player player, LivingEntity primary) {
        Snapshot snapshot = snapshots.remove(player.getUniqueId());
        if (!canCapture(player, primary)) {
            return DENIED;
        }
        return snapshot != null && snapshot.tick() == player.getTicksLived()
                && snapshot.target().equals(primary.getUniqueId()) ? snapshot.attack() : DENIED;
    }

    @Override
    public void clear(Player player) {
        super.clear(player);
        snapshots.remove(player.getUniqueId());
    }

    @Override
    public synchronized void stop() {
        super.stop();
        snapshots.clear();
    }

    private record Snapshot(UUID target, int tick, Attack attack) {
    }
}
