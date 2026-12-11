package pepin.pepeforge.weapons.solarshield;

import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityCombustByEntityEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageModifier;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.entity.Item;
import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.util.combat.DamageFlow;
import pepin.pepeforge.util.scheduler.SchedulerCompat;
import pepin.pepeforge.util.scheduler.ScheduledTaskCompat;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SolarShieldListener implements Listener {

    private static final int OFF_HAND_INVENTORY_SLOT = 40;

    private final JavaPlugin plugin;
    private final ItemIdentificationService identification;
    private final ItemAvailabilityService availability;
    private final SolarShieldVisualUpdater visualUpdater;
    private final PluginLang lang;

    private static final int UPDATE_PERIOD_TICKS = 2;

    private final Map<UUID, Double> offHandProgress = new ConcurrentHashMap<>();
    private final Map<UUID, Double> mainHandProgress = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> passiveTicks = new ConcurrentHashMap<>();
    private final Object taskLock = new Object();
    private final Map<UUID, Set<ScheduledTaskCompat>> entityTasks = new ConcurrentHashMap<>();

    private ScheduledTaskCompat statusTask;
    private volatile long lifecycleGeneration;
    private volatile boolean running;
    private final pepin.pepeforge.util.ui.BossBarManager bossBarManager;

    public SolarShieldListener(JavaPlugin plugin, ItemIdentificationService identification,
            ItemAvailabilityService availability, SolarShieldVisualUpdater visualUpdater,
            PluginLang lang, pepin.pepeforge.util.ui.BossBarManager bossBarManager) {
        this.plugin = plugin;
        this.identification = identification;
        this.availability = availability;
        this.visualUpdater = visualUpdater;
        this.lang = lang;
        this.bossBarManager = bossBarManager;
    }

    public void startStatusTask() {
        synchronized (taskLock) {
            if (running) {
                return;
            }
            long generation = lifecycleGeneration + 1L;
            // Run every 2 ticks for smooth UI
            ScheduledTaskCompat scheduledTask = SchedulerCompat.runTimer(plugin, () -> {
                if (!isRunning(generation)) {
                    return;
                }
                for (Player player : plugin.getServer().getOnlinePlayers()) {
                    if (!isRunning(generation)) {
                        return;
                    }
                    SchedulerCompat.runForPlayer(player, plugin, () -> {
                        if (!isRunning(generation) || !player.isOnline()) {
                            return;
                        }
                        UUID playerId = player.getUniqueId();

                        int pTicks = passiveTicks.getOrDefault(playerId, 0) + UPDATE_PERIOD_TICKS;
                        boolean doPassiveDischarge = false;
                        if (pTicks >= SolarShieldDefinition.DISCHARGE_TICKS) {
                            pTicks = 0;
                            doPassiveDischarge = true;
                        }
                        passiveTicks.put(playerId, pTicks);

                        PlayerInventory inv = player.getInventory();

                        // Shields elsewhere in the inventory slowly lose charges; both hands advance below.
                        if (doPassiveDischarge) {
                            for (int i = 0; i < inv.getSize(); i++) {
                                if (i == inv.getHeldItemSlot() || i == OFF_HAND_INVENTORY_SLOT) {
                                    continue;
                                }
                                ItemStack item = inv.getItem(i);
                                if (isSolarShield(item)) {
                                    int currentCharges = getCharges(item);
                                    if (currentCharges > 0) {
                                        visualUpdater.updateVisuals(item, currentCharges - 1);
                                        inv.setItem(i, item);
                                    }
                                }
                            }
                        }

                        double intensity = SolarPower.getSolarIntensity(player);
                        SolarCharge offHandCharge = advanceHeldShield(player, false, offHandProgress, intensity);
                        SolarCharge mainHandCharge = advanceHeldShield(player, true, mainHandProgress, intensity);
                        // The bar follows the off-hand shield, the one that blocks, when both hands hold one.
                        updateStatusBar(player, offHandCharge != null ? offHandCharge : mainHandCharge, intensity);
                    });
                }
            }, UPDATE_PERIOD_TICKS, UPDATE_PERIOD_TICKS);
            lifecycleGeneration = generation;
            running = true;
            statusTask = scheduledTask;
        }
    }

    public void stop() {
        synchronized (taskLock) {
            running = false;
            lifecycleGeneration++;
            if (statusTask != null) {
                statusTask.cancel();
                statusTask = null;
            }
            entityTasks.values().forEach(tasks -> tasks.forEach(ScheduledTaskCompat::cancel));
            entityTasks.clear();
            offHandProgress.clear();
            mainHandProgress.clear();
            passiveTicks.clear();
        }
    }

    private boolean isRunning(long generation) {
        return running && lifecycleGeneration == generation;
    }

    /**
     * Charges or discharges the Solar Shield in one hand. Returns its new state, or {@code null} when that hand
     * holds no Solar Shield.
     */
    private SolarCharge advanceHeldShield(Player player, boolean mainHand, Map<UUID, Double> progressByPlayer,
            double intensity) {
        UUID playerId = player.getUniqueId();
        PlayerInventory inventory = player.getInventory();
        ItemStack shield = shieldInHand(inventory, mainHand);
        if (!isSolarShield(shield)) {
            progressByPlayer.remove(playerId);
            return null;
        }

        int charges = getCharges(shield);
        SolarCharge next = new SolarCharge(charges, progressByPlayer.getOrDefault(playerId, 0.0D))
                .advance(intensity, UPDATE_PERIOD_TICKS);
        if (next.isEmpty()) {
            progressByPlayer.remove(playerId);
        } else {
            progressByPlayer.put(playerId, next.progress());
        }
        if (next.charges() != charges) {
            visualUpdater.updateVisuals(shield, next.charges());
            if (mainHand) {
                inventory.setItemInMainHand(shield);
            } else {
                inventory.setItemInOffHand(shield);
            }
            if (next.charges() > charges) {
                player.getWorld().spawnParticle(Particle.WAX_ON, player.getLocation().add(0, 1, 0),
                        10, 0.3, 0.3, 0.3, 0.05);
                player.getWorld().playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1.0f, 1.5f);
            }
        }
        return next;
    }

    private void updateStatusBar(Player player, SolarCharge shown, double intensity) {
        if (shown == null || (intensity <= 0.0D && shown.isEmpty())) {
            bossBarManager.removeBar(player, "solar_shield");
        } else if (intensity <= 0.0D) {
            updateBossBar(player, shown.progress(), shown.charges(), false);
        } else if (shown.charges() >= SolarShieldDefinition.MAX_CHARGES) {
            showReadyBossBar(player);
        } else {
            updateBossBar(player, shown.progress(), shown.charges(), true);
        }
    }

    private ScheduledTaskCompat scheduleEntityTimer(
            Entity entity,
            Runnable runner,
            Runnable retired,
            long generation,
            long delayTicks,
            long periodTicks) {
        synchronized (taskLock) {
            if (!isRunning(generation)) {
                return null;
            }
            ScheduledTaskCompat task = SchedulerCompat.runTimerForEntity(
                    entity, plugin, runner, retired, delayTicks, periodTicks);
            entityTasks.computeIfAbsent(entity.getUniqueId(), ignored -> ConcurrentHashMap.newKeySet()).add(task);
            return task;
        }
    }

    private void finishEntityTask(UUID entityId, ScheduledTaskCompat task) {
        if (task == null) {
            return;
        }
        task.cancel();
        Set<ScheduledTaskCompat> tasks = entityTasks.get(entityId);
        if (tasks != null && tasks.remove(task) && tasks.isEmpty()) {
            entityTasks.remove(entityId, tasks);
        }
    }

    private void cancelEntityTasks(UUID entityId) {
        Set<ScheduledTaskCompat> tasks = entityTasks.remove(entityId);
        if (tasks != null) {
            tasks.forEach(ScheduledTaskCompat::cancel);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID playerId = event.getPlayer().getUniqueId();
        offHandProgress.remove(playerId);
        mainHandProgress.remove(playerId);
        passiveTicks.remove(playerId);
        cancelEntityTasks(playerId);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!running) {
            return;
        }
        if (!(event.getEntity() instanceof Player player)
                || !(event.getDamager() instanceof LivingEntity attacker)
                || attacker == player
                || DamageFlow.isSecondaryDamage(event)
                || !player.isBlocking()
                || !isStoppedByShield(event)
                || !canRetaliate(player, attacker)) {
            return;
        }

        PlayerInventory inventory = player.getInventory();
        boolean mainHand = isMainHandShieldRaised(inventory);
        ItemStack blockingShield = shieldInHand(inventory, mainHand);
        if (!isSolarShield(blockingShield) || getCharges(blockingShield) <= 0) {
            return;
        }

        // The accepted incoming hit does not authorize effects against the attacker, so the
        // retaliation is gated by the ignition event that protection plugins already observe.
        EntityCombustByEntityEvent combustEvent = new EntityCombustByEntityEvent(
                player, attacker, SolarShieldDefinition.RETALIATION_FIRE_SECONDS);
        plugin.getServer().getPluginManager().callEvent(combustEvent);
        if (combustEvent.isCancelled() || !running || !canRetaliate(player, attacker)) {
            return;
        }

        // Another combust listener may have changed the hands; spend the charge only from the same raised shield.
        ItemStack activeShield = shieldInHand(inventory, mainHand);
        int charges = isMainHandShieldRaised(inventory) == mainHand && isSolarShield(activeShield)
                ? getCharges(activeShield) : 0;
        if (charges > 0) {
            visualUpdater.updateVisuals(activeShield, charges - 1);
            if (mainHand) {
                inventory.setItemInMainHand(activeShield);
            } else {
                inventory.setItemInOffHand(activeShield);
            }
            int fireTicks = Math.round(combustEvent.getDuration() * 20.0F);
            if (fireTicks > 0) {
                attacker.setFireTicks(Math.max(attacker.getFireTicks(), fireTicks));
            }

            if (attacker instanceof org.bukkit.entity.Mob mob) {
                mob.setTarget(null);
                mob.addPotionEffect(
                        new org.bukkit.potion.PotionEffect(org.bukkit.potion.PotionEffectType.SLOWNESS, 40, 1));
            }
            // player.getWorld().spawnParticle(Particle.EXPLOSION,
            // player.getLocation().add(0, 1, 0), 1);
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_BLAZE_SHOOT, 1.0f, 1.2f);

            long generation = lifecycleGeneration;
            class FlashbangRunnable implements Runnable {
                volatile ScheduledTaskCompat taskRef;
                volatile boolean retired;
                int ticksElapsed = 0;

                private void finish() {
                    finishEntityTask(attacker.getUniqueId(), taskRef);
                }

                private void onRetired() {
                    retired = true;
                    finish();
                }

                @Override
                public void run() {
                    if (!isRunning(generation) || !attacker.isValid() || attacker.isDead() || ticksElapsed >= 40) {
                        finish();
                        return;
                    }
                    ticksElapsed += 2;
                    org.bukkit.Location eyeLoc = attacker.getEyeLocation();
                    org.bukkit.util.Vector dir = eyeLoc.getDirection().multiply(0.5);
                    org.bukkit.Location targetLoc = eyeLoc.add(dir);

                    Particle.DustOptions dust = new Particle.DustOptions(org.bukkit.Color.WHITE, 4.0f);
                    attacker.getWorld().spawnParticle(Particle.DUST, targetLoc, 25, 0.4, 0.4, 0.4, 0.0, dust);
                    // attacker.getWorld().spawnParticle(Particle.CAMPFIRE_COSY_SMOKE, targetLoc,
                    // 10, 0.3, 0.3, 0.3, 0.02);
                }
            }
            FlashbangRunnable runner = new FlashbangRunnable();
            runner.taskRef = scheduleEntityTimer(attacker, runner, runner::onRetired, generation, 1L, 2L);
            if (runner.retired) {
                runner.finish();
            }
        }
    }

    @EventHandler
    public void onPrepareItemCraft(PrepareItemCraftEvent event) {
        if (event.getRecipe() == null) {
            return;
        }

        CraftingInventory inv = event.getInventory();
        for (ItemStack item : inv.getMatrix()) {
            if (isSolarShield(item)) {
                inv.setResult(null);
                break;
            }
        }
    }

    @SuppressWarnings("deprecation")
    static boolean isStoppedByShield(EntityDamageEvent event) {
        return event.isApplicable(DamageModifier.BLOCKING) && event.getDamage(DamageModifier.BLOCKING) < 0.0D;
    }

    private static boolean canRetaliate(Player player, LivingEntity attacker) {
        return SchedulerCompat.isOwnedByCurrentRegion(player)
                && SchedulerCompat.isOwnedByCurrentRegion(attacker)
                && player.isOnline() && !player.isDead()
                && attacker.isValid() && !attacker.isDead()
                && player.getWorld().equals(attacker.getWorld());
    }

    /**
     * The shield that blocks is the one that retaliates and spends a charge. A shield in the main hand is raised
     * before the off-hand one, so the off-hand shield blocks only while the main hand holds no shield.
     */
    private static boolean isMainHandShieldRaised(PlayerInventory inventory) {
        return inventory.getItemInMainHand().getType() == Material.SHIELD;
    }

    private static ItemStack shieldInHand(PlayerInventory inventory, boolean isMainHand) {
        return isMainHand ? inventory.getItemInMainHand() : inventory.getItemInOffHand();
    }

    private int getCharges(ItemStack item) {
        return visualUpdater.getCharges(item);
    }

    private boolean isSolarShield(ItemStack item) {
        return identification.matches(item, SolarShieldDefinition.ITEM_ID)
                && availability.isEnabled(SolarShieldDefinition.ITEM_ID);
    }

    private void updateBossBar(Player player, double progress, int charges, boolean charging) {
        progress = Math.max(0.0D, Math.min(1.0D, progress));

        String langKey = charging ? "messages.solar_shield.charge" : "messages.solar_shield.discharging";
        String message = lang.text(langKey)
                .replace("{bar}", "")
                .replace("{charges}", String.valueOf(charges))
                .replace("  ", " ").trim();

        bossBarManager.updateBar(player, "solar_shield", message, progress, org.bukkit.boss.BarColor.YELLOW);
    }

    private void showReadyBossBar(Player player) {
        String message = lang.text("messages.solar_shield.ready")
                .replace("{bar}", "")
                .replace("  ", " ").trim();
        bossBarManager.updateBar(player, "solar_shield", message, 1.0D, org.bukkit.boss.BarColor.YELLOW);
    }

    private void resetShield(ItemStack shield) {
        visualUpdater.updateVisuals(shield, 0);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onItemSpawn(ItemSpawnEvent event) {
        if (!running) {
            return;
        }
        Item itemEntity = event.getEntity();
        ItemStack item = itemEntity.getItemStack();
        if (isSolarShield(item)) {
            long generation = lifecycleGeneration;
            class DroppedShieldRunner implements Runnable {
                volatile ScheduledTaskCompat taskRef;
                volatile boolean retired;
                double progress = 0.0;

                private void finish() {
                    finishEntityTask(itemEntity.getUniqueId(), taskRef);
                }

                private void onRetired() {
                    retired = true;
                    finish();
                }

                @Override
                public void run() {
                    if (!isRunning(generation) || !itemEntity.isValid() || itemEntity.isDead()) {
                        finish();
                        return;
                    }

                    ItemStack shield = itemEntity.getItemStack();
                    int charges = getCharges(shield);
                    SolarCharge next = new SolarCharge(charges, progress).advance(
                            SolarPower.getSolarIntensity(itemEntity.getLocation()), UPDATE_PERIOD_TICKS);
                    progress = next.progress();
                    if (next.charges() != charges) {
                        visualUpdater.updateVisuals(shield, next.charges());
                        itemEntity.setItemStack(shield);
                        if (next.charges() > charges) {
                            itemEntity.getWorld().spawnParticle(Particle.WAX_ON,
                                    itemEntity.getLocation().add(0, 0.5, 0), 5, 0.2, 0.2, 0.2, 0.05);
                        }
                    }
                }
            }

            DroppedShieldRunner runner = new DroppedShieldRunner();
            runner.taskRef = scheduleEntityTimer(itemEntity, runner, runner::onRetired, generation,
                    UPDATE_PERIOD_TICKS, UPDATE_PERIOD_TICKS);
            if (runner.retired) {
                runner.finish();
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        Inventory clickedInv = event.getClickedInventory();
        if (clickedInv == null)
            return;

        Inventory topInv = event.getView().getTopInventory();
        if (topInv.getType() == InventoryType.PLAYER || topInv.getType() == InventoryType.CRAFTING) {
            return;
        }

        if (event.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY
                && clickedInv.getType() == InventoryType.PLAYER) {
            ItemStack item = event.getCurrentItem();
            if (isSolarShield(item) && getCharges(item) > 0) {
                resetShield(item);
                event.setCurrentItem(item);
            }
        }

        if (clickedInv.equals(topInv)) {
            ItemStack cursorItem = event.getCursor();
            if (isSolarShield(cursorItem) && getCharges(cursorItem) > 0) {
                resetShield(cursorItem);
            }

            if (event.getClick() == ClickType.SWAP_OFFHAND
                    && event.getWhoClicked() instanceof Player player) {
                ItemStack offHandItem = player.getInventory().getItemInOffHand();
                if (isSolarShield(offHandItem) && getCharges(offHandItem) > 0) {
                    resetShield(offHandItem);
                    player.getInventory().setItemInOffHand(offHandItem);
                }

                ItemStack clickedItem = event.getCurrentItem();
                if (isSolarShield(clickedItem) && getCharges(clickedItem) > 0) {
                    resetShield(clickedItem);
                    event.setCurrentItem(clickedItem);
                }
                return;
            }

            if (event.getAction() == InventoryAction.HOTBAR_SWAP
                    && event.getClick() == ClickType.NUMBER_KEY) {
                Inventory bottomInv = event.getView().getBottomInventory();
                int hotbarButton = event.getHotbarButton();
                if (hotbarButton < 0 || hotbarButton >= Math.min(9, bottomInv.getSize())) {
                    return;
                }

                ItemStack hotbarItem = bottomInv.getItem(hotbarButton);
                if (isSolarShield(hotbarItem) && getCharges(hotbarItem) > 0) {
                    resetShield(hotbarItem);
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInventoryDrag(InventoryDragEvent event) {
        Inventory topInv = event.getView().getTopInventory();
        if (topInv.getType() == InventoryType.PLAYER || topInv.getType() == InventoryType.CRAFTING)
            return;

        ItemStack oldCursor = event.getOldCursor();
        if (isSolarShield(oldCursor) && getCharges(oldCursor) > 0) {
            for (java.util.Map.Entry<Integer, ItemStack> entry : event.getNewItems().entrySet()) {
                if (entry.getKey() < topInv.getSize()) {
                    resetShield(entry.getValue());
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInventoryMoveItem(InventoryMoveItemEvent event) {
        ItemStack item = event.getItem();
        if (isSolarShield(item) && getCharges(item) > 0) {
            resetShield(item);
            event.setItem(item);
        }
    }
}
