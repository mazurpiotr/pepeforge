package pepin.pepeforge.weapons.throwingknife;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Transformation;
import org.jspecify.annotations.NonNull;
import pepin.pepeforge.config.setting.ConfigSpec;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.util.cooldown.CooldownManager;
import pepin.pepeforge.util.combat.DamageFlow;
import pepin.pepeforge.util.itemmeta.ItemMetaCompat;
import pepin.pepeforge.util.scheduler.SchedulerCompat;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Objects;

public final class ThrowingKnifeListener implements Listener {

    private final JavaPlugin plugin;
    private final ItemFactory itemFactory;
    private final ItemIdentificationService identification;
    private final ItemAvailabilityService availability;
    private final CooldownManager cooldownManager;
    /** The vanilla model of air renders nothing, so the ItemDisplay passenger stays the only visible knife. */
    static final @NonNull NamespacedKey INVISIBLE_ITEM_MODEL = Objects.requireNonNull(NamespacedKey.minecraft("air"));
    private static final @NonNull PersistentDataType<Byte, Byte> PROJECTILE_DATA_TYPE = Objects.requireNonNull(
            PersistentDataType.BYTE);

    private final @NonNull NamespacedKey projectileKey;
    private final Set<ItemDisplay> activeDisplays = ConcurrentHashMap.newKeySet();

    public ThrowingKnifeListener(JavaPlugin plugin, ItemFactory itemFactory,
            ItemIdentificationService identification, ItemAvailabilityService availability,
            CooldownManager cooldownManager) {
        this.plugin = plugin;
        this.itemFactory = itemFactory;
        this.identification = identification;
        this.availability = availability;
        this.cooldownManager = cooldownManager;
        this.projectileKey = new NamespacedKey(plugin, "throwing_knife_projectile");
    }

    public void cleanup() {
        if (!SchedulerCompat.isServerStopping()) {
            for (ItemDisplay display : activeDisplays) {
                removeDisplay(display);
            }
        }
        activeDisplays.clear();
    }

