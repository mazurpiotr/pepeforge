package pepin.pepeforge.util.itemmeta;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;
import pepin.pepeforge.util.env.PlatformAdapters;
import pepin.pepeforge.util.env.ServerEnv;

/** Anvil repair materials; only Paper exposes them, so Spigot keeps the vanilla base-material repair. */
public final class RepairMaterialCompat {

    private static final RepairMaterialAdapter ADAPTER = createAdapter();

    private RepairMaterialCompat() {
    }

    public static boolean apply(ItemStack item, @Nullable Material material) {
        return ADAPTER.apply(item, material);
    }

    private static RepairMaterialAdapter createAdapter() {
        if (ServerEnv.hasDataComponentApi()) {
            return PlatformAdapters.load(RepairMaterialAdapter.class,
                    "pepin.pepeforge.util.itemmeta.paper.PaperRepairMaterialAdapter",
                    "Could not initialize Paper repair materials; items keep their vanilla repair material.",
                    () -> (item, material) -> false);
        }
        return (item, material) -> false;
    }
}
