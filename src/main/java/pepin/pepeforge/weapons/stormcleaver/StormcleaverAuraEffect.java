package pepin.pepeforge.weapons.stormcleaver;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.util.aura.AuraEffect;
import pepin.pepeforge.util.persistence.PersistentDataCompat;

public final class StormcleaverAuraEffect implements AuraEffect {

    private final ItemIdentificationService identification;
    private final ItemAvailabilityService availability;
    private final org.bukkit.NamespacedKey chargesKey;
    private final JavaPlugin plugin;

    public StormcleaverAuraEffect(JavaPlugin plugin, ItemIdentificationService identification,
            ItemAvailabilityService availability) {
        this.plugin = plugin;
        this.identification = identification;
        this.availability = availability;
        this.chargesKey = new org.bukkit.NamespacedKey(plugin, StormcleaverDefinition.CHARGES_KEY_STRING);
    }

    @Override
    public int getTickInterval() {
        return 4;
    }

    @Override
    public void tick(Player player) {
        ItemStack held = player.getInventory().getItemInMainHand();
        ItemStack offHand = player.getInventory().getItemInOffHand();
        int configuredCharges = plugin.getConfig().getInt(
            "mechanics.stormcleaver.charges_required", StormcleaverDefinition.DEFAULT_CHARGES_REQUIRED);
        int requiredCharges = Math.max(1, Math.min(10, configuredCharges));
        int charges = PersistentDataCompat.getInt(player, chargesKey);

        if (!availability.isEnabled(StormcleaverDefinition.ITEM_ID)
                || !identification.matches(held, StormcleaverDefinition.ITEM_ID)
                || (offHand != null && !offHand.getType().isAir())
                || charges < requiredCharges) {
            return;
        }

        Location center = player.getLocation().add(0.0D, 1.0D, 0.0D);
        player.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, center, 10,
                0.35D, 0.65D, 0.35D, 0.04D);
    }
}
