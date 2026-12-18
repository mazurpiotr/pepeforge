package pepin.pepeforge.util.combat.paper;

import io.papermc.paper.event.entity.EntityKnockbackEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;
import pepin.pepeforge.util.combat.KnockbackEventAdapter;
import pepin.pepeforge.util.combat.BukkitKnockbackEventAdapter;

/**
 * Paper fires the Bukkit knockback event and then its own event, which starts from the Bukkit result and inherits
 * its cancellation. The velocity change Paper listeners settle on is added to the current velocity.
 */
@SuppressWarnings({"deprecation", "removal"})
public final class PaperKnockbackEventAdapter implements KnockbackEventAdapter {

    @Override
    public Vector call(Entity source, LivingEntity target, Cause cause, double force, Vector current,
            Vector desired) {
        org.bukkit.event.entity.EntityKnockbackByEntityEvent bukkitEvent =
                BukkitKnockbackEventAdapter.callBukkitEvent(source, target, cause, force, current, desired);
        Vector knockback = bukkitEvent.getFinalKnockback().clone().subtract(current);
        com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent event =
                new com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent(target, source,
                        EntityKnockbackEvent.Cause.valueOf(cause.name()), (float) force, knockback);
        event.setCancelled(bukkitEvent.isCancelled());
        Bukkit.getPluginManager().callEvent(event);
        return event.isCancelled() ? null : current.clone().add(event.getKnockback());
    }
}
