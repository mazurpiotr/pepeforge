package pepin.pepeforge.weapons.crescent;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.weapons.crescentbow.CrescentBowDefinition;
import pepin.pepeforge.weapons.crescentkhopesh.CrescentKhopeshDefinition;
import pepin.pepeforge.weapons.crescentspear.CrescentSpearDefinition;
import pepin.pepeforge.util.aura.AuraEffect;

/**
 * Subtle moonlit glow around the right hand of a player holding a crescent weapon.
 */
public final class CrescentAuraEffect implements AuraEffect {

    static final double SIDE_OFFSET = 0.4D;
    static final double FORWARD_OFFSET = 0.15D;
    static final double VERTICAL_OFFSET = -0.8D;
    static final int TICK_INTERVAL = 5;
    static final int MOTE_INTERVAL_TICKS = 30;

    private static final double ARC_RADIUS = 0.16D;
    private static final double ARC_HALF_WIDTH = Math.toRadians(70.0D);
    private static final double ARC_CENTER = Math.PI / 2;
    private static final float DUST_SIZE = 0.5F;
    private static final Particle.DustOptions PALE_BLUE = new Particle.DustOptions(Color.fromRGB(184, 216, 255), DUST_SIZE);
    private static final Particle.DustOptions SILVER = new Particle.DustOptions(Color.fromRGB(220, 224, 232), DUST_SIZE);
    private static final boolean BODY_YAW_SUPPORTED = hasBodyYaw();

    private final ItemIdentificationService identification;
    private final ItemAvailabilityService availability;

    public CrescentAuraEffect(ItemIdentificationService identification, ItemAvailabilityService availability) {
        this.identification = identification;
        this.availability = availability;
    }

    @Override
    public int getTickInterval() {
        return TICK_INTERVAL;
    }

    @Override
    public void tick(Player player) {
        ItemStack held = player.getInventory().getItemInMainHand();
        if (!isHoldingCrescentWeapon(held)) {
            return;
        }

        if (!CrescentMoonPower.isMoonlit(player)) {
            return;
        }

        playCrescentMoonAura(player);
    }

    private boolean isHoldingCrescentWeapon(ItemStack item) {
        String itemId = identification.getItemId(item);
        return availability.isEnabled(itemId)
                && (CrescentBowDefinition.ITEM_ID.equals(itemId)
                || CrescentSpearDefinition.ITEM_ID.equals(itemId)
                || CrescentKhopeshDefinition.ITEM_ID.equals(itemId));
    }

    private void playCrescentMoonAura(Player player) {
        float yaw = BODY_YAW_SUPPORTED ? player.getBodyYaw() : player.getLocation().getYaw();
        Location eye = player.getEyeLocation();
        Vector hand = handPosition(eye.getX(), eye.getY(), eye.getZ(), yaw);
        Vector right = right(yaw);
        World world = player.getWorld();
        long time = player.getTicksLived();

        for (int point = 0; point < 2; point++) {
            double angle = ARC_CENTER + (Math.sin((time * 0.12D) + (point * Math.PI)) * ARC_HALF_WIDTH);
            double side = Math.cos(angle) * ARC_RADIUS;
            double up = Math.sin(angle) * ARC_RADIUS;
            world.spawnParticle(
                    Particle.DUST,
                    hand.getX() + (right.getX() * side),
                    hand.getY() + up,
                    hand.getZ() + (right.getZ() * side),
                    1,
                    0.0D,
                    0.0D,
                    0.0D,
                    0.0D,
                    point == 0 ? PALE_BLUE : SILVER
            );
        }

        if (isMoteTick(time)) {
            // With a zero count the offsets act as the direction: the mote drifts slowly downward.
            world.spawnParticle(Particle.END_ROD, hand.getX(), hand.getY(), hand.getZ(), 0, 0.0D, -1.0D, 0.0D, 0.02D);
        }
    }

    static boolean isMoteTick(long ticksLived) {
        return Math.floorMod(ticksLived, MOTE_INTERVAL_TICKS) < TICK_INTERVAL;
    }

    static Vector handPosition(double eyeX, double eyeY, double eyeZ, float bodyYaw) {
        double radians = Math.toRadians(bodyYaw);
        double forwardX = -Math.sin(radians);
        double forwardZ = Math.cos(radians);
        Vector right = right(bodyYaw);
        return new Vector(
                eyeX + (right.getX() * SIDE_OFFSET) + (forwardX * FORWARD_OFFSET),
                eyeY + VERTICAL_OFFSET,
                eyeZ + (right.getZ() * SIDE_OFFSET) + (forwardZ * FORWARD_OFFSET)
        );
    }

    private static Vector right(float yaw) {
        double radians = Math.toRadians(yaw);
        return new Vector(-Math.cos(radians), 0.0D, -Math.sin(radians));
    }

    private static boolean hasBodyYaw() {
        try {
            LivingEntity.class.getMethod("getBodyYaw");
            return true;
        } catch (NoSuchMethodException exception) {
            return false;
        }
    }
}
