package pepin.pepeforge.weapons.obsidianglaive.compat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.logging.Logger;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityKnockbackByEntityEvent;
import org.bukkit.event.entity.EntityKnockbackEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.util.scheduler.SchedulerCompat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SuppressWarnings({"deprecation", "removal"})
class GlaiveKnockbackTest {
    private static final double TOLERANCE = 1.0E-9D;
    private static ServerMock server;
    private static Plugin listenerPlugin;

    @BeforeAll
    static void startServer() {
        server = MockBukkit.mock();
        listenerPlugin = MockBukkit.createMockPlugin();
    }

    @AfterAll
    static void stopServer() {
        MockBukkit.unmock();
    }

    @Test
    void resistanceIsAppliedOnceAndExistingHorizontalVelocityIsHalved() {
        for (double resistance : new double[] {0.0D, 0.5D}) {
            try (Fixture fixture = new Fixture(resistance)) {
                assertTrue(fixture.push(0.75D));

                double force = 0.75D * (1.0D - resistance);
                Vector result = fixture.appliedVelocity();
                assertEquals(0.3D, result.getX(), TOLERANCE);
                assertEquals(0.4D, result.getY(), TOLERANCE);
                assertEquals(-0.2D + force, result.getZ(), TOLERANCE);
                assertEquals(force, fixture.event.get().getForce(), TOLERANCE);
                Vector raw = fixture.event.get().getKnockback();
                assertEquals(-0.3D, raw.getX(), TOLERANCE);
                assertEquals(0.2D, raw.getY(), TOLERANCE);
                assertEquals(0.2D + force, raw.getZ(), TOLERANCE);
                assertEquals(new Vector(0.6D, 0.2D, -0.4D), fixture.target.getVelocity());
                assertSame(fixture.attacker, fixture.event.get().getSourceEntity());
                assertEquals(EntityKnockbackEvent.KnockbackCause.SWEEP_ATTACK, fixture.event.get().getCause());
                assertEquals(new Vector(0.0D, 20.0D, 10.0D), fixture.direction);
            }
        }
    }

    @Test
    void fullResistanceDoesNotDampenExistingVelocityOrDispatchKnockback() {
        try (Fixture fixture = new Fixture(1.0D)) {
            assertFalse(fixture.push(0.75D));
            verify(fixture.target, never()).setVelocity(any());
            assertTrue(fixture.dispatched.isEmpty());
        }
    }

    @Test
    void airborneTargetsRetainTheirVerticalVelocity() {
        try (Fixture fixture = new Fixture(0.0D)) {
            when(fixture.target.isOnGround()).thenReturn(false);
            when(fixture.target.getVelocity()).thenReturn(new Vector(0.6D, 0.8D, -0.4D));

            assertTrue(fixture.push(0.4D));

            assertEquals(new Vector(0.3D, 0.8D, 0.2D), fixture.appliedVelocity());
            assertEquals(0.0D, fixture.event.get().getKnockback().getY(), TOLERANCE);
        }
    }

    @Test
    void cancellationPreventsVelocityChanges() {
        try (Fixture fixture = new Fixture(0.0D)) {
            fixture.mutation = event -> event.setCancelled(true);

            assertFalse(fixture.push(0.4D));

            verify(fixture.target, never()).setVelocity(any());
            assertTrue(fixture.paperEvent.get().isCancelled());
        }
    }

