package pepin.pepeforge.weapons.obsidianglaive.compat;

import java.util.function.BooleanSupplier;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityKnockbackByEntityEvent;
import org.bukkit.event.entity.EntityKnockbackEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;
import pepin.pepeforge.util.scheduler.SchedulerCompat;

@SuppressWarnings("removal")
final class BukkitGlaiveKnockback {
    private BukkitGlaiveKnockback() {
    }

    static boolean apply(JavaPlugin plugin, BooleanSupplier active, Player attacker, LivingEntity target,
            Vector direction, double strength, GlaiveCombatAdapter.KnockbackCause cause, double finalDamage) {
        Vector away = direction(direction);
        if (!active.getAsBoolean() || away == null || !valid(attacker, target, strength, finalDamage)) {
            return false;
        }
        double force = strength * (1.0D - resistance(target));
        if (!Double.isFinite(force) || force <= 0.0D) {
            return false;
        }
        Vector velocity = target.getVelocity();
        if (!finite(velocity)) {
            return false;
        }
        Vector impulse = away.multiply(force);
        Vector result = new Vector(velocity.getX() / 2.0D + impulse.getX(),
                target.isOnGround() ? Math.min(0.4D, velocity.getY() / 2.0D + force) : velocity.getY(),
                velocity.getZ() / 2.0D + impulse.getZ());
        EntityKnockbackByEntityEvent event = new EntityKnockbackByEntityEvent(target, attacker,
                EntityKnockbackEvent.KnockbackCause.valueOf(cause.name()), force,
                result.clone().subtract(velocity), result);
        plugin.getServer().getPluginManager().callEvent(event);
        if (event.isCancelled() || !active.getAsBoolean() || !validEntities(attacker, target)) {
            return false;
        }
        Vector modified = event.getFinalKnockback();
        if (!finite(modified)) {
            return false;
        }
        target.setVelocity(modified);
        return true;
    }

    static boolean valid(Player attacker, LivingEntity target, double strength, double finalDamage) {
        return Double.isFinite(strength) && strength > 0.0D
                && Double.isFinite(finalDamage) && finalDamage > 0.0D && finalDamage <= Float.MAX_VALUE
                && validEntities(attacker, target);
    }

    static boolean validEntities(Player attacker, LivingEntity target) {
        return SchedulerCompat.isOwnedByCurrentRegion(attacker) && SchedulerCompat.isOwnedByCurrentRegion(target)
                && attacker.isOnline() && attacker.isValid() && !attacker.isDead()
                && target.isValid() && !target.isDead() && attacker.getWorld() == target.getWorld();
    }

    static double resistance(LivingEntity target) {
        AttributeInstance attribute = target.getAttribute(Attribute.KNOCKBACK_RESISTANCE);
        double value = attribute == null ? 0.0D : attribute.getValue();
        return Double.isFinite(value) ? Math.max(0.0D, Math.min(1.0D, value)) : Double.NaN;
    }

    static Vector direction(Vector direction) {
        if (direction == null || !Double.isFinite(direction.getX()) || !Double.isFinite(direction.getZ())) {
            return null;
        }
        double length = Math.hypot(direction.getX(), direction.getZ());
        return Double.isFinite(length) && length > 1.0E-9D
                ? new Vector(direction.getX() / length, 0.0D, direction.getZ() / length) : null;
    }

    static boolean finite(Vector vector) {
        return Double.isFinite(vector.getX()) && Double.isFinite(vector.getY()) && Double.isFinite(vector.getZ());
    }
}
