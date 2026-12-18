package pepin.pepeforge.weapons.rapier;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.Tag;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Horse;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.util.combat.DamageFlow;
import pepin.pepeforge.util.scheduler.SchedulerCompat;

import java.util.Objects;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;

public final class IceRapierListener implements Listener {
    /** Minecraft 26.4 renamed the entity tag; older servers only provide the legacy name. */
    static final String IMMUNE_ENTITY_TAG = "immune_to_freezing";
    static final String LEGACY_IMMUNE_ENTITY_TAG = "freeze_immune_entity_types";
    /** Minecraft 26.4 adds a dedicated ice crack; older servers fall back to the glass sound vanilla ice uses. */
    static final String HIT_SOUND = "block.brittle_ice.crack";
    static final String LEGACY_HIT_SOUND = "block.glass.break";
    private static final float HIT_SOUND_VOLUME = 0.7F;
    private static final float HIT_SOUND_PITCH = 1.3F;

    private final ItemIdentificationService identification;
    private final ItemAvailabilityService availability;
    private final RapierItemUpdater updater;
    private final IceRapierSettings settings;
    private final Tag<EntityType> immuneEntityTypes;
    private final Tag<Material> immuneWearables;
    private final @Nullable Sound hitSound;
    private volatile boolean running;

    public IceRapierListener(ItemIdentificationService identification, ItemAvailabilityService availability,
            RapierItemUpdater updater, IceRapierSettings settings) {
        this(identification, availability, updater, settings,
                firstAvailable(key -> Bukkit.getTag(Tag.REGISTRY_ENTITY_TYPES, key, EntityType.class),
                        IMMUNE_ENTITY_TAG, LEGACY_IMMUNE_ENTITY_TAG),
                Bukkit.getTag(Tag.REGISTRY_ITEMS, NamespacedKey.minecraft("freeze_immune_wearables"), Material.class),
                firstAvailable(Registry.SOUNDS::get, HIT_SOUND, LEGACY_HIT_SOUND));
    }

    IceRapierListener(ItemIdentificationService identification, ItemAvailabilityService availability,
            RapierItemUpdater updater, IceRapierSettings settings,
            @Nullable Tag<EntityType> immuneEntityTypes, @Nullable Tag<Material> immuneWearables,
            @Nullable Sound hitSound) {
        this.identification = Objects.requireNonNull(identification);
        this.availability = Objects.requireNonNull(availability);
        this.updater = Objects.requireNonNull(updater);
        this.settings = Objects.requireNonNull(settings);
        this.immuneEntityTypes = Objects.requireNonNull(immuneEntityTypes, "Freeze-immune entity tag");
        this.immuneWearables = Objects.requireNonNull(immuneWearables, "Freeze-immune wearable tag");
        this.hitSound = hitSound;
    }

    /** Returns the first vanilla entry the server provides, trying the keys in order. */
    static <T> @Nullable T firstAvailable(Function<NamespacedKey, @Nullable T> lookup, String... keys) {
        for (String key : keys) {
            T value = lookup.apply(NamespacedKey.minecraft(key));
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    public void start() {
        running = true;
    }

    public void stop() {
        running = false;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!running || event.isCancelled()
                || (event.getCause() != DamageCause.ENTITY_ATTACK && event.getCause() != DamageCause.ENTITY_SWEEP_ATTACK)
                || DamageFlow.isSecondaryDamage(event)
                || !(event.getDamager() instanceof Player attacker)
                || !(event.getEntity() instanceof LivingEntity victim) || attacker == victim
                || !SchedulerCompat.isOwnedByCurrentRegion(attacker)
                || !SchedulerCompat.isOwnedByCurrentRegion(victim)) {
            return;
        }
        double damage = event.getFinalDamage();
        if (!Double.isFinite(damage) || damage <= 0.0D || !attacker.isOnline() || !attacker.isValid()
                || attacker.isDead() || !victim.isValid() || victim.isDead()
                || attacker.getWorld() != victim.getWorld()) {
            return;
        }
        ItemStack weapon = attacker.getInventory().getItemInMainHand();
        String itemId = identification.getItemId(weapon);
        if (itemId == null || !availability.isEnabled(itemId) || updater.getTier(weapon) != RapierTier.ICE
                || (event.getCause() == DamageCause.ENTITY_SWEEP_ATTACK
                        && updater.getMode(weapon) != RapierMode.CUT)
                || isImmune(victim)) {
            return;
        }
        int currentTicks = victim.getFreezeTicks();
        if (currentTicks < settings.freezeTicks()) {
            victim.setFreezeTicks(settings.freezeTicks());
        }
        if (settings.hitSound() && hitSound != null) {
            victim.getWorld().playSound(victim.getLocation(), hitSound, SoundCategory.PLAYERS,
                    HIT_SOUND_VOLUME, HIT_SOUND_PITCH);
        }
    }

    private boolean isImmune(LivingEntity victim) {
        if (victim.getType() == EntityType.SKELETON || immuneEntityTypes.isTagged(victim.getType())
                || victim instanceof Player player && player.getGameMode() == GameMode.SPECTATOR) {
            return true;
        }
        EntityEquipment equipment = victim.getEquipment();
        if (equipment != null) {
            for (ItemStack armor : equipment.getArmorContents()) {
                if (isImmuneWearable(armor)) {
                    return true;
                }
            }
        }
        return victim instanceof Horse horse && isImmuneWearable(horse.getInventory().getArmor());
    }

    private boolean isImmuneWearable(ItemStack item) {
        return item != null && immuneWearables.isTagged(item.getType());
    }
}
