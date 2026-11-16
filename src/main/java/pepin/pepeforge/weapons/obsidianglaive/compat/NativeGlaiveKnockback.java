package pepin.pepeforge.weapons.obsidianglaive.compat;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.function.BooleanSupplier;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

final class NativeGlaiveKnockback {
    private final Method getHandle;
    private final Method sourceHandle;
    private final Invocation invocation;
    private final Class<?> paperCause;
    private final Object attackCause;
    private final Object sweepCause;
    private final ThreadLocal<Attempt> current = new ThreadLocal<>();

    private NativeGlaiveKnockback() throws ReflectiveOperationException {
        Class<?> entity = Class.forName("net.minecraft.world.entity.Entity");
        Class<?> living = Class.forName("net.minecraft.world.entity.LivingEntity");
        Class<?> source = Class.forName("net.minecraft.world.damagesource.DamageSource");
        paperCause = Class.forName("io.papermc.paper.event.entity.EntityKnockbackEvent$Cause");
        String craftPackage = org.bukkit.Bukkit.getServer().getClass().getPackageName();
        getHandle = Class.forName(craftPackage + ".entity.CraftEntity").getMethod("getHandle");
        sourceHandle = Class.forName(craftPackage + ".damage.CraftDamageSource").getMethod("getHandle");
        invocation = resolve(living, entity, source, paperCause);
        attackCause = paperCause.getField("ENTITY_ATTACK").get(null);
        sweepCause = paperCause.getField("SWEEP_ATTACK").get(null);
    }

    static NativeGlaiveKnockback discover(JavaPlugin plugin) {
        try {
            Class.forName("io.papermc.paper.event.entity.EntityKnockbackEvent");
        } catch (ClassNotFoundException exception) {
            return null;
        }
        try {
            return new NativeGlaiveKnockback();
        } catch (ReflectiveOperationException | SecurityException exception) {
            plugin.getLogger().warning("Native Obsidian Glaive knockback is unavailable; using Bukkit "
                    + "knockback events: " + exception.getClass().getSimpleName());
            return null;
        }
    }

    boolean apply(BooleanSupplier active, Player attacker, LivingEntity target, Vector direction, double strength,
            GlaiveCombatAdapter.KnockbackCause cause, DamageSource damageSource, double finalDamage) {
        Vector away = BukkitGlaiveKnockback.direction(direction);
        if (!active.getAsBoolean() || away == null
                || !BukkitGlaiveKnockback.valid(attacker, target, strength, finalDamage)) {
            return false;
        }
        double resistance = BukkitGlaiveKnockback.resistance(target);
        if (!Double.isFinite(resistance) || resistance >= 1.0D) {
            return false;
        }
        Object source = null;
        if (invocation.mode != Mode.ATTACKER) {
            DamageSource acceptedSource = damageSource == null ? DamageSource.builder(DamageType.PLAYER_ATTACK)
                    .withCausingEntity(attacker).withDirectEntity(attacker).build() : damageSource;
            source = invoke(sourceHandle, acceptedSource);
        }
        Object actor = invoke(getHandle, attacker);
        Object defender = invoke(getHandle, target);
        Object nativeCause = cause == GlaiveCombatAdapter.KnockbackCause.SWEEP_ATTACK ? sweepCause : attackCause;
        Attempt previous = current.get();
        Attempt attempt = new Attempt(attacker, target, cause, active);
        current.set(attempt);
        try {
            switch (invocation.mode) {
                case DAMAGE_SOURCE -> invoke(invocation.method, defender, strength, -away.getX(), -away.getZ(),
                        source, (float) finalDamage, actor, nativeCause);
                case DAMAGE_SOURCE_EFFECT -> invoke(invocation.method, defender, strength, -away.getX(), -away.getZ(),
                        source, (float) finalDamage, false, actor, nativeCause);
                case ATTACKER -> invoke(invocation.method, defender, strength, -away.getX(), -away.getZ(),
                        actor, nativeCause);
            }
            return attempt.event != null && !attempt.event.isCancelled() && active.getAsBoolean()
                    && BukkitGlaiveKnockback.validEntities(attacker, target);
        } finally {
            if (previous == null) {
                current.remove();
            } else {
                current.set(previous);
            }
        }
    }

    void observe(Entity target, Entity attacker, String cause, Cancellable event, Vector vector) {
        Attempt attempt = current.get();
        if (attempt != null && attempt.target == target && attempt.attacker == attacker
                && attempt.cause.name().equals(cause)) {
            attempt.event = event;
            guard(attempt.active, attempt.attacker, attempt.target, event, vector);
        }
    }

    static void guard(BooleanSupplier active, Player attacker, LivingEntity target, Cancellable event, Vector vector) {
        if (!active.getAsBoolean() || !BukkitGlaiveKnockback.validEntities(attacker, target)
                || !BukkitGlaiveKnockback.finite(vector)) {
            event.setCancelled(true);
        }
    }

    static Invocation resolve(Class<?> living, Class<?> entity, Class<?> source, Class<?> cause)
            throws NoSuchMethodException {
        try {
            return new Invocation(living.getMethod("knockback", double.class, double.class, double.class,
                    source, float.class, entity, cause), Mode.DAMAGE_SOURCE);
        } catch (NoSuchMethodException noDamageSource) {
            try {
                return new Invocation(living.getMethod("knockback", double.class, double.class, double.class,
                        source, float.class, boolean.class, entity, cause), Mode.DAMAGE_SOURCE_EFFECT);
            } catch (NoSuchMethodException noEffectFlag) {
                return new Invocation(living.getMethod("knockback", double.class, double.class, double.class,
                        entity, cause), Mode.ATTACKER);
            }
        }
    }

    private static Object invoke(Method method, Object instance, Object... arguments) {
        try {
            return method.invoke(instance, arguments);
        } catch (InvocationTargetException exception) {
            throw new IllegalStateException("Native Obsidian Glaive knockback failed", exception.getCause());
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException("Native Obsidian Glaive knockback is inaccessible", exception);
        }
    }

    enum Mode {
        DAMAGE_SOURCE,
        DAMAGE_SOURCE_EFFECT,
        ATTACKER
    }

    record Invocation(Method method, Mode mode) {
    }

    private static final class Attempt {
        private final Player attacker;
        private final LivingEntity target;
        private final GlaiveCombatAdapter.KnockbackCause cause;
        private final BooleanSupplier active;
        private Cancellable event;

        private Attempt(Player attacker, LivingEntity target, GlaiveCombatAdapter.KnockbackCause cause,
                BooleanSupplier active) {
            this.attacker = attacker;
            this.target = target;
            this.cause = cause;
            this.active = active;
        }
    }
}
