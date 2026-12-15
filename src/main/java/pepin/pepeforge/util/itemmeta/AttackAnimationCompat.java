package pepin.pepeforge.util.itemmeta;

import org.bukkit.inventory.ItemStack;
import pepin.pepeforge.util.env.PlatformAdapters;
import pepin.pepeforge.util.env.ServerEnv;
import pepin.pepeforge.util.itemmeta.spigot.SpigotAttackAnimationAdapter;

public final class AttackAnimationCompat {

    private static final AttackAnimationAdapter ADAPTER = createAdapter();

    private AttackAnimationCompat() {
    }

    public static boolean apply(ItemStack item, boolean stab) {
        return ADAPTER.apply(item, stab, 0);
    }

    public static boolean applyWhack(ItemStack item, int durationTicks) {
        return ADAPTER.apply(item, false, durationTicks);
    }

    private static AttackAnimationAdapter createAdapter() {
        if (ServerEnv.hasDataComponentApi()) {
            return PlatformAdapters.load(AttackAnimationAdapter.class,
                    "pepin.pepeforge.util.itemmeta.paper.PaperAttackAnimationAdapter",
                    "Could not initialize Paper attack animations; using the Spigot implementation.",
                    SpigotAttackAnimationAdapter::new);
        }
        return new SpigotAttackAnimationAdapter();
    }
}
