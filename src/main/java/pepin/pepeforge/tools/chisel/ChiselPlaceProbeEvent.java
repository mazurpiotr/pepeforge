package pepin.pepeforge.tools.chisel;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

/**
 * Dispatched after Chisel sets the target variant, matching vanilla placement order. Cancelling it restores the
 * replaced state. It intentionally has no handler list of its own, so every {@link BlockPlaceEvent} listener
 * receives it.
 */
public final class ChiselPlaceProbeEvent extends BlockPlaceEvent implements ChiselProbeEvent {

    private final Material sourceMaterial;
    private final Material targetMaterial;

    public ChiselPlaceProbeEvent(Block block, BlockState replacedState, Player player, Material targetMaterial) {
        super(block, replacedState, block, new ItemStack(targetMaterial), player, true, EquipmentSlot.HAND);
        this.sourceMaterial = replacedState.getType();
        this.targetMaterial = targetMaterial;
    }

    @Override
    public Material getChiselSourceMaterial() {
        return sourceMaterial;
    }

    @Override
    public Material getChiselTargetMaterial() {
        return targetMaterial;
    }
}
