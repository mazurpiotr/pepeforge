package pepin.pepeforge.tools.chisel;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;

/**
 * Legacy check dispatched before Chisel changes the block. It intentionally has no handler list of its own, so
 * every {@link BlockBreakEvent} listener receives it, including plugins that reward block breaking.
 */
public final class ChiselBreakProbeEvent extends BlockBreakEvent implements ChiselProbeEvent {

    private final Material sourceMaterial;
    private final Material targetMaterial;

    public ChiselBreakProbeEvent(Block block, Player player, Material targetMaterial) {
        super(block, player);
        this.sourceMaterial = block.getType();
        this.targetMaterial = targetMaterial;
        setDropItems(false);
        setExpToDrop(0);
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
