package pepin.pepeforge.weapons.greatsword;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.Server;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.FluidCollisionMode;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.LivingEntity;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockDamageAbortEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerAnimationType;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockbukkit.mockbukkit.MockBukkit;
import pepin.pepeforge.config.setting.ConfigSpec;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.util.combat.DamageFlow;
import pepin.pepeforge.util.scheduler.ScheduledTaskCompat;
import pepin.pepeforge.util.scheduler.SchedulerCompat;
import pepin.pepeforge.util.ui.ActionBarHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class GreatswordStatusTest {

    @BeforeAll
    static void initializeServer() {
        MockBukkit.mock();
    }

    @AfterAll
    static void releaseServer() {
        MockBukkit.unmock();
    }

    @Test
    void idleEquipmentDoesNotStartATimer() {
        try (Fixture fixture = new Fixture()) {
            fixture.listener.refreshEquipment(fixture.player, true);
            fixture.listener.refreshEquipment(fixture.player, false);

            assertTrue(fixture.tasks.isEmpty());
            fixture.scheduler.verify(() -> SchedulerCompat.runTimer(any(), any(), anyLong(), anyLong()), never());
        }
    }

    @Test
    void equipmentRefreshKeepsExistingReachAndRemovesOnlyItsOwnModifierOnUnequip() {
        try (Fixture fixture = new Fixture()) {
            AttributeInstance reach = mock(AttributeInstance.class);
            AttributeModifier own = mock(AttributeModifier.class);
            AttributeModifier foreign = mock(AttributeModifier.class);
            when(own.getKey()).thenReturn(new NamespacedKey("pepeforge", "greatsword_reach_bonus"));
            when(own.getAmount()).thenReturn(GreatswordListener.FIXED_REACH_BONUS);
            when(foreign.getKey()).thenReturn(new NamespacedKey("other", "reach"));
            when(reach.getModifiers()).thenReturn(Set.of(own, foreign));
            when(fixture.player.getAttribute(Attribute.ENTITY_INTERACTION_RANGE)).thenReturn(reach);

            fixture.listener.refreshEquipment(fixture.player, true);
            verify(reach, never()).removeModifier(any(AttributeModifier.class));
            assertTrue(fixture.tasks.isEmpty());

            when(fixture.inventory.getItemInMainHand()).thenReturn(null);
            fixture.listener.refreshEquipment(fixture.player, true);
            verify(reach).removeModifier(own);
            verify(reach, never()).removeModifier(foreign);
        }
    }

    @Test
    void swingResolvesAfterGraceAndRhythmExpiresAtItsOriginalTick() {
        try (Fixture fixture = new Fixture()) {
            when(fixture.player.getGameMode()).thenReturn(GameMode.CREATIVE);
            fixture.swing();
            assertEquals(1, fixture.tasks.size());
            Task task = fixture.tasks.getFirst();
            assertEquals(1L, task.delay);
            assertEquals(1L, task.period);
            clearInvocations(fixture.inventory);

            fixture.tick(1);
            verify(fixture.world, never()).playSound(any(Location.class), eq(Sound.ENTITY_PLAYER_ATTACK_SWEEP), anyFloat(), anyFloat());
            fixture.tick(2);
            verify(fixture.world).playSound(any(Location.class), eq(Sound.ENTITY_PLAYER_ATTACK_SWEEP), anyFloat(), anyFloat());
            // The Greatsword charges in 13 ticks and plays the window cue four ticks later.
            for (long tick = 3; tick < 17; tick++) {
                fixture.tick(tick);
            }
            verify(fixture.player, never()).playSound(any(Location.class), eq(Sound.BLOCK_NOTE_BLOCK_PLING), anyFloat(), anyFloat());
            fixture.tick(17);
            fixture.tick(17);
            verify(fixture.player).playSound(any(Location.class), eq(Sound.BLOCK_NOTE_BLOCK_PLING), anyFloat(), anyFloat());
            fixture.tick(24);
            assertFalse(task.cancelled);
            fixture.tick(25);
            assertTrue(task.cancelled);
            ArgumentCaptor<PotionEffect> penalty = ArgumentCaptor.forClass(PotionEffect.class);
            verify(fixture.player).addPotionEffect(penalty.capture());
            assertEquals(PotionEffectType.MINING_FATIGUE, penalty.getValue().getType());
            assertEquals(40, penalty.getValue().getDuration());
            verifyNoInteractions(fixture.inventory);
            fixture.actionBars.verify(() -> ActionBarHelper.showActionBar(fixture.player, ""));
        }
    }

    @Test
    void invalidEquipmentCancelsActiveWorkAndWarnsOnceUntilItChanges() {
        try (Fixture fixture = new Fixture()) {
            fixture.swing();
            Task task = fixture.tasks.getFirst();
            ItemStack shield = mock(ItemStack.class);
            when(shield.getType()).thenReturn(Material.SHIELD);
            when(fixture.inventory.getItemInOffHand()).thenReturn(shield);

            fixture.listener.refreshEquipment(fixture.player, false);
            fixture.listener.refreshEquipment(fixture.player, true);
            fixture.listener.refreshEquipment(fixture.player, true);
            fixture.swing();
            fixture.tick(2);

            assertTrue(task.cancelled);
            assertEquals(1, fixture.tasks.size());
            fixture.actionBars.verify(() -> ActionBarHelper.showActionBar(fixture.player, "offhand"), times(1));
            verify(fixture.world, never()).playSound(any(Location.class), eq(Sound.ENTITY_PLAYER_ATTACK_SWEEP), anyFloat(), anyFloat());

            when(fixture.inventory.getItemInOffHand()).thenReturn(null);
            fixture.listener.refreshEquipment(fixture.player, true);
            when(fixture.inventory.getItemInOffHand()).thenReturn(shield);
            fixture.listener.refreshEquipment(fixture.player, true);
            fixture.actionBars.verify(() -> ActionBarHelper.showActionBar(fixture.player, "offhand"), times(2));
        }
    }

    @Test
    void quittingAndStoppingFenceCancelledCallbacksAcrossNewSessions() {
        try (Fixture fixture = new Fixture()) {
            fixture.swing();
            Task oldSession = fixture.tasks.getFirst();
            fixture.listener.onQuit(new PlayerQuitEvent(fixture.player, ""));
            fixture.swing();
            Task currentSession = fixture.tasks.get(1);
            oldSession.callback.run();
            oldSession.retired.run();
            assertTrue(oldSession.cancelled);
            assertFalse(currentSession.cancelled);

            fixture.listener.stop();
            fixture.listener.start();
            fixture.swing();
            Task restarted = fixture.tasks.get(2);
            currentSession.callback.run();
            currentSession.retired.run();
            assertTrue(currentSession.cancelled);
            assertFalse(restarted.cancelled);
            fixture.tick(2);
            verify(fixture.world).playSound(any(Location.class), eq(Sound.ENTITY_PLAYER_ATTACK_SWEEP), anyFloat(), anyFloat());
        }
    }

    @Test
    void retirementDropsBookkeepingWithoutAccessingPlayerState() {
        try (Fixture fixture = new Fixture()) {
            fixture.swing();
            Task task = fixture.tasks.getFirst();
            clearInvocations(fixture.player, fixture.inventory, fixture.world);

            task.retired.run();
            task.callback.run();

            verifyNoInteractions(fixture.player, fixture.inventory, fixture.world);
            fixture.swing();
            assertEquals(2, fixture.tasks.size());
            fixture.tick(2);
            verify(fixture.world).playSound(any(Location.class), eq(Sound.ENTITY_PLAYER_ATTACK_SWEEP), anyFloat(), anyFloat());
        }
    }

    @Test
    void queuedCleanupFromPreviousListenerPreservesNewListenersModifiersAndActionBar() {
        try (Fixture fixture = new Fixture()) {
            AttributeInstance reach = mock(AttributeInstance.class);
            AttributeInstance knockback = mock(AttributeInstance.class);
            AttributeModifier reachModifier = mock(AttributeModifier.class);
            AttributeModifier knockbackModifier = mock(AttributeModifier.class);
            when(reachModifier.getKey()).thenReturn(new NamespacedKey("pepeforge", "greatsword_reach_bonus"));
            when(reachModifier.getAmount()).thenReturn(GreatswordListener.FIXED_REACH_BONUS);
            when(knockbackModifier.getKey()).thenReturn(new NamespacedKey("pepeforge", "greatsword_projectile_knockback"));
            when(reach.getModifiers()).thenReturn(Set.of(reachModifier));
            when(knockback.getModifiers()).thenReturn(Set.of(knockbackModifier));
            when(fixture.player.getAttribute(Attribute.ENTITY_INTERACTION_RANGE)).thenReturn(reach);
            when(fixture.player.getAttribute(Attribute.KNOCKBACK_RESISTANCE)).thenReturn(knockback);
            fixture.swing();
            fixture.tick(2);
            List<Runnable> cleanups = new ArrayList<>();
            fixture.scheduler.when(() -> SchedulerCompat.isOwnedByCurrentRegion(fixture.player)).thenReturn(false);
            fixture.scheduler.when(() -> SchedulerCompat.runForPlayer(eq(fixture.player), eq(fixture.plugin),
                    any(Runnable.class), any(Runnable.class))).thenAnswer(invocation -> {
                        cleanups.add(invocation.getArgument(2));
                        return null;
                    });
            fixture.listener.stop();
            assertEquals(1, cleanups.size());

            GreatswordListener replacement = new GreatswordListener(fixture.plugin, fixture.items,
                    fixture.availability, fixture.lang, GreatswordSettings.DEFAULTS);
            replacement.start();
            replacement.refreshEquipment(fixture.player, false);
            fixture.actionBars.clearInvocations();
            clearInvocations(reach, knockback);
            cleanups.getFirst().run();

            verifyNoInteractions(reach, knockback);
            fixture.actionBars.verify(() -> ActionBarHelper.showActionBar(fixture.player, ""), never());
            fixture.scheduler.when(() -> SchedulerCompat.isOwnedByCurrentRegion(fixture.player)).thenReturn(true);
            replacement.stop();
        }
    }

    @Test
    void cleanupWithoutAnOwnerStillRemovesLegacyModifiers() {
        try (Fixture fixture = new Fixture()) {
            AttributeInstance reach = mock(AttributeInstance.class);
            AttributeModifier legacy = mock(AttributeModifier.class);
            when(legacy.getKey()).thenReturn(new NamespacedKey("pepeforge", "greatsword_reach_bonus"));
            when(reach.getModifiers()).thenReturn(Set.of(legacy));
            when(fixture.player.getAttribute(Attribute.ENTITY_INTERACTION_RANGE)).thenReturn(reach);

            fixture.listener.clearAllPlayerState();

            verify(reach).removeModifier(legacy);
        }
    }

    @Test
    void lifecycleRetirementUsesCapturedIdentityWithoutEntityAccess() {
        try (Fixture fixture = new Fixture()) {
            fixture.swing();
            List<Runnable> retirements = new ArrayList<>();
            fixture.scheduler.when(() -> SchedulerCompat.isOwnedByCurrentRegion(fixture.player)).thenReturn(false);
            fixture.scheduler.when(() -> SchedulerCompat.runForPlayer(eq(fixture.player), eq(fixture.plugin),
                    any(Runnable.class), any(Runnable.class))).thenAnswer(invocation -> {
                        retirements.add(invocation.getArgument(3));
                        return null;
                    });
            fixture.listener.stop();
            clearInvocations(fixture.player);

            retirements.getFirst().run();

            verifyNoInteractions(fixture.player);
        }
    }

    @Test
    void unchargedOpenerNeitherCleavesNorStartsMomentum() {
        try (Fixture fixture = new Fixture()) {
            when(fixture.player.getAttackCooldown()).thenReturn(0.5F);
            fixture.swing();

            assertTrue(fixture.tasks.isEmpty());
            verify(fixture.player, never()).addPotionEffect(any(PotionEffect.class));
        }
    }

    @Test
    void worldChangeForgetsSwingTicksFromTheOtherWorldsClock() {
        try (Fixture fixture = new Fixture()) {
            fixture.swingAt(10_000);
            fixture.tick(10_002);
            verify(fixture.world).playSound(any(Location.class), eq(Sound.ENTITY_PLAYER_ATTACK_SWEEP), anyFloat(), anyFloat());

            fixture.listener.onWorldChange(new PlayerChangedWorldEvent(fixture.player, mock(World.class)));
            fixture.swingAt(100);
            fixture.tick(102);

            verify(fixture.world, times(2)).playSound(any(Location.class), eq(Sound.ENTITY_PLAYER_ATTACK_SWEEP),
                    anyFloat(), anyFloat());
        }
    }

    @Test
    void airSwingSpamIsBoundedByTrackedRecoveryAndBreaksMomentum() {
        try (Fixture fixture = new Fixture()) {
            fixture.swingAt(0);
            fixture.tick(2);
            Task task = fixture.tasks.getFirst();

            // The native charge still reports 1.0, but only 2 ticks passed since the previous swing.
            fixture.swingAt(2);
            fixture.tick(4);

            assertTrue(task.cancelled);
            verify(fixture.world, times(1)).playSound(any(Location.class), eq(Sound.ENTITY_PLAYER_ATTACK_SWEEP),
                    anyFloat(), anyFloat());
            ArgumentCaptor<PotionEffect> penalty = ArgumentCaptor.forClass(PotionEffect.class);
            verify(fixture.player).addPotionEffect(penalty.capture());
            assertEquals(PotionEffectType.MINING_FATIGUE, penalty.getValue().getType());
        }
    }

    @Test
    void rapidAirSwingsAtStageThreeBreakMomentumWithoutAnotherDashOrCleave() {
        for (GreatswordMomentumMode mode : GreatswordMomentumMode.values()) {
            try (Fixture fixture = new Fixture(new GreatswordSettings(mode, 20))) {
                when(fixture.player.getGameMode()).thenReturn(GameMode.SURVIVAL);
                AttributeInstance boosted = mock(AttributeInstance.class);
                when(boosted.getValue()).thenReturn(3.5D);
                when(fixture.player.getAttribute(Attribute.ATTACK_SPEED)).thenReturn(boosted);
                for (long tick : List.of(0L, 13L, 26L, 36L, 46L, 56L)) {
                    fixture.swingAt(tick);
                    fixture.tick(tick + 2);
                }
                verify(fixture.player).setVelocity(any(Vector.class));
                verify(fixture.world, times(3)).playSound(any(Location.class), eq(Sound.ENTITY_PLAYER_ATTACK_SWEEP),
                        anyFloat(), anyFloat());
                verify(fixture.player).addPotionEffect(any(PotionEffect.class));
            }
        }
    }

    @Test
    void directHitsNeedThirteenTicksAndNativeSweepsDoNotCountAsAnotherSwing() {
        try (Fixture fixture = new Fixture()) {
            EntityDamageByEntityEvent hit = mock(EntityDamageByEntityEvent.class);
            when(hit.getDamager()).thenReturn(fixture.player);
            when(hit.getEntity()).thenReturn(mock(LivingEntity.class));
            for (long tick : List.of(0L, 13L, 26L, 38L)) {
                fixture.time.set(tick);
                when(hit.getCause()).thenReturn(DamageCause.ENTITY_ATTACK);
                fixture.listener.onDamage(hit);
                when(hit.getCause()).thenReturn(DamageCause.ENTITY_SWEEP_ATTACK);
                fixture.listener.onDamage(hit);
            }
            verify(fixture.player).setVelocity(any(Vector.class));
            verify(fixture.player).addPotionEffect(any(PotionEffect.class));
        }
    }

    @Test
    void shortestContinuousLimitStillAllowsASwingOnTheCue() {
        try (Fixture fixture = new Fixture(new GreatswordSettings(GreatswordMomentumMode.CONTINUOUS, 15))) {
            fixture.swingAt(0);
            fixture.tick(2);
            fixture.tick(13);
            verify(fixture.player).playSound(any(Location.class), eq(Sound.BLOCK_NOTE_BLOCK_PLING), anyFloat(), anyFloat());
            fixture.swingAt(15);
            fixture.tick(17);
            verify(fixture.player, never()).addPotionEffect(any(PotionEffect.class));
            verify(fixture.world, times(2)).playSound(any(Location.class), eq(Sound.ENTITY_PLAYER_ATTACK_SWEEP),
                    anyFloat(), anyFloat());
        }
    }

    @Test
    void disabledCueStaysSilentButMomentumContinues() {
        try (Fixture fixture = new Fixture()) {
            fixture.config.set(ConfigSpec.Greatsword.MOMENTUM_CUE_ENABLED.path(), false);
            fixture.swingAt(0);
            for (long tick = 1; tick <= 12; tick++) {
                fixture.tick(tick);
            }
            fixture.swingAt(13);
            fixture.tick(15);

            verify(fixture.player, never()).playSound(any(Location.class), eq(Sound.BLOCK_NOTE_BLOCK_PLING),
                    anyFloat(), anyFloat());
            verify(fixture.world, times(2)).playSound(any(Location.class), eq(Sound.ENTITY_PLAYER_ATTACK_SWEEP),
                    anyFloat(), anyFloat());
        }
    }

    @Test
    void blockClickCountsOnceAndHeldButtonSwingsAreIgnored() {
        try (Fixture fixture = new Fixture()) {
            when(fixture.player.getGameMode()).thenReturn(GameMode.SURVIVAL);
            Block block = mock(Block.class);
            fixture.time.set(0);
            fixture.listener.onBlockDamage(new BlockDamageEvent(fixture.player, block, fixture.weapon, false));
            fixture.swingAt(0);
            // A held button repeats the swing every tick while the block is dug.
            fixture.swingAt(1);
            fixture.tick(1);
            fixture.swingAt(2);
            fixture.tick(2);
            // Network jitter can delay a held-button swing by a few ticks.
            fixture.swingAt(5);
            fixture.tick(5);
            fixture.listener.onBlockDamageAbort(new BlockDamageAbortEvent(fixture.player, block, fixture.weapon));
            fixture.tick(6);
            fixture.tick(7);

            fixture.time.set(13);
            fixture.listener.onBlockDamage(new BlockDamageEvent(fixture.player, block, fixture.weapon, false));
            fixture.swingAt(13);
            fixture.swingAt(14);
            fixture.tick(15);

            verify(fixture.world, times(2)).playSound(any(Location.class), eq(Sound.ENTITY_PLAYER_ATTACK_SWEEP),
                    anyFloat(), anyFloat());
            verify(fixture.player, never()).addPotionEffect(any(PotionEffect.class));
        }
    }

    @Test
    void windowModeExpiresAfterTheWindowButContinuousModeWaitsForTheIdleLimit() {
        try (Fixture window = new Fixture()) {
            window.swingAt(0);
            window.tick(2);
            // The window closes after 13 + 11 ticks.
            window.swingAt(25);
            window.tick(27);
            verify(window.world, times(1)).playSound(any(Location.class), eq(Sound.ENTITY_PLAYER_ATTACK_SWEEP),
                    anyFloat(), anyFloat());
            verify(window.player).addPotionEffect(any(PotionEffect.class));
        }
        try (Fixture continuous = new Fixture(new GreatswordSettings(GreatswordMomentumMode.CONTINUOUS, 20))) {
            continuous.swingAt(0);
            continuous.tick(2);
            Task task = continuous.tasks.getFirst();
            continuous.swingAt(17);
            continuous.tick(19);
            verify(continuous.world, times(2)).playSound(any(Location.class),
                    eq(Sound.ENTITY_PLAYER_ATTACK_SWEEP), anyFloat(), anyFloat());
            continuous.tick(37);
            assertFalse(task.cancelled);
            continuous.tick(38);
            assertTrue(task.cancelled);
            verify(continuous.player).addPotionEffect(any(PotionEffect.class));
        }
    }

    @Test
    void microDashStartsAtSecondMomentumStageOnAirSwings() {
        try (Fixture fixture = new Fixture()) {
            fixture.swingAt(0);
            fixture.tick(2);
            fixture.swingAt(13);
            fixture.tick(15);
            verify(fixture.player, never()).setVelocity(any(Vector.class));

            fixture.swingAt(26);
            fixture.tick(28);
            verify(fixture.player).setVelocity(any(Vector.class));
        }
    }

    @Test
    void airCleaveSkipsTargetsBehindBlocksAndKeepsInvulnerability() {
        try (Fixture fixture = new Fixture(); MockedStatic<DamageFlow> damage = mockStatic(DamageFlow.class)) {
            LivingEntity target = fixture.targetAhead();
            damage.when(() -> DamageFlow.damage(eq(target), anyDouble(), eq(fixture.player)))
                    .thenReturn(new DamageFlow.Result(true, 1.0D));
            when(fixture.world.rayTraceBlocks(any(Location.class), any(Vector.class), anyDouble(),
                    eq(FluidCollisionMode.NEVER), eq(true))).thenReturn(mock(RayTraceResult.class));

            fixture.swingAt(0);
            fixture.tick(2);
            damage.verify(() -> DamageFlow.damage(any(LivingEntity.class), anyDouble(), any()), never());

            when(fixture.world.rayTraceBlocks(any(Location.class), any(Vector.class), anyDouble(),
                    eq(FluidCollisionMode.NEVER), eq(true))).thenReturn(null);
            fixture.swingAt(13);
            fixture.tick(15);
            damage.verify(() -> DamageFlow.damage(eq(target), anyDouble(), eq(fixture.player)));
            damage.verify(() -> DamageFlow.damage(any(LivingEntity.class), anyDouble(), any(), anyBoolean()),
                    never());
        }
    }

    @Test
    void airCleaveSkipsTargetsOwnedByAnotherRegion() {
        try (Fixture fixture = new Fixture(); MockedStatic<DamageFlow> damage = mockStatic(DamageFlow.class)) {
            LivingEntity target = fixture.targetAhead();
            fixture.scheduler.when(() -> SchedulerCompat.isOwnedByCurrentRegion(target)).thenReturn(false);

            fixture.swingAt(0);
            fixture.tick(2);

            damage.verify(() -> DamageFlow.damage(any(LivingEntity.class), anyDouble(), any()), never());
            verify(fixture.world, never()).rayTraceBlocks(any(Location.class), any(Vector.class), anyDouble(),
                    any(FluidCollisionMode.class), anyBoolean());
        }
    }

    @Test
    void readyDelayMatchesVanillaAttackStrengthThreshold() {
        assertEquals(13L, GreatswordListener.readyDelayTicks(20.0D / GreatswordDefinition.ATTACK_SPEED));
        assertEquals(4L, GreatswordListener.readyDelayTicks(20.0D / 4.0D));
        assertEquals(5L, GreatswordListener.readyDelayTicks(20.0D / 3.5D));
        assertEquals(11L, GreatswordListener.readyDelayTicks(20.0D / 1.6D));
    }

    private static final class Fixture implements AutoCloseable {
        final JavaPlugin plugin = mock(JavaPlugin.class);
        final Server server = mock(Server.class);
        final Player player = mock(Player.class);
        final PlayerInventory inventory = mock(PlayerInventory.class);
        final ItemIdentificationService items = mock(ItemIdentificationService.class);
        final ItemAvailabilityService availability = mock(ItemAvailabilityService.class);
        final PluginLang lang = mock(PluginLang.class);
        final World world = mock(World.class);
        final ItemStack weapon = mock(ItemStack.class);
        final AtomicLong time = new AtomicLong();
        final List<Task> tasks = new ArrayList<>();
        final MockedStatic<SchedulerCompat> scheduler = mockStatic(SchedulerCompat.class);
        final MockedStatic<ActionBarHelper> actionBars = mockStatic(ActionBarHelper.class);
        final YamlConfiguration config = new YamlConfiguration();
        final GreatswordListener listener;

        Fixture() {
            this(GreatswordSettings.DEFAULTS);
        }

        Fixture(GreatswordSettings settings) {
            when(plugin.getConfig()).thenReturn(config);
            when(player.getAttackCooldown()).thenReturn(1.0F);
            when(player.getVelocity()).thenAnswer(ignored -> new Vector());
            when(plugin.getName()).thenReturn("PepeForge");
            when(plugin.namespace()).thenReturn("pepeforge");
            when(plugin.getServer()).thenReturn(server);
            doReturn(List.of(player)).when(server).getOnlinePlayers();
            when(player.getUniqueId()).thenReturn(UUID.randomUUID());
            when(player.isOnline()).thenReturn(true);
            when(player.getInventory()).thenReturn(inventory);
            when(player.getWorld()).thenReturn(world);
            when(player.getEyeLocation()).thenAnswer(ignored -> new Location(world, 0, 65, 0));
            when(player.getLocation()).thenAnswer(ignored -> new Location(world, 0, 64, 0));
            when(world.getGameTime()).thenAnswer(ignored -> time.get());
            when(inventory.getItemInMainHand()).thenReturn(weapon);
            when(items.getItemId(weapon)).thenReturn(GreatswordTier.IRON.itemId());
            when(availability.isEnabled(GreatswordTier.IRON.itemId())).thenReturn(true);
            when(lang.text("messages.two_handed.offhand_required")).thenReturn("offhand");
            when(lang.text("messages.greatsword.momentum")).thenReturn("{bar} {stage}/{max_stage}");
            scheduler.when(() -> SchedulerCompat.isOwnedByCurrentRegion(player)).thenReturn(true);
            scheduler.when(() -> SchedulerCompat.runTimerForEntity(eq(player), eq(plugin), any(Runnable.class),
                    any(Runnable.class), anyLong(), anyLong())).thenAnswer(invocation -> {
                        Task task = new Task(invocation.getArgument(2), invocation.getArgument(3),
                                invocation.getArgument(4), invocation.getArgument(5));
                        tasks.add(task);
                        return task;
                    });
            listener = new GreatswordListener(plugin, items, availability, lang, settings);
            listener.start();
        }

        void swing() {
            listener.onSwing(new PlayerAnimationEvent(player, PlayerAnimationType.ARM_SWING));
        }

        void swingAt(long tick) {
            time.set(tick);
            swing();
        }

        LivingEntity targetAhead() {
            LivingEntity target = mock(LivingEntity.class);
            when(target.isValid()).thenReturn(true);
            when(target.getWorld()).thenReturn(world);
            when(target.getEyeLocation()).thenAnswer(ignored -> new Location(world, 0, 65.6, 2));
            when(target.getLocation()).thenAnswer(ignored -> new Location(world, 0, 64, 2));
            when(target.getBoundingBox()).thenReturn(new BoundingBox(-0.3, 64, 1.7, 0.3, 65.8, 2.3));
            when(target.getVelocity()).thenAnswer(ignored -> new Vector());
            doReturn(List.of(target)).when(player).getNearbyEntities(anyDouble(), anyDouble(), anyDouble());
            scheduler.when(() -> SchedulerCompat.isOwnedByCurrentRegion(target)).thenReturn(true);
            scheduler.when(() -> SchedulerCompat.isOwnedByCurrentRegion(eq(world), anyInt(), anyInt(), anyInt(),
                    anyInt())).thenReturn(true);
            when(world.isChunkLoaded(anyInt(), anyInt())).thenReturn(true);
            return target;
        }

        void tick(long tick) {
            time.set(tick);
            List.copyOf(tasks).forEach(task -> task.callback.run());
        }

        @Override
        public void close() {
            scheduler.close();
            actionBars.close();
        }
    }

    private static final class Task implements ScheduledTaskCompat {
        final Runnable callback;
        final Runnable retired;
        final long delay;
        final long period;
        boolean cancelled;

        Task(Runnable callback, Runnable retired, long delay, long period) {
            this.callback = callback;
            this.retired = retired;
            this.delay = delay;
            this.period = period;
        }

        @Override
        public void cancel() {
            cancelled = true;
        }
    }
}
