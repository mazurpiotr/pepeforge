package pepin.pepeforge.util.combat;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;

/** Dispatches the knockback events the platform fires for an entity attack. */
public interface KnockbackEventAdapter {

    /**
     * Fires the knockback events for moving {@code target} from {@code current} to {@code desired}.
     *
     * @param force the knockback strength reported to listeners
     * @return the velocity listeners settled on, or {@code null} when they cancelled the knockback
     */
    Vector call(Entity source, LivingEntity target, Cause cause, double force, Vector current, Vector desired);

    /** The attack causes plugins can push with; Bukkit and Paper both define them under these names. */
    enum Cause {
        ENTITY_ATTACK,
        SWEEP_ATTACK
    }
}
