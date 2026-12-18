package pepin.pepeforge.weapons.crescentkhopesh;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.util.aura.AuraManager;
import pepin.pepeforge.util.combat.CombatUtils;
import pepin.pepeforge.util.combat.DamageFlow;
import pepin.pepeforge.util.combat.TemporaryShieldManager;
import pepin.pepeforge.util.scheduler.SchedulerCompat;
import pepin.pepeforge.weapons.crescent.CrescentMoonPower;

public final class CrescentKhopeshListener implements Listener {
    private final JavaPlugin plugin;
    private final ItemIdentificationService identification;
    private final ItemAvailabilityService availability;
    private final TemporaryShieldManager shield;
    private final AuraManager auraManager;
    private final CrescentKhopeshSettings settings;
    private final Map<UUID, Integer> hits = new ConcurrentHashMap<>();
    private final Map<UUID, Object> activations = new ConcurrentHashMap<>();
    private final Map<UUID, MoonSweepAuraEffect> sweeps = new ConcurrentHashMap<>();
    private final Set<MoonWave> waves = ConcurrentHashMap.newKeySet();
    // Activation, clear and accepted hits run on the player's thread; only stop() comes from another thread. No
    // lock is held across spawning, scans or damage events: activation publishes its wave or sweep first and then
    // re-checks the activation, while stop() clears running before collecting, so one of them always cleans up.
    private volatile boolean running = true;

    public CrescentKhopeshListener(JavaPlugin plugin, ItemIdentificationService identification,
            ItemAvailabilityService availability, TemporaryShieldManager shield,
            AuraManager auraManager, CrescentKhopeshSettings settings) {
        this.plugin = plugin;
        this.identification = identification;
        this.availability = availability;
        this.shield = shield;
        this.auraManager = auraManager;
        this.settings = settings;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPrimaryDamage(EntityDamageByEntityEvent event) {
        if (!running || event.isCancelled() || DamageFlow.isSecondaryDamage(event)
                || !(event.getDamager() instanceof Player player)
                || !(event.getEntity() instanceof LivingEntity target) || target == player
                || !SchedulerCompat.isOwnedByCurrentRegion(player)
                || !SchedulerCompat.isOwnedByCurrentRegion(target)
                || !isCrescentKhopesh(player.getInventory().getItemInMainHand())) {
            return;
        }
        event.setDamage(Math.max(0.0D, event.getDamage() + CrescentMoonPower.getDamageModifier(player)));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!running || event.isCancelled() || DamageFlow.isSecondaryDamage(event)
                || event.getCause() != DamageCause.ENTITY_ATTACK
                || !(event.getDamager() instanceof Player player)
                || !(event.getEntity() instanceof LivingEntity target) || target == player
                || !CombatUtils.isProgressionTarget(target)
                || !SchedulerCompat.isOwnedByCurrentRegion(player)
                || !SchedulerCompat.isOwnedByCurrentRegion(target)
                || !isCrescentKhopesh(player.getInventory().getItemInMainHand())) {
            return;
        }
        int required = settings.hitsRequired();
        UUID playerId = player.getUniqueId();
        int count = hits.merge(playerId, 1, Integer::sum);
        if (count >= required) {
            hits.remove(playerId);
            activate(player, target.getUniqueId());
        }
    }

    void activate(Player player, UUID excludedTarget) {
        if (!running) {
            return;
        }
        double shieldGain = CrescentKhopeshDefinition.SHIELD_ABSORPTION_PER_HIT;
        double shieldLimit = settings.shieldLimit();
        UUID playerId = player.getUniqueId();
        Object activation = activations.computeIfAbsent(playerId, ignored -> new Object());
        Location activationLocation = player.getLocation().clone();
        Runnable acceptedHit = () -> {
            if (isCurrent(playerId, activation)) {
                shield.grant(player, CrescentKhopeshDefinition.SHIELD_SOURCE_ID, shieldGain, shieldLimit,
                        CrescentKhopeshDefinition.SHIELD_DURATION_TICKS);
            }
        };
        // The accepted triggering hit counts once, without additional damage to its target.
        shield.grant(player, CrescentKhopeshDefinition.SHIELD_SOURCE_ID, shieldGain, shieldLimit,
                CrescentKhopeshDefinition.SHIELD_DURATION_TICKS);
        player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_RESONATE, 1.3F, 1.35F);
        double damage = CrescentKhopeshDefinition.BASE_ATTACK_DAMAGE
                * CrescentKhopeshDefinition.WAVE_DAMAGE_MULTIPLIER;
        if (settings.mode() == MoonstrikeMode.SWEEP) {
            double width = settings.sweepWidth();
            double range = settings.sweepRange();
            MoonSweepAuraEffect effect = sweeps.get(playerId);
            if (effect == null || effect.isExpired()) {
                effect = new MoonSweepAuraEffect(plugin);
                sweeps.put(playerId, effect);
            }
            effect.addSweep(player, activationLocation, width, range);
            if (!isCurrent(playerId, activation)) {
                effect.stop();
                return;
            }
            auraManager.addOrExtendActiveAura(player, effect, 10);
            if (!isCurrent(playerId, activation)) {
                auraManager.removeActiveAura(player, MoonSweepAuraEffect.class);
                effect.stop();
                return;
            }
            new MoonSweep(player, activationLocation, excludedTarget, damage, width, range, acceptedHit,
                    () -> isCurrent(playerId, activation)).strike();
            return;
        }
        MoonWave wave = new MoonWave(plugin, player, excludedTarget,
                damage,
                settings.waveRange(),
                settings.waveWidth(),
                settings.waveSpeed(),
                acceptedHit, waves::remove);
        waves.add(wave);
        if (!isCurrent(playerId, activation)) {
            waves.remove(wave);
            wave.stop();
            return;
        }
        wave.start();
    }

    private boolean isCurrent(UUID playerId, Object activation) {
        return running && activations.get(playerId) == activation;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        clear(event.getPlayer());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        clear(event.getEntity());
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        clear(event.getPlayer());
    }

    private void clear(Player player) {
        UUID playerId = player.getUniqueId();
        activations.remove(playerId);
        hits.remove(playerId);
        waves.stream().filter(wave -> wave.ownerId().equals(playerId)).forEach(MoonWave::stop);
        auraManager.removeActiveAura(player, MoonSweepAuraEffect.class);
        MoonSweepAuraEffect effect = sweeps.remove(playerId);
        if (effect != null) {
            effect.stop();
        }
        shield.clearSource(player, CrescentKhopeshDefinition.SHIELD_SOURCE_ID);
    }

    private boolean isCrescentKhopesh(org.bukkit.inventory.ItemStack item) {
        return availability.isEnabled(CrescentKhopeshDefinition.ITEM_ID)
                && identification.matches(item, CrescentKhopeshDefinition.ITEM_ID);
    }

    public void stop() {
        // Cleared before collecting; see the note on running.
        running = false;
        waves.forEach(MoonWave::stop);
        waves.clear();
        sweeps.forEach((playerId, effect) -> {
            auraManager.removeActiveAura(playerId, MoonSweepAuraEffect.class);
            effect.stop();
        });
        sweeps.clear();
        activations.clear();
        hits.clear();
    }
}