    private void removeDisplay(ItemDisplay display) {
        Runnable remove = () -> {
            if (display.isValid()) {
                display.remove();
            }
        };
        if (SchedulerCompat.isOwnedByCurrentRegion(display)) {
            remove.run();
        } else {
            SchedulerCompat.runForEntity(display, plugin, remove);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || event.useItemInHand() == Event.Result.DENY) {
            return;
        }
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        if (!availability.isEnabled(ThrowingKnifeDefinition.ITEM_ID)
                || !identification.matches(item, ThrowingKnifeDefinition.ITEM_ID)) {
            return;
        }

        Action action = event.getAction();
        if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
            // Allow opening chests, doors, crafting tables, etc. if player is not sneaking
            if (event.getClickedBlock() != null && event.getClickedBlock().getType().isInteractable() && !player.isSneaking()) {
                return;
            }
            event.setCancelled(true);
            throwKnife(player, item);
        }
    }

    private void throwKnife(Player player, ItemStack item) {
        if (cooldownManager.isOnCooldown(player, "throwing_knife")) {
            return;
        }

        if (!availability.isEnabled(ThrowingKnifeDefinition.ITEM_ID)) {
            return;
        }

        cooldownManager.setCooldown(player, "throwing_knife",
                ConfigSpec.ThrowingKnife.COOLDOWN_MS.readLong(plugin.getConfig()));

        player.swingMainHand();

        if (player.getGameMode() != GameMode.CREATIVE) {
            item.setAmount(item.getAmount() - 1);
        }

        Location eyeLoc = player.getEyeLocation();

        @NonNull World playerWorld = Objects.requireNonNull(player.getWorld());
        @NonNull Snowball snowball = Objects.requireNonNull(
                playerWorld.spawn(eyeLoc, Snowball.class, sb -> {
                    sb.setShooter(player);
                    sb.setRotation(eyeLoc.getYaw(), eyeLoc.getPitch());
                    sb.setItem(carrierItem());
                    sb.setVelocity(eyeLoc.getDirection().multiply(1.6D));
                    sb.getPersistentDataContainer().set(projectileKey, PROJECTILE_DATA_TYPE, (byte) 1);
                }));

        ItemStack visualItem = itemFactory.create(ThrowingKnifeDefinition.ITEM_ID);
        visualItem.setAmount(1);

        Location spawnLoc = snowball.getLocation();
        spawnLoc.setYaw(eyeLoc.getYaw());
        spawnLoc.setPitch(eyeLoc.getPitch());

        // Spawn non-billboard ItemDisplay to act as custom projectile model
        @NonNull World snowballWorld = Objects.requireNonNull(snowball.getWorld());
        @NonNull ItemDisplay itemDisplay = Objects.requireNonNull(
                snowballWorld.spawn(spawnLoc, ItemDisplay.class, display -> {
                    display.setItemStack(visualItem);
                    display.setBillboard(Display.Billboard.FIXED);
                    display.setGravity(false);
                    display.setPersistent(false);

                    Transformation trans = display.getTransformation();
                    // Offset vertically to center item inside the snowball passenger seat
                    trans.getTranslation().set(0f, -0.2f, 0f);
                    // Rotate local Yaw, Pitch, and Roll based on ThrowingKnifeDefinition configuration
                    trans.getLeftRotation()
                            .identity()
                            .rotateY((float) Math.toRadians(ThrowingKnifeDefinition.ROTATION_YAW))
                            .rotateX((float) Math.toRadians(ThrowingKnifeDefinition.ROTATION_PITCH))
                            .rotateZ((float) Math.toRadians(ThrowingKnifeDefinition.ROTATION_ROLL));
                    display.setTransformation(trans);
                }));

        snowball.addPassenger(itemDisplay);
        activeDisplays.add(itemDisplay);

        // Schedule timeout cleanup in case entity despawns abnormally
        SchedulerCompat.runLaterForEntity(itemDisplay, plugin, () -> {
            if (itemDisplay.isValid()) {
                itemDisplay.remove();
            }
            activeDisplays.remove(itemDisplay);
        }, 100L);

        player.sendEquipmentChange(player, EquipmentSlot.HAND, new ItemStack(Material.AIR));

        SchedulerCompat.runLaterForPlayer(player, plugin, () -> {
            if (!player.isOnline()) {
                return;
            }
            ItemStack currentInHand = player.getInventory().getItemInMainHand();
            player.sendEquipmentChange(player, EquipmentSlot.HAND, currentInHand);
        }, 3L);
    }

    /**
     * Minecraft 26.4 clients build the hit particles of a snowball from its item and disconnect on an empty one,
     * so the carrier holds a real item whose model renders nothing.
     */
    static @NonNull ItemStack carrierItem() {
        ItemStack carrier = new ItemStack(Material.SNOWBALL);
        ItemMeta meta = carrier.getItemMeta();
        if (meta != null) {
            ItemMetaCompat.setItemModel(meta, INVISIBLE_ITEM_MODEL);
            carrier.setItemMeta(meta);
        }
        return carrier;
    }

    @EventHandler(ignoreCancelled = true)
    public void onProjectileHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Snowball snowball)) {
            return;
        }
        if (!snowball.getPersistentDataContainer().has(projectileKey, PROJECTILE_DATA_TYPE)) {
            return;
        }

        // The knife handles its own hit: vanilla would broadcast snowball particles built from the invisible
        // carrier item and apply snowball damage and knockback.
        event.setCancelled(true);

        // Clean up visual display passengers
        snowball.getPassengers().forEach(passenger -> {
            passenger.remove();
            activeDisplays.remove(passenger);
        });

        if (event.getHitEntity() != null) {
            if (event.getHitEntity() instanceof LivingEntity target) {
                if (snowball.getShooter() instanceof Player shooter) {
                    DamageSource damageSource = DamageSource.builder(DamageType.THROWN)
                            .withCausingEntity(shooter)
                            .withDirectEntity(snowball)
                            .build();
                    if (DamageFlow.damage(target, ConfigSpec.ThrowingKnife.DAMAGE.read(plugin.getConfig()), snowball, damageSource)
                            .accepted()) {
                        @NonNull World targetWorld = Objects.requireNonNull(target.getWorld());
                        targetWorld.playSound(target.getLocation(), Sound.ITEM_TRIDENT_HIT, 1.0f, 1.0f);
                    }
                }
            }
        } else if (event.getHitBlock() != null) {
            Location hitLoc = snowball.getLocation();

            @NonNull World projectileWorld = Objects.requireNonNull(snowball.getWorld());
            projectileWorld.playSound(hitLoc, Sound.BLOCK_METAL_HIT, 0.5f, 1.8f);
            projectileWorld.dropItemNaturally(hitLoc, itemFactory.create(ThrowingKnifeDefinition.ITEM_ID));
        }
        snowball.remove();
    }

}