    @Test
    void fallbackFiresBukkitThenPaperEventsWithTheGlaiveCauseAndForce() {
        try (Fixture fixture = new Fixture(0.5D)) {
            fixture.paperMutation = event -> event.setKnockback(event.getKnockback().multiply(2.0D));

            assertTrue(fixture.push(0.8D));

            assertEquals(List.of(EntityKnockbackByEntityEvent.class,
                    com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent.class), fixture.dispatched);
            var paper = fixture.paperEvent.get();
            assertSame(fixture.attacker, paper.getHitBy());
            assertEquals(io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.SWEEP_ATTACK, paper.getCause());
            assertEquals(0.4F, paper.getKnockbackStrength(), 1.0E-6F);
            // Velocity (0.6, 0.2, -0.4) halved horizontally plus a 0.4 push along +Z, capped at 0.4 upwards;
            // the Paper listener doubles the change from the current velocity.
            Vector result = fixture.appliedVelocity();
            assertEquals(0.6D + 2.0D * -0.3D, result.getX(), TOLERANCE);
            assertEquals(0.2D + 2.0D * 0.2D, result.getY(), TOLERANCE);
            assertEquals(-0.4D + 2.0D * 0.6D, result.getZ(), TOLERANCE);
        }
    }

    @Test
    void eventFinalVectorIsAbsoluteVelocityAndIsAppliedWithoutRescaling() {
        try (Fixture fixture = new Fixture(0.5D)) {
            Vector modified = new Vector(1.25D, 0.6D, -2.0D);
            fixture.mutation = event -> event.setFinalKnockback(modified);

            assertTrue(fixture.push(0.75D));

            assertEquals(modified, fixture.appliedVelocity());
        }
    }

    @Test
    void eventListenerCanScaleTheCompleteVelocityDelta() {
        try (Fixture fixture = new Fixture(0.0D)) {
            fixture.mutation = event -> event.setFinalKnockback(
                    fixture.target.getVelocity().clone().add(event.getKnockback().multiply(0.5D)));

            assertTrue(fixture.push(0.75D));

            Vector result = fixture.appliedVelocity();
            assertEquals(0.45D, result.getX(), TOLERANCE);
            assertEquals(0.3D, result.getY(), TOLERANCE);
            assertEquals(0.075D, result.getZ(), TOLERANCE);
        }
    }

    @Test
    void zeroOrInvalidFinalDamageAndInvalidDirectionCannotAuthorizeMovement() {
        try (Fixture fixture = new Fixture(0.0D)) {
            for (double damage : new double[] {0.0D, -1.0D, Double.NaN, Double.POSITIVE_INFINITY}) {
                assertFalse(fixture.adapter.knockback(fixture.attacker, fixture.target, fixture.direction, 0.4D,
                        GlaiveCombatAdapter.KnockbackCause.ENTITY_ATTACK, null, damage));
            }
            assertFalse(fixture.adapter.knockback(fixture.attacker, fixture.target, new Vector(), 0.4D,
                    GlaiveCombatAdapter.KnockbackCause.ENTITY_ATTACK, null, 2.0D));
            assertTrue(fixture.dispatched.isEmpty());
            verify(fixture.target, never()).setVelocity(any());
        }
    }

    @Test
    void ownershipIsCheckedBeforeAndAgainAfterKnockbackListeners() {
        try (Fixture fixture = new Fixture(0.0D)) {
            fixture.scheduler.when(() -> SchedulerCompat.isOwnedByCurrentRegion(fixture.target)).thenReturn(false);
            assertFalse(fixture.push(0.4D));
            assertTrue(fixture.dispatched.isEmpty());

            fixture.scheduler.when(() -> SchedulerCompat.isOwnedByCurrentRegion(fixture.target)).thenReturn(true);
            fixture.mutation = event -> fixture.scheduler.when(
                    () -> SchedulerCompat.isOwnedByCurrentRegion(fixture.attacker)).thenReturn(false);
            assertFalse(fixture.push(0.4D));
            verify(fixture.target, never()).setVelocity(any());
        }
    }

