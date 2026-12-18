package pepin.pepeforge.util.itemmeta.paper;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Repairable;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.set.RegistrySet;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;
import pepin.pepeforge.util.itemmeta.RepairMaterialAdapter;

public final class PaperRepairMaterialAdapter implements RepairMaterialAdapter {

    @Override
    public boolean apply(ItemStack item, @Nullable Material material) {
        if (material == null) {
            item.unsetData(DataComponentTypes.REPAIRABLE);
        } else {
            item.setData(DataComponentTypes.REPAIRABLE, Repairable.repairable(RegistrySet.keySet(
                    RegistryKey.ITEM, TypedKey.create(RegistryKey.ITEM, material.getKey()))));
        }
        return true;
    }
}
