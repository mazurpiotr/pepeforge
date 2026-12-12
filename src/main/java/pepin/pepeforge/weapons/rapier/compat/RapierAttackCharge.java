package pepin.pepeforge.weapons.rapier.compat;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import pepin.pepeforge.util.env.PlatformAdapters;

public interface RapierAttackCharge extends Listener {
    float consume(Player attacker, LivingEntity target);

    default void clear(Player player) {
    }

    default void stop() {
    }

    static RapierAttackCharge bukkit() {
        return new RapierAttackCharge() {
            @Override
            public float consume(Player attacker, LivingEntity target) {
                return attacker.getAttackCooldown();
            }
        };
    }

    static RapierAttackCharge create() {
        try {
            Class.forName("io.papermc.paper.event.player.PrePlayerAttackEntityEvent");
        } catch (ClassNotFoundException ignored) {
            return bukkit();
        }
        return PlatformAdapters.load(RapierAttackCharge.class,
                "pepin.pepeforge.weapons.rapier.compat.PaperRapierAttackCharge",
                "Could not initialize Paper rapier attack charge tracking; using the attack cooldown instead.",
                RapierAttackCharge::bukkit);
    }
}