    @Test
    void changedWorldDeadTargetAndStoppedProviderAreRejectedAfterEventDispatch() {
        try (Fixture fixture = new Fixture(0.0D)) {
            fixture.mutation = event -> when(fixture.target.getWorld()).thenReturn(mock(World.class));
            assertFalse(fixture.push(0.4D));
            verify(fixture.target, never()).setVelocity(any());
        }
        try (Fixture fixture = new Fixture(0.0D)) {
            fixture.mutation = event -> when(fixture.target.isDead()).thenReturn(true);
            assertFalse(fixture.push(0.4D));
            verify(fixture.target, never()).setVelocity(any());
        }
        try (Fixture fixture = new Fixture(0.0D)) {
            fixture.mutation = event -> fixture.adapter.stop();
            assertFalse(fixture.push(0.4D));
            verify(fixture.target, never()).setVelocity(any());
        }
    }

    @Test
    void nonFiniteModifiedVectorsAreNeverApplied() {
        try (Fixture fixture = new Fixture(0.0D)) {
            fixture.mutation = event -> event.setFinalKnockback(new Vector(Double.NaN, 0.0D, 0.0D));
            assertFalse(fixture.push(0.4D));
            verify(fixture.target, never()).setVelocity(any());
        }
    }

    @Test
    void primaryNearHitUsesEntityAttackCauseAndItsSingleConfiguredForce() {
        try (Fixture fixture = new Fixture(0.0D)) {
            when(fixture.target.getVelocity()).thenReturn(new Vector());
            assertTrue(fixture.adapter.knockback(fixture.attacker, fixture.target, fixture.direction, 0.35D,
                    GlaiveCombatAdapter.KnockbackCause.ENTITY_ATTACK, null, 2.0D));
            assertEquals(EntityKnockbackEvent.KnockbackCause.ENTITY_ATTACK, fixture.event.get().getCause());
            assertEquals(0.35D, fixture.appliedVelocity().getZ(), TOLERANCE);
            assertEquals(new Vector(0.0D, 0.35D, 0.35D), fixture.event.get().getKnockback());
            assertEquals(2, fixture.dispatched.size());
        }
    }

    @Test
    void nativeCapabilityDetectionSelectsDamageSourceOrLegacyAttackerOverloads() throws NoSuchMethodException {
        assertEquals(NativeGlaiveKnockback.Mode.DAMAGE_SOURCE,
                NativeGlaiveKnockback.resolve(Modern.class, Actor.class, Source.class, Cause.class).mode());
        assertEquals(NativeGlaiveKnockback.Mode.DAMAGE_SOURCE_EFFECT,
                NativeGlaiveKnockback.resolve(Effect.class, Actor.class, Source.class, Cause.class).mode());
        assertEquals(NativeGlaiveKnockback.Mode.ATTACKER,
                NativeGlaiveKnockback.resolve(Legacy.class, Actor.class, Source.class, Cause.class).mode());
        assertThrows(NoSuchMethodException.class,
                () -> NativeGlaiveKnockback.resolve(Object.class, Actor.class, Source.class, Cause.class));
    }

    @Test
    void nativeEventGuardCancelsBeforeCommitWhenOwnershipOrVectorBecomesInvalid() {
        try (Fixture fixture = new Fixture(0.0D)) {
            io.papermc.paper.event.entity.EntityKnockbackEvent event =
                    new io.papermc.paper.event.entity.EntityKnockbackEvent(fixture.target,
                            io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.SWEEP_ATTACK,
                            new Vector(0.0D, 0.2D, 0.4D));
            NativeGlaiveKnockback.guard(() -> true, fixture.attacker, fixture.target, event, event.getKnockback());
            assertFalse(event.isCancelled());

            fixture.scheduler.when(() -> SchedulerCompat.isOwnedByCurrentRegion(fixture.target)).thenReturn(false);
            NativeGlaiveKnockback.guard(() -> true, fixture.attacker, fixture.target, event, event.getKnockback());
            assertTrue(event.isCancelled());

            fixture.scheduler.when(() -> SchedulerCompat.isOwnedByCurrentRegion(fixture.target)).thenReturn(true);
            event.setCancelled(false);
            event.setKnockback(new Vector(Double.NaN, 0.0D, 0.0D));
            NativeGlaiveKnockback.guard(() -> true, fixture.attacker, fixture.target, event, event.getKnockback());
            assertTrue(event.isCancelled());
        }
    }

