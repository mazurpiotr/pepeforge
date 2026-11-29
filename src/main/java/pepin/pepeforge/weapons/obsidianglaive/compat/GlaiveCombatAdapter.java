package pepin.pepeforge.weapons.obsidianglaive.compat;

import org.bukkit.damage.DamageSource;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;

public interface GlaiveCombatAdapter extends Listener {
    Attack capture(Player player, LivingEntity primary);

    void clear(Player player);

    void stop();

    default boolean knockback(Player attacker, LivingEntity target, Vector direction, double strength,
            KnockbackCause cause, DamageSource damageSource, double finalDamage) {
        return false;
    }

    enum KnockbackCause {
        ENTITY_ATTACK,
        SWEEP_ATTACK
    }

    interface Attack {
        boolean sweepAllowed();

        double sweepDamage(LivingEntity secondary);

        default DamageSource sweepDamageSource() {
            return null;
        }

        default void afterSweepHit(LivingEntity secondary) {
        }

        default double stabDamage(LivingEntity secondary) {
            return 0.0D;
        }

        default DamageSource stabDamageSource() {
            return null;
        }

        default void afterStabHit(LivingEntity secondary) {
        }
    }

    static GlaiveCombatAdapter create(JavaPlugin plugin, ItemIdentificationService identification,
            ItemAvailabilityService availability) {
        NativeGlaiveCombat nativeCombat = NativeGlaiveCombat.discover(plugin);
        try {
            Class.forName("io.papermc.paper.event.player.PrePlayerAttackEntityEvent");
        } catch (ClassNotFoundException exception) {
            return new BukkitGlaiveCombatAdapter(plugin, identification, availability, nativeCombat);
        }
        try {
            return (GlaiveCombatAdapter) Class.forName(
                    "pepin.pepeforge.weapons.obsidianglaive.compat.PaperGlaiveCombatAdapter")
                    .getConstructor(JavaPlugin.class, ItemIdentificationService.class,
                            ItemAvailabilityService.class, NativeGlaiveCombat.class)
                    .newInstance(plugin, identification, availability, nativeCombat);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not initialize Obsidian Glaive combat", exception);
        }
    }
}
