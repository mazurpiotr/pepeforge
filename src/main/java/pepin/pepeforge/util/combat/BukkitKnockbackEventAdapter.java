package pepin.pepeforge.util.combat;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityKnockbackByEntityEvent;
import org.bukkit.event.entity.EntityKnockbackEvent;
import org.bukkit.util.Vector;

/** Spigot and CraftBukkit fire only the Bukkit knockback event. */
@SuppressWarnings("removal")
public final class BukkitKnockbackEventAdapter implements KnockbackEventAdapter {

    @Override
    public Vector call(Entity source, LivingEntity target, Cause cause, double force, Vector current,
            Vector desired) {
        EntityKnockbackByEntityEvent event = callBukkitEvent(source, target, cause, force, current, desired);
        return event.isCancelled() ? null : event.getFinalKnockback();
    }

    /** Fires the Bukkit knockback event, whose final knockback is the velocity the target would end with. */
    public static EntityKnockbackByEntityEvent callBukkitEvent(Entity source, LivingEntity target, Cause cause,
            double force, Vector current, Vector desired) {
        EntityKnockbackByEntityEvent event = new EntityKnockbackByEntityEvent(target, source,
                EntityKnockbackEvent.KnockbackCause.valueOf(cause.name()), force,
                desired.clone().subtract(current), desired.clone());
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }
}