    public static final class Modern {
        public void knockback(double strength, double x, double z, Source source, float damage,
                Actor attacker, Cause cause) {
        }
    }

    public static final class Effect {
        public void knockback(double strength, double x, double z, Source source, float damage,
                boolean effect, Actor attacker, Cause cause) {
        }
    }

    public static final class Legacy {
        public void knockback(double strength, double x, double z, Actor attacker, Cause cause) {
        }
    }

    public static final class Actor {
    }

    public static final class Source {
    }

    public enum Cause {
        ENTITY_ATTACK
    }

    private static final class Fixture implements AutoCloseable {
        private final JavaPlugin plugin = mock(JavaPlugin.class);
        private final Player attacker = mock(Player.class);
        private final LivingEntity target = mock(LivingEntity.class);
        private final MockedStatic<SchedulerCompat> scheduler = mockStatic(SchedulerCompat.class);
        private final Listener listener = new Listener() { };
        private final List<Class<?>> dispatched = new ArrayList<>();
        private final AtomicReference<EntityKnockbackByEntityEvent> event = new AtomicReference<>();
        private final AtomicReference<com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent> paperEvent =
                new AtomicReference<>();
        private final Vector direction = new Vector(0.0D, 20.0D, 10.0D);
        private final BukkitGlaiveCombatAdapter adapter;
        private Consumer<EntityKnockbackByEntityEvent> mutation = ignored -> { };
        private Consumer<com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent> paperMutation =
                ignored -> { };

        private Fixture(double resistance) {
            World world = mock(World.class);
            when(plugin.getLogger()).thenReturn(Logger.getAnonymousLogger());
            when(attacker.isOnline()).thenReturn(true);
            when(attacker.isValid()).thenReturn(true);
            when(attacker.getWorld()).thenReturn(world);
            when(target.isValid()).thenReturn(true);
            when(target.getWorld()).thenReturn(world);
            when(target.isOnGround()).thenReturn(true);
            when(target.getVelocity()).thenReturn(new Vector(0.6D, 0.2D, -0.4D));
            AttributeInstance attribute = mock(AttributeInstance.class);
            when(attribute.getValue()).thenReturn(resistance);
            when(target.getAttribute(Attribute.KNOCKBACK_RESISTANCE)).thenReturn(attribute);
            scheduler.when(() -> SchedulerCompat.isOwnedByCurrentRegion(any(Entity.class))).thenReturn(true);
            // Registered one by one: registerEvents reads plugin authors when an event class is deprecated.
            listen(EntityKnockbackByEntityEvent.class, raised -> {
                event.set(raised);
                mutation.accept(raised);
            });
            listen(com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent.class, raised -> {
                paperEvent.set(raised);
                paperMutation.accept(raised);
            });
            adapter = new BukkitGlaiveCombatAdapter(plugin, mock(ItemIdentificationService.class),
                    mock(ItemAvailabilityService.class), null);
        }

        private <T extends Event> void listen(Class<T> type, Consumer<T> handler) {
            server.getPluginManager().registerEvent(type, listener, EventPriority.NORMAL, (ignored, raised) -> {
                // Event handlers also receive subclasses; keep only the exact type.
                if (raised.getClass() == type) {
                    dispatched.add(type);
                    handler.accept(type.cast(raised));
                }
            }, listenerPlugin);
        }

        private boolean push(double strength) {
            return adapter.knockback(attacker, target, direction, strength,
                    GlaiveCombatAdapter.KnockbackCause.SWEEP_ATTACK, null, 2.0D);
        }

        private Vector appliedVelocity() {
            ArgumentCaptor<Vector> captor = ArgumentCaptor.forClass(Vector.class);
            verify(target).setVelocity(captor.capture());
            return captor.getValue();
        }

        @Override
        public void close() {
            HandlerList.unregisterAll(listener);
            scheduler.close();
        }
    }
}
