package pepin.pepeforge.weapons.greatsword;

import org.bukkit.FluidCollisionMode;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageAbortEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerAnimationType;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NonNull;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.util.scheduler.ScheduledTaskCompat;
import pepin.pepeforge.util.scheduler.SchedulerCompat;
import pepin.pepeforge.util.combat.CombatUtils;
import pepin.pepeforge.util.combat.TwoHandedEquipmentHandler;
import pepin.pepeforge.util.ui.ActionBarHelper;
import pepin.pepeforge.util.combat.DamageFlow;
import pepin.pepeforge.util.combat.CombatEffects;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public final class GreatswordListener implements Listener, TwoHandedEquipmentHandler {

    private static final int COMBO_STAGE_MAX = 5;
    private static final int STATUS_INTERVAL_TICKS = 1;
    private static final int MOMENTUM_BAR_SEGMENTS = 21;
    private static final int MOMENTUM_BAR_TAIL_TICKS = 10;
    // Window offsets are measured from the tick at which the next swing is charged.
    private static final int MOMENTUM_INNER_START_OFFSET = 2;
    private static final int MOMENTUM_INNER_END_OFFSET = 9;
    private static final int MOMENTUM_WINDOW_TICKS = 11;
    private static final float FULL_CHARGE_THRESHOLD = 0.9F;
    private static final double DEFAULT_ATTACK_SPEED = 4.0D;
    private static final double MIN_ATTACK_SPEED = 0.05D;
    private static final int MICRO_DASH_MIN_STAGE = 2;
    private static final int PENDING_SWING_DAMAGE_GRACE_TICKS = 1;
    private static final int NON_COMBAT_INTERACTION_GRACE_TICKS = 1;
    /**
     * After a left click that hits neither an entity nor a block, the vanilla client in Survival and Adventure
     * ignores further clicks for 10 ticks (its miss time) and sends no swing. Momentum built by such a swing
     * waits at least this long, so the cue and the window match the next swing the client can send.
     */
    static final long CLIENT_MISS_DELAY_TICKS = 10L;
    /**
     * While a block is being dug, the client repeats the swing every tick the button stays held. A few ticks of
     * network jitter are tolerated; a swing this soon after the previous one could not be charged anyway.
     */
    private static final int DIG_CONTINUATION_TICKS = 3;
    private static final double FIXED_REACH_BONUS = 0.45D;
    private static final double AREA_ATTACK_RANGE = 3.45D;
    private static final double AREA_BASE_ARC_DEGREES = 70.0D;
    private static final double AREA_STAGE_ARC_DEGREES = 14.0D;
    private static final int AREA_MAX_TARGETS = 6;
    private static final double AREA_DAMAGE_MULTIPLIER = 0.60D;
    private static final double AREA_KNOCKBACK_BASE = 0.25D;
    private static final double AREA_KNOCKBACK_PER_STAGE = 0.06D;
    private static final int COMBO_BREAK_FATIGUE_DURATION_TICKS = 40;
    private static final int COMBO_BREAK_FATIGUE_AMPLIFIER = 0;
    private static final double DEFLECT_DAMAGE_REDUCTION_PER_STAGE = 0.05D;
    private static final double DEFLECT_FRONT_DOT_THRESHOLD = 0.10D;
    /**
     * The cue tells the player to swing, so it plays this long after the next swing is charged; a reaction to
     * it then lands inside the inner window instead of the cue sounding like an echo of the last click.
     */
    private static final long MOMENTUM_CUE_LEAD_TICKS = 4L;
    private static final float MOMENTUM_CUE_VOLUME = 0.25f;
    private static final float MOMENTUM_CUE_PITCH = 1.2f;

    private static final Map<UUID, Object> equipmentOwners = new ConcurrentHashMap<>();

    private final Object equipmentOwner = new Object();
    private final JavaPlugin plugin;
    private final ItemIdentificationService identification;
    private final ItemAvailabilityService availability;
    private final PluginLang lang;
    private final GreatswordSettings settings;
    private final NamespacedKey reachModifierKey;
    private final NamespacedKey projectileKnockbackResistanceKey;
    private final Map<UUID, ComboState> comboStates = new ConcurrentHashMap<>();
    private final Map<UUID, PendingSwing> pendingSwings = new ConcurrentHashMap<>();
    private final Map<UUID, Long> resolvedHitTicks = new ConcurrentHashMap<>();
    private final Map<UUID, Long> nonCombatInteractionTicks = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastSwingTicks = new ConcurrentHashMap<>();
    private final Map<UUID, DigState> digStates = new ConcurrentHashMap<>();
    private final Map<UUID, Long> momentumCueTicks = new ConcurrentHashMap<>();
    private final Set<UUID> momentumBarShown = ConcurrentHashMap.newKeySet();
    private final Set<UUID> cleavingPlayers = ConcurrentHashMap.newKeySet();
    private final Map<UUID, PlayerTask> projectileKnockbackTasks = new ConcurrentHashMap<>();
    private final Map<UUID, PlayerTask> statusTasks = new ConcurrentHashMap<>();
    private final Set<UUID> invalidEquipment = ConcurrentHashMap.newKeySet();
    private volatile boolean running;
    private volatile long generation;
    private boolean transientModifierLogged = false;

    public GreatswordListener(JavaPlugin plugin, ItemIdentificationService identification,
            ItemAvailabilityService availability, PluginLang lang, GreatswordSettings settings) {
        this.plugin = plugin;
        this.identification = identification;
        this.availability = availability;
        this.lang = lang;
        this.settings = Objects.requireNonNull(settings);
        this.reachModifierKey = new NamespacedKey(plugin, "greatsword_reach_bonus");
        this.projectileKnockbackResistanceKey = new NamespacedKey(plugin, "greatsword_projectile_knockback");
    }

    public void start() {
        if (!running) {
            generation++;
            running = true;
        }
    }

    @Override
    public void refreshEquipment(Player player, boolean notify) {
        if (!running) {
            return;
        }
        UUID playerId = player.getUniqueId();
        equipmentOwners.put(playerId, equipmentOwner);
        GreatswordTier tier = getEnabledTier(player.getInventory().getItemInMainHand());
        if (tier == null) {
            invalidEquipment.remove(playerId);
            clearPlayerState(player);
        } else if (!CombatUtils.hasEmptyOffHand(player)) {
            clearPlayerState(player);
            if (notify && invalidEquipment.add(playerId)) {
                ActionBarHelper.showActionBar(player, lang.text("messages.two_handed.offhand_required"));
            }
        } else {
            invalidEquipment.remove(playerId);
            applyReachModifier(player, FIXED_REACH_BONUS);
            PlayerTask registration = statusTasks.get(playerId);
            if (registration != null) {
                registration.tier = tier;
            }
        }
        equipmentOwners.put(playerId, equipmentOwner);
    }

    private boolean canUse(Player player) {
        refreshEquipment(player, true);
        return running
                && getEnabledTier(player.getInventory().getItemInMainHand()) != null
                && CombatUtils.hasEmptyOffHand(player);
    }

    private void ensureStatusTask(Player player, GreatswordTier tier) {
        UUID playerId = player.getUniqueId();
        if (!running || statusTasks.containsKey(playerId)
                || (!pendingSwings.containsKey(playerId) && !comboStates.containsKey(playerId))) {
            return;
        }
        PlayerTask registration = new PlayerTask(generation);
        registration.tier = tier;
        statusTasks.put(playerId, registration);
        registration.attach(SchedulerCompat.runTimerForEntity(player, plugin, () -> {
            if (!running || generation != registration.generation || statusTasks.get(playerId) != registration) {
                return;
            }
            if (!player.isOnline()) {
                retireStatusTask(playerId, registration);
                registration.cancel();
                return;
            }
            long currentTick = currentTick(player);
            expirePendingSwing(player, registration.tier, currentTick);
            ComboState state = comboStates.get(playerId);
            if (state != null && state.stage() > 0
                    && currentTick - state.lastSuccessTick() > comboExpiryTicks(state)) {
                breakCombo(player);
            } else if (state != null && state.stage() > 0) {
                playMomentumCue(player, state, currentTick);
                showMomentumActionBar(player, state, currentTick);
            }
            if (!pendingSwings.containsKey(playerId) && !comboStates.containsKey(playerId)) {
                cancelStatusTask(playerId);
            }
        }, () -> retireStatusTask(playerId, registration), 1L, STATUS_INTERVAL_TICKS));
    }

    private void retireStatusTask(UUID playerId, PlayerTask registration) {
        if (statusTasks.remove(playerId, registration)) {
            forgetPlayerState(playerId);
            invalidEquipment.remove(playerId);
            equipmentOwners.remove(playerId, equipmentOwner);
        }
    }

    private void cancelStatusTask(UUID playerId) {
        PlayerTask registration = statusTasks.remove(playerId);
        if (registration != null) {
            registration.cancel();
        }
    }

    public void stop() {
        running = false;
        generation++;
        statusTasks.values().forEach(PlayerTask::cancel);
        statusTasks.clear();
        projectileKnockbackTasks.values().forEach(PlayerTask::cancel);
        projectileKnockbackTasks.clear();
        invalidEquipment.clear();
        clearAllPlayerState();
    }

    public void clearAllPlayerState() {
        long cleanupGeneration = generation;
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            UUID playerId = player.getUniqueId();
            Runnable cleanup = () -> {
                if (generation == cleanupGeneration) {
                    clearPlayerState(player);
                }
            };
            if (SchedulerCompat.isOwnedByCurrentRegion(player)) {
                cleanup.run();
            } else {
                SchedulerCompat.runForPlayer(player, plugin, cleanup,
                        () -> {
                            if (generation == cleanupGeneration) {
                                forgetPlayerState(playerId);
                                equipmentOwners.remove(playerId, equipmentOwner);
                            }
                        });
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSwing(PlayerAnimationEvent event) {
        if (event.getAnimationType() != PlayerAnimationType.ARM_SWING) {
            return;
        }

        Player player = event.getPlayer();
        GreatswordTier tier = getEnabledTier(player.getInventory().getItemInMainHand());
        if (tier == null) {
            return;
        }

        if (!canUse(player)) {
            return;
        }

        UUID playerId = player.getUniqueId();
        long currentTick = currentTick(player);
        SwingSource source = classifyDigSwing(playerId, currentTick);
        if (source == SwingSource.DIG_CONTINUATION) {
            return;
        }
        cleanupResolvedHitTick(playerId, currentTick);
        cleanupNonCombatInteractionTick(playerId, currentTick);
        if (wasHitResolvedRecently(playerId, currentTick)
                || wasNonCombatInteractionRecently(playerId, currentTick)) {
            return;
        }

        boolean clientMissDelay = source == SwingSource.CLICK && player.getGameMode() != GameMode.CREATIVE;
        TimingResult timingResult = timingForSwing(player, currentTick, captureSwingCharge(player, currentTick));
        pendingSwings.put(playerId, new PendingSwing(currentTick, timingResult, clientMissDelay));

        if (!timingResult.canContinueCombo()) {
            breakCombo(player);
        }
        ensureStatusTask(player, tier);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) {
            return;
        }
        if (DamageFlow.isSecondaryDamage(event) || cleavingPlayers.contains(player.getUniqueId())) {
            return;
        }

        ItemStack weapon = player.getInventory().getItemInMainHand();
        GreatswordTier tier = getEnabledTier(weapon);
        if (tier == null) {
            return;
        }

        if (!(event.getEntity() instanceof LivingEntity primaryTarget) || primaryTarget == player) {
            return;
        }

        if (!canUse(player)) {
            return;
        }

        UUID playerId = player.getUniqueId();
        long currentTick = currentTick(player);
        PendingSwing swing = consumePendingSwing(player, currentTick);
        resolvedHitTicks.put(playerId, currentTick);

        if (!swing.timingResult().canContinueCombo()) {
            breakCombo(player);
            return;
        }

        int currentStage = currentStage(playerId);
        applyMicroDash(player, currentStage);
        List<LivingEntity> areaTargets = findAreaTargets(player, primaryTarget, currentStage);
        applyAreaAttack(player, areaTargets, event.getDamage() * AREA_DAMAGE_MULTIPLIER, currentStage, false);

        advanceCombo(player, currentStage, currentTick, false);
        ensureStatusTask(player, tier);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onProjectileDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player)
                || !(event.getDamager() instanceof Projectile)
                || !plugin.getConfig().getBoolean(
                        "mechanics.greatsword.projectile_knockback_immunity",
                        GreatswordDefinition.DEFAULT_PROJECTILE_KNOCKBACK_IMMUNITY)
                || currentStage(player.getUniqueId()) < 1
                || getEnabledTier(player.getInventory().getItemInMainHand()) == null
                || !canUse(player)) {
            return;
        }

        applyTemporaryProjectileKnockbackResistance(player);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDefensiveDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (cleavingPlayers.contains(player.getUniqueId())) {
            return;
        }

        GreatswordTier tier = getEnabledTier(player.getInventory().getItemInMainHand());
        if (tier == null || !canUse(player)) {
            return;
        }

        int stage = currentStage(player.getUniqueId());
        if (stage <= 0 || !isDamageSourceInFront(player, event.getDamager())) {
            return;
        }

        double reduction = Math.min(1.0D, stage * DEFLECT_DAMAGE_REDUCTION_PER_STAGE);
        event.setDamage(Math.max(0.0D, event.getDamage() * (1.0D - reduction)));
        playDeflectEffects(player, stage);
    }

    /** Cancelled too: a protection plugin may deny the dig, but the client keeps swinging while the button is held. */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onBlockDamage(BlockDamageEvent event) {
        Player player = event.getPlayer();
        if (getEnabledTier(player.getInventory().getItemInMainHand()) == null) {
            return;
        }
        digStates.put(player.getUniqueId(), new DigState(currentTick(player), DigState.NO_SWING));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onBlockDamageAbort(BlockDamageAbortEvent event) {
        digStates.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onBlockBreak(BlockBreakEvent event) {
        digStates.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        markNonCombatInteractionIfGreatsword(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        markNonCombatInteractionIfGreatsword(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onItemHeld(PlayerItemHeldEvent event) {
        clearPlayerState(event.getPlayer());
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        // Combo and swing ticks use the previous world's clock, which may be ahead of the new one.
        forgetPlayerState(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        invalidEquipment.remove(event.getPlayer().getUniqueId());
        clearPlayerState(event.getPlayer());
    }

    /**
     * A click on a block starts digging and swings once; holding the button repeats the swing every tick. Only
     * the first swing is an attack. A swing after a longer gap is a new click, even if no abort arrived.
     */
    private SwingSource classifyDigSwing(UUID playerId, long currentTick) {
        DigState dig = digStates.get(playerId);
        if (dig == null) {
            return SwingSource.CLICK;
        }
        if (dig.lastSwingTick() != DigState.NO_SWING) {
            if (currentTick - dig.lastSwingTick() <= DIG_CONTINUATION_TICKS) {
                digStates.put(playerId, new DigState(dig.startTick(), currentTick));
                return SwingSource.DIG_CONTINUATION;
            }
        } else if (currentTick - dig.startTick() <= DIG_CONTINUATION_TICKS) {
            digStates.put(playerId, new DigState(dig.startTick(), currentTick));
            return SwingSource.BLOCK_CLICK;
        }
        digStates.remove(playerId);
        return SwingSource.CLICK;
    }

    private PendingSwing consumePendingSwing(Player player, long currentTick) {
        UUID playerId = player.getUniqueId();
        PendingSwing swing = pendingSwings.remove(playerId);
        if (swing == null) {
            // Vanilla resets the attack strength before dispatching the damage event, so only the
            // tracked swing recovery still describes the charge of this hit.
            float charge = trackedSwingCharge(player, currentTick);
            lastSwingTicks.put(playerId, currentTick);
            return new PendingSwing(currentTick, timingForSwing(player, currentTick, charge), false);
        }

        if (currentTick - swing.tick() > PENDING_SWING_DAMAGE_GRACE_TICKS) {
            return new PendingSwing(currentTick, TimingResult.LATE, false);
        }
        return swing;
    }

    private void expirePendingSwing(Player player, GreatswordTier tier, long currentTick) {
        UUID playerId = player.getUniqueId();
        PendingSwing swing = pendingSwings.get(playerId);
        if (swing == null || currentTick - swing.tick() <= PENDING_SWING_DAMAGE_GRACE_TICKS) {
            return;
        }

        pendingSwings.remove(playerId);
        ComboState state = comboStates.get(playerId);
        if (swing.timingResult().canContinueCombo()) {
            int currentStage = state == null ? 0 : state.stage();
            applyMicroDash(player, currentStage);
            List<LivingEntity> areaTargets = findAreaTargets(player, null, currentStage);
            applyAreaAttack(
                    player,
                    areaTargets,
                    tier.attackDamage() * AREA_DAMAGE_MULTIPLIER,
                    currentStage,
                    true);
            advanceCombo(player, currentStage, swing.tick(), swing.clientMissDelay());
            return;
        }

        if (state != null || swing.timingResult() != TimingResult.OPENER) {
            breakCombo(player);
        }
    }

    private void cleanupResolvedHitTick(UUID playerId, long currentTick) {
        Long resolvedTick = resolvedHitTicks.get(playerId);
        if (resolvedTick != null && currentTick - resolvedTick > PENDING_SWING_DAMAGE_GRACE_TICKS) {
            resolvedHitTicks.remove(playerId);
        }
    }

    private boolean wasHitResolvedRecently(UUID playerId, long currentTick) {
        Long resolvedTick = resolvedHitTicks.get(playerId);
        return resolvedTick != null && currentTick - resolvedTick <= PENDING_SWING_DAMAGE_GRACE_TICKS;
    }

    private void cleanupNonCombatInteractionTick(UUID playerId, long currentTick) {
        Long interactionTick = nonCombatInteractionTicks.get(playerId);
        if (interactionTick != null && currentTick - interactionTick > NON_COMBAT_INTERACTION_GRACE_TICKS) {
            nonCombatInteractionTicks.remove(playerId);
        }
    }

    private boolean wasNonCombatInteractionRecently(UUID playerId, long currentTick) {
        Long interactionTick = nonCombatInteractionTicks.get(playerId);
        return interactionTick != null
                && currentTick - interactionTick <= NON_COMBAT_INTERACTION_GRACE_TICKS;
    }

    private void markNonCombatInteractionIfGreatsword(Player player) {
        if (getEnabledTier(player.getInventory().getItemInMainHand()) == null) {
            return;
        }
        nonCombatInteractionTicks.put(player.getUniqueId(), currentTick(player));
    }

    private TimingResult timingForSwing(Player player, long currentTick, float charge) {
        boolean charged = charge >= FULL_CHARGE_THRESHOLD;
        ComboState state = comboStates.get(player.getUniqueId());
        if (state == null || state.stage() <= 0) {
            return charged ? TimingResult.OPENER : TimingResult.EARLY;
        }
        if (!charged) {
            return TimingResult.EARLY;
        }

        long elapsed = currentTick - state.lastSuccessTick();
        if (elapsed > comboExpiryTicks(state)) {
            return TimingResult.LATE;
        }
        if (settings.momentumMode() == GreatswordMomentumMode.CONTINUOUS) {
            return TimingResult.CONTINUED;
        }
        long offset = elapsed - state.readyDelayTicks();
        if (offset >= MOMENTUM_INNER_START_OFFSET && offset <= MOMENTUM_INNER_END_OFFSET) {
            return TimingResult.INNER_SUCCESS;
        }
        return TimingResult.GRACE_SUCCESS;
    }

    private long comboExpiryTicks(ComboState state) {
        return settings.momentumMode() == GreatswordMomentumMode.CONTINUOUS
                ? settings.momentumIdleTicks()
                : state.readyDelayTicks() + MOMENTUM_WINDOW_TICKS;
    }

    /** Reads the swing charge and records the swing as the start of the next recovery. */
    private float captureSwingCharge(Player player, long currentTick) {
        float charge = Math.min(player.getAttackCooldown(), trackedSwingCharge(player, currentTick));
        lastSwingTicks.put(player.getUniqueId(), currentTick);
        return Float.isFinite(charge) ? charge : 0.0F;
    }

    /**
     * Mirrors the vanilla attack-strength recovery from the last swing seen by this listener. Servers do not
     * reliably reset the native attack strength for swings that hit nothing, so this bounds air-swing spam.
     */
    private float trackedSwingCharge(Player player, long currentTick) {
        Long lastSwingTick = lastSwingTicks.get(player.getUniqueId());
        if (lastSwingTick == null) {
            return 1.0F;
        }
        return chargeAfter(Math.max(0L, currentTick - lastSwingTick), attackPeriodTicks(player));
    }

    private static float chargeAfter(long ticks, double periodTicks) {
        return (float) Math.max(0.0D, Math.min(1.0D, (ticks + 0.5D) / periodTicks));
    }

    static long readyDelayTicks(double periodTicks) {
        long ticks = Math.max(0L, (long) Math.ceil(FULL_CHARGE_THRESHOLD * periodTicks - 0.5D));
        while (ticks > 0L && chargeAfter(ticks - 1L, periodTicks) >= FULL_CHARGE_THRESHOLD) {
            ticks--;
        }
        while (chargeAfter(ticks, periodTicks) < FULL_CHARGE_THRESHOLD) {
            ticks++;
        }
        return ticks;
    }

    private double attackPeriodTicks(Player player) {
        AttributeInstance attribute = player.getAttribute(Attribute.ATTACK_SPEED);
        double attackSpeed = attribute == null ? DEFAULT_ATTACK_SPEED : attribute.getValue();
        if (!Double.isFinite(attackSpeed)) {
            attackSpeed = DEFAULT_ATTACK_SPEED;
        }
        return 20.0D / Math.max(MIN_ATTACK_SPEED, attackSpeed);
    }

    private int currentStage(UUID playerId) {
        ComboState state = comboStates.get(playerId);
        return state == null ? 0 : state.stage();
    }

    private void advanceCombo(Player player, int currentStage, long currentTick, boolean clientMissDelay) {
        int nextStage = Math.min(COMBO_STAGE_MAX, currentStage + 1);
        long chargeDelay = readyDelayTicks(attackPeriodTicks(player));
        long readyDelay = clientMissDelay ? Math.max(chargeDelay, CLIENT_MISS_DELAY_TICKS) : chargeDelay;
        long cueDelay = Math.max(readyDelay, chargeDelay + MOMENTUM_CUE_LEAD_TICKS);
        comboStates.put(player.getUniqueId(), new ComboState(nextStage, currentTick, readyDelay, cueDelay));
    }

    private List<LivingEntity> findAreaTargets(
            Player player,
            LivingEntity excludedTarget,
            int stage) {
        Location eyeLocation = player.getEyeLocation();
        Vector facing = horizontalDirection(eyeLocation.getDirection());
        double range = AREA_ATTACK_RANGE;
        double maxDistanceSquared = range * range;
        double arcDegrees = AREA_BASE_ARC_DEGREES + AREA_STAGE_ARC_DEGREES * stage;
        double frontDotThreshold = Math.cos(Math.toRadians(arcDegrees / 2.0D));
        List<AreaCandidate> candidates = new ArrayList<>();

        for (Entity entity : player.getNearbyEntities(range, range, range)) {
            if (!(entity instanceof LivingEntity livingTarget)
                    || livingTarget == player
                    || livingTarget == excludedTarget
                    || !SchedulerCompat.isOwnedByCurrentRegion(livingTarget)
                    || livingTarget.isDead()
                    || !livingTarget.isValid()) {
                continue;
            }

            Vector toTarget = livingTarget.getEyeLocation().toVector().subtract(eyeLocation.toVector());
            double distanceSquared = toTarget.lengthSquared();
            if (distanceSquared > maxDistanceSquared || distanceSquared < 0.001D) {
                continue;
            }

            Vector horizontalToTarget = horizontalDirection(toTarget);
            if (facing.dot(horizontalToTarget) < frontDotThreshold) {
                continue;
            }

            candidates.add(new AreaCandidate(livingTarget, distanceSquared));
        }

        return candidates.stream()
            .sorted(Comparator.comparingDouble(candidate -> candidate.distanceSquared()))
            .filter(candidate -> hasClearPath(eyeLocation, candidate.target().getBoundingBox()))
            .limit(AREA_MAX_TARGETS)
            .map(candidate -> candidate.target())
            .toList();
    }

    private static boolean hasClearPath(Location origin, BoundingBox bounds) {
        World world = origin.getWorld();
        if (world == null) {
            return false;
        }
        Vector start = origin.toVector();
        Vector destination = new Vector(
                clamp(start.getX(), bounds.getMinX(), bounds.getMaxX()),
                clamp(start.getY(), bounds.getMinY(), bounds.getMaxY()),
                clamp(start.getZ(), bounds.getMinZ(), bounds.getMaxZ()));
        Vector ray = destination.clone().subtract(start);
        double distance = ray.length();
        if (distance < 1.0E-9D) {
            return true;
        }
        if (!canAccess(world, BoundingBox.of(start, destination))) {
            return false;
        }
        return world.rayTraceBlocks(origin, ray.multiply(1.0D / distance), distance,
                FluidCollisionMode.NEVER, true) == null;
    }

    private static boolean canAccess(World world, BoundingBox bounds) {
        int minX = ((int) Math.floor(bounds.getMinX())) >> 4;
        int minZ = ((int) Math.floor(bounds.getMinZ())) >> 4;
        int maxX = ((int) Math.floor(bounds.getMaxX())) >> 4;
        int maxZ = ((int) Math.floor(bounds.getMaxZ())) >> 4;
        if (!SchedulerCompat.isOwnedByCurrentRegion(world, minX, minZ, maxX, maxZ)) {
            return false;
        }
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                if (!world.isChunkLoaded(x, z)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private void applyAreaAttack(
            Player player,
            List<LivingEntity> targets,
            double damage,
            int stage,
            boolean playSwingEffects) {
        if (targets.isEmpty() && !playSwingEffects) {
            return;
        }

        double areaDamage = Math.max(0.0D, damage);
        double knockbackStrength = AREA_KNOCKBACK_BASE + AREA_KNOCKBACK_PER_STAGE * stage;

        cleavingPlayers.add(player.getUniqueId());
        try {
            for (LivingEntity target : targets) {
                if (!DamageFlow.damage(target, areaDamage, player).accepted()) {
                    continue;
                }
                applyKnockback(player, target, knockbackStrength);
                playTargetAreaEffects(target.getWorld(), target.getLocation().add(0.0D, 1.0D, 0.0D));
            }
        } finally {
            cleavingPlayers.remove(player.getUniqueId());
        }

        World world = player.getWorld();
        world.playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 0.75f, 0.85f + 0.08f * stage);
        world.spawnParticle(
                Particle.SWEEP_ATTACK,
                player.getEyeLocation().add(player.getEyeLocation().getDirection().normalize().multiply(1.5D)),
                1,
                0.25D,
                0.12D,
                0.25D,
                0.0D);
    }

    private void applyKnockback(Player player, LivingEntity target, double strength) {
        Vector push = target.getLocation().toVector().subtract(player.getLocation().toVector()).setY(0.0D);
        if (push.lengthSquared() < 0.001D) {
            push = horizontalDirection(player.getEyeLocation().getDirection());
        } else {
            push.normalize();
        }
        push.multiply(strength);

        Vector velocity = target.getVelocity().add(push);
        velocity.setY(Math.max(velocity.getY(), 0.12D));
        CombatEffects.knockback(player, target, velocity);
    }

    private void applyMicroDash(Player player, int currentStage) {
        if (currentStage < MICRO_DASH_MIN_STAGE || !plugin.getConfig().getBoolean(
                "mechanics.greatsword.micro_dash_enabled",
                GreatswordDefinition.DEFAULT_MICRO_DASH_ENABLED)) {
            return;
        }

        double strength = plugin.getConfig().getDouble(
                "mechanics.greatsword.micro_dash_strength",
                GreatswordDefinition.DEFAULT_MICRO_DASH_STRENGTH);
        strength = Math.max(GreatswordDefinition.MIN_MICRO_DASH_STRENGTH,
                Math.min(GreatswordDefinition.MAX_MICRO_DASH_STRENGTH, strength));
        if (strength <= 0.0D) {
            return;
        }

        Vector direction = horizontalDirection(player.getEyeLocation().getDirection());
        Vector velocity = player.getVelocity().add(direction.multiply(strength));
        player.setVelocity(velocity);
    }

    private void applyTemporaryProjectileKnockbackResistance(Player player) {
        AttributeInstance attribute = player.getAttribute(Attribute.KNOCKBACK_RESISTANCE);
        if (attribute == null) {
            return;
        }

        boolean modifierPresent = attribute.getModifiers().stream()
                .anyMatch(modifier -> projectileKnockbackResistanceKey.equals(modifier.getKey()));
        if (!modifierPresent) {
            attribute.addModifier(new AttributeModifier(
                    projectileKnockbackResistanceKey,
                    1.0D,
                    AttributeModifier.Operation.ADD_NUMBER,
                    EquipmentSlotGroup.ANY));
        }

        UUID playerId = player.getUniqueId();
        PlayerTask previousTask = projectileKnockbackTasks.remove(playerId);
        if (previousTask != null) {
            previousTask.cancel();
        }
        PlayerTask registration = new PlayerTask(generation);
        projectileKnockbackTasks.put(playerId, registration);
        registration.attach(SchedulerCompat.runLaterForPlayer(
                player,
                plugin,
                () -> {
                    if (running && generation == registration.generation
                            && projectileKnockbackTasks.remove(playerId, registration)) {
                        removeProjectileKnockbackResistance(player);
                    }
                },
                () -> projectileKnockbackTasks.remove(playerId, registration),
                GreatswordDefinition.PROJECTILE_KNOCKBACK_WINDOW_TICKS));
    }

    private void removeProjectileKnockbackResistance(Player player) {
        PlayerTask task = projectileKnockbackTasks.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
        }

        AttributeInstance attribute = player.getAttribute(Attribute.KNOCKBACK_RESISTANCE);
        if (attribute == null) {
            return;
        }
        for (AttributeModifier modifier : attribute.getModifiers()) {
            if (projectileKnockbackResistanceKey.equals(modifier.getKey())) {
                attribute.removeModifier(modifier);
            }
        }
    }

    private void playTargetAreaEffects(World world, Location location) {
        world.spawnParticle(Particle.SWEEP_ATTACK, location, 1, 0.08D, 0.08D, 0.08D, 0.0D);
        world.spawnParticle(Particle.CRIT, location, 4, 0.18D, 0.12D, 0.18D, 0.02D);
    }

    private boolean isDamageSourceInFront(Player player, Entity damager) {
        if (damager instanceof Projectile projectile) {
            return CombatUtils.isInFront(player, projectile.getLocation().toVector(), DEFLECT_FRONT_DOT_THRESHOLD);
        }
        return CombatUtils.isInFront(player, damager.getLocation().toVector(), DEFLECT_FRONT_DOT_THRESHOLD);
    }

    private void playDeflectEffects(Player player, int stage) {
        World world = player.getWorld();
        Location location = player.getLocation().add(0.0D, 1.0D, 0.0D);
        world.playSound(player.getLocation(), Sound.ITEM_SHIELD_BLOCK, 0.45f, 1.15f + 0.05f * stage);
        world.spawnParticle(
                Particle.CRIT,
                location,
                2 + stage,
                0.18D,
                0.20D,
                0.18D,
                0.01D);
    }

    private void applyReachModifier(Player player, double amount) {
        AttributeInstance attribute = player.getAttribute(Attribute.ENTITY_INTERACTION_RANGE);
        if (attribute == null) {
            return;
        }

        for (AttributeModifier mod : attribute.getModifiers()) {
            if (reachModifierKey.equals(mod.getKey())) {
                if (Double.compare(mod.getAmount(), amount) == 0) {
                    return;
                } else {
                    attribute.removeModifier(mod);
                }
            }
        }

        addReachModifier(attribute, new AttributeModifier(
                reachModifierKey,
                amount,
                AttributeModifier.Operation.ADD_NUMBER,
                EquipmentSlotGroup.ANY));
    }

    private void addReachModifier(AttributeInstance attribute, AttributeModifier modifier) {
        try {
            Method method = attribute.getClass().getMethod("addTransientModifier", AttributeModifier.class);
            method.invoke(attribute, modifier);
        } catch (ReflectiveOperationException | SecurityException e) {
            if (!transientModifierLogged) {
                plugin.getLogger().log(Level.WARNING,
                        "Failed to use addTransientModifier for Greatsword reach (likely not on Paper). Falling back to standard addModifier. This warning is printed only once.",
                        e);
                transientModifierLogged = true;
            }
            attribute.addModifier(modifier);
        }
    }

    private void removeReachModifier(Player player) {
        AttributeInstance attribute = player.getAttribute(Attribute.ENTITY_INTERACTION_RANGE);
        if (attribute == null) {
            return;
        }
        removeReachModifier(attribute);
    }

    private void removeReachModifier(AttributeInstance attribute) {
        List<AttributeModifier> modifiers = new ArrayList<>(attribute.getModifiers());
        for (AttributeModifier modifier : modifiers) {
            if (reachModifierKey.equals(modifier.getKey())) {
                attribute.removeModifier(modifier);
            }
        }
    }

    private void resetCombo(Player player) {
        UUID playerId = player.getUniqueId();
        cancelStatusTask(playerId);
        comboStates.remove(playerId);
        pendingSwings.remove(playerId);
        momentumCueTicks.remove(playerId);
        clearMomentumActionBar(player);
    }

    private void breakCombo(Player player) {
        boolean hadCombo = currentStage(player.getUniqueId()) > 0;
        resetCombo(player);
        if (hadCombo) {
            applyComboBreakFatigue(player);
        }
    }

    private void applyComboBreakFatigue(Player player) {
        PotionEffect penalty = new PotionEffect(
                PotionEffectType.MINING_FATIGUE,
                COMBO_BREAK_FATIGUE_DURATION_TICKS,
                COMBO_BREAK_FATIGUE_AMPLIFIER,
                true,
                false,
                true);
        PotionEffect current = player.getPotionEffect(PotionEffectType.MINING_FATIGUE);
        if (current != null
                && current.getAmplifier() >= penalty.getAmplifier()
                && current.getDuration() >= penalty.getDuration()) {
            return;
        }
        player.addPotionEffect(penalty);
    }

    private void clearPlayerState(Player player) {
        UUID playerId = player.getUniqueId();
        cancelStatusTask(playerId);
        Object owner = equipmentOwners.get(playerId);
        if (owner == null || owner == equipmentOwner) {
            removeProjectileKnockbackResistance(player);
            clearMomentumActionBar(player);
            removeReachModifier(player);
            equipmentOwners.remove(playerId, equipmentOwner);
        } else {
            PlayerTask projectileTask = projectileKnockbackTasks.remove(playerId);
            if (projectileTask != null) {
                projectileTask.cancel();
            }
        }
        forgetPlayerState(playerId);
    }

    private void forgetPlayerState(UUID playerId) {
        comboStates.remove(playerId);
        pendingSwings.remove(playerId);
        resolvedHitTicks.remove(playerId);
        nonCombatInteractionTicks.remove(playerId);
        lastSwingTicks.remove(playerId);
        digStates.remove(playerId);
        momentumCueTicks.remove(playerId);
        momentumBarShown.remove(playerId);
    }

    private long currentTick(Player player) {
        return player.getWorld().getGameTime();
    }

    private Vector horizontalDirection(Vector direction) {
        Vector horizontal = direction.clone().setY(0.0D);
        if (horizontal.lengthSquared() < 0.001D) {
            return new Vector(0.0D, 0.0D, 1.0D);
        }
        return horizontal.normalize();
    }

    private void showMomentumActionBar(Player player, ComboState state, long currentTick) {
        String bar = settings.momentumMode() == GreatswordMomentumMode.CONTINUOUS
                ? buildContinuousBar(state, currentTick)
                : buildWindowBar(state, currentTick);
        String message = lang.text("messages.greatsword.momentum")
                .replace("{bar}", bar)
                .replace("{stage}", String.valueOf(state.stage()))
                .replace("{max_stage}", String.valueOf(COMBO_STAGE_MAX));
        momentumBarShown.add(player.getUniqueId());
        ActionBarHelper.showActionBar(player, message);
    }

    private void playMomentumCue(Player player, ComboState state, long currentTick) {
        if (currentTick - state.lastSuccessTick() != state.cueDelayTicks()
                || !plugin.getConfig().getBoolean(GreatswordDefinition.MOMENTUM_CUE_ENABLED_PATH,
                        GreatswordDefinition.DEFAULT_MOMENTUM_CUE_ENABLED)) {
            return;
        }

        UUID playerId = player.getUniqueId();
        Long playedForTick = momentumCueTicks.get(playerId);
        if (playedForTick != null && playedForTick == state.lastSuccessTick()) {
            return;
        }

        momentumCueTicks.put(playerId, state.lastSuccessTick());
        @NonNull Sound momentumCueSound = Objects.requireNonNull(Sound.BLOCK_NOTE_BLOCK_PLING);
        player.playSound(player.getLocation(), momentumCueSound, MOMENTUM_CUE_VOLUME, MOMENTUM_CUE_PITCH);
    }

    private void clearMomentumActionBar(Player player) {
        if (momentumBarShown.remove(player.getUniqueId())) {
            ActionBarHelper.showActionBar(player, "");
        }
    }

    private String buildWindowBar(ComboState state, long currentTick) {
        long ready = state.readyDelayTicks();
        long cycle = ready + MOMENTUM_WINDOW_TICKS + MOMENTUM_BAR_TAIL_TICKS;
        long elapsed = Math.max(0L, Math.min(cycle, currentTick - state.lastSuccessTick()));
        int pointerIndex = barIndex(elapsed, cycle);
        int targetIndex = barIndex(ready, cycle);
        int innerStartIndex = barIndex(ready + MOMENTUM_INNER_START_OFFSET, cycle);
        int innerEndIndex = barIndex(ready + MOMENTUM_INNER_END_OFFSET, cycle);
        int graceStartIndex = barIndex(ready, cycle);
        int graceEndIndex = barIndex(ready + MOMENTUM_WINDOW_TICKS, cycle);

        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < MOMENTUM_BAR_SEGMENTS; i++) {
            String zoneColor = windowZoneColor(i, innerStartIndex, innerEndIndex, graceStartIndex, graceEndIndex);
            char marker = windowMarker(i, pointerIndex, targetIndex);
            if (i == pointerIndex) {
                bar.append("&f").append(marker);
            } else {
                bar.append(zoneColor).append(marker);
            }
        }
        return bar.toString();
    }

    /** Fills while the next swing charges, then empties as the idle limit approaches. */
    private String buildContinuousBar(ComboState state, long currentTick) {
        long ready = state.readyDelayTicks();
        long elapsed = Math.max(0L, currentTick - state.lastSuccessTick());
        int filled;
        String fillColor;
        if (elapsed < ready) {
            filled = (int) Math.floor((double) elapsed / ready * MOMENTUM_BAR_SEGMENTS);
            fillColor = "&e";
        } else {
            long span = Math.max(1L, settings.momentumIdleTicks() - ready);
            long remaining = Math.max(0L, settings.momentumIdleTicks() - elapsed);
            filled = (int) Math.ceil((double) remaining / span * MOMENTUM_BAR_SEGMENTS);
            fillColor = "&a";
        }
        filled = Math.max(0, Math.min(MOMENTUM_BAR_SEGMENTS, filled));
        return fillColor + "|".repeat(filled) + "&7" + "-".repeat(MOMENTUM_BAR_SEGMENTS - filled);
    }

    private String windowZoneColor(
            int index,
            int innerStartIndex,
            int innerEndIndex,
            int graceStartIndex,
            int graceEndIndex) {
        if (index >= innerStartIndex && index <= innerEndIndex) {
            return "&a";
        }
        if (index >= graceStartIndex && index <= graceEndIndex) {
            return "&e";
        }
        return "&7";
    }

    private char windowMarker(int index, int pointerIndex, int targetIndex) {
        if (index == pointerIndex && index == targetIndex) {
            return '*';
        }
        if (index == pointerIndex) {
            return '|';
        }
        if (index == targetIndex) {
            return 'X';
        }
        return '-';
    }

    private int barIndex(long tick, long cycleTicks) {
        int maxIndex = MOMENTUM_BAR_SEGMENTS - 1;
        int index = (int) Math.round((double) tick / Math.max(1L, cycleTicks) * maxIndex);
        return Math.max(0, Math.min(maxIndex, index));
    }

    private static final class PlayerTask {
        private final long generation;
        private ScheduledTaskCompat task;
        private GreatswordTier tier;
        private boolean cancelled;

        private PlayerTask(long generation) {
            this.generation = generation;
        }

        private synchronized void attach(ScheduledTaskCompat task) {
            if (cancelled) {
                task.cancel();
            } else {
                this.task = task;
            }
        }

        private synchronized void cancel() {
            cancelled = true;
            if (task != null) {
                task.cancel();
            }
        }
    }

    private record ComboState(int stage, long lastSuccessTick, long readyDelayTicks, long cueDelayTicks) {
    }

    /** {@code clientMissDelay}: the swing hit nothing, so the client cannot swing again for its miss time. */
    private record PendingSwing(long tick, TimingResult timingResult, boolean clientMissDelay) {
    }

    private record DigState(long startTick, long lastSwingTick) {
        private static final long NO_SWING = Long.MIN_VALUE;
    }

    private enum SwingSource {
        CLICK,
        BLOCK_CLICK,
        DIG_CONTINUATION
    }

    private enum TimingResult {
        OPENER(true),
        INNER_SUCCESS(true),
        GRACE_SUCCESS(true),
        CONTINUED(true),
        EARLY(false),
        LATE(false);

        private final boolean canContinueCombo;

        TimingResult(boolean canContinueCombo) {
            this.canContinueCombo = canContinueCombo;
        }

        private boolean canContinueCombo() {
            return canContinueCombo;
        }
    }

    private record AreaCandidate(LivingEntity target, double distanceSquared) {
    }

    private GreatswordTier getEnabledTier(ItemStack item) {
        String itemId = identification.getItemId(item);
        return availability.isEnabled(itemId) ? GreatswordTier.fromItemId(itemId) : null;
    }
}
