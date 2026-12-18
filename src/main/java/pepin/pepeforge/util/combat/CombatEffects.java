package pepin.pepeforge.util.combat;

import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityCombustByEntityEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.util.Vector;
import pepin.pepeforge.util.env.PlatformAdapters;
import pepin.pepeforge.util.scheduler.SchedulerCompat;

/**
 * Secondary combat effects routed through the Bukkit events other plugins hook, so anti-heal, combat-tag, arena
 * and knockback-control plugins can see, change or cancel them. Call on the thread that owns the target.
 */
public final class CombatEffects {

    private static final KnockbackEventAdapter KNOCKBACK = createKnockbackAdapter();

    private CombatEffects() {
    }

    /**
     * Sets {@code target} on fire for at least {@code ticks}, unless a listener cancels the ignition.
     *
     * @return whether the target was set on fire
     */
    public static boolean ignite(Entity source, Entity target, int ticks) {
        if (ticks <= 0 || !isAlive(target)) {
            return false;
        }
        EntityCombustByEntityEvent event = new EntityCombustByEntityEvent(source, target, ticks / 20.0F);
        Bukkit.getPluginManager().callEvent(event);
        int fireTicks = Math.round(event.getDuration() * 20.0F);
        if (event.isCancelled() || fireTicks <= 0 || !isAlive(target)) {
            return false;
        }
        // A longer burn from another source is kept.
        target.setFireTicks(Math.max(target.getFireTicks(), fireTicks));
        return true;
    }

    /**
     * Heals {@code entity} by {@code amount}, as changed by regain-health listeners, up to its maximum health.
     *
     * @return the health actually restored
     */
    public static double heal(LivingEntity entity, double amount) {
        if (!Double.isFinite(amount) || amount <= 0.0D || !isAlive(entity)) {
            return 0.0D;
        }
        EntityRegainHealthEvent event = new EntityRegainHealthEvent(entity, amount,
                EntityRegainHealthEvent.RegainReason.CUSTOM);
        Bukkit.getPluginManager().callEvent(event);
        double granted = event.getAmount();
        if (event.isCancelled() || !Double.isFinite(granted) || granted <= 0.0D || !isAlive(entity)) {
            return 0.0D;
        }
        AttributeInstance maxHealthAttribute = entity.getAttribute(Attribute.MAX_HEALTH);
        double maxHealth = maxHealthAttribute == null ? 20.0D : maxHealthAttribute.getValue();
        double before = entity.getHealth();
        double after = Math.min(maxHealth, before + granted);
        if (after <= before) {
            return 0.0D;
        }
        entity.setHealth(after);
        return after - before;
    }

    /**
     * Knocks {@code target} back to {@code velocity}, as changed by knockback listeners.
     *
     * @return whether the target's velocity was changed
     */
    public static boolean knockback(Entity source, LivingEntity target, Vector velocity) {
        if (!isFinite(velocity) || !isAlive(target) || !SchedulerCompat.isOwnedByCurrentRegion(target)) {
            return false;
        }
        Vector current = target.getVelocity();
        Vector result = callKnockbackEvents(source, target, KnockbackEventAdapter.Cause.ENTITY_ATTACK,
                velocity.clone().subtract(current).length(), current, velocity);
        if (result == null || !isFinite(result) || !isAlive(target)
                || !SchedulerCompat.isOwnedByCurrentRegion(target)) {
            return false;
        }
        target.setVelocity(result);
        return true;
    }

    /**
     * Fires the platform's knockback events without moving {@code target}, for callers that compute and apply the
     * velocity themselves.
     *
     * @return the velocity listeners settled on, or {@code null} when they cancelled the knockback
     */
    public static Vector callKnockbackEvents(Entity source, LivingEntity target, KnockbackEventAdapter.Cause cause,
            double force, Vector current, Vector desired) {
        return KNOCKBACK.call(source, target, cause, force, current.clone(), desired.clone());
    }

    static boolean isFinite(Vector vector) {
        return vector != null && Double.isFinite(vector.getX()) && Double.isFinite(vector.getY())
                && Double.isFinite(vector.getZ());
    }

    private static boolean isAlive(Entity entity) {
        return entity.isValid() && !entity.isDead();
    }

    private static KnockbackEventAdapter createKnockbackAdapter() {
        try {
            Class.forName("com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent");
        } catch (ClassNotFoundException exception) {
            return new BukkitKnockbackEventAdapter();
        }
        return PlatformAdapters.load(KnockbackEventAdapter.class,
                "pepin.pepeforge.util.combat.paper.PaperKnockbackEventAdapter",
                "Could not initialize Paper knockback events; firing only the Bukkit event.",
                BukkitKnockbackEventAdapter::new);
    }
}
