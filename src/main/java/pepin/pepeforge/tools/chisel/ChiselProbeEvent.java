package pepin.pepeforge.tools.chisel;

import org.bukkit.Material;

/**
 * Marks the block event that Chisel dispatches to authorize a decorative in-place conversion.
 *
 * <p>Implementations extend a standard Bukkit block event and reuse its handler list, so protection listeners
 * receive them unchanged. Other plugins can check {@code event instanceof ChiselProbeEvent} to skip rewards,
 * statistics or logging for conversions that do not mine or place a block from the inventory.</p>
 */
public interface ChiselProbeEvent {

    Material getChiselSourceMaterial();

    Material getChiselTargetMaterial();
}
