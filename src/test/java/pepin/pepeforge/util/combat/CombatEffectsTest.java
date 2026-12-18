package pepin.pepeforge.util.combat;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityCombustByEntityEvent;
import org.bukkit.event.entity.EntityKnockbackByEntityEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import pepin.pepeforge.util.combat.paper.PaperKnockbackEventAdapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SuppressWarnings({"deprecation", "removal"})
class CombatEffectsTest {

    private final List<Event> events = new ArrayList<>();
    private Consumer<EntityCombustByEntityEvent> onCombust = event -> { };
    private Consumer<EntityRegainHealthEvent> onRegain = event -> { };
    private Consumer<EntityKnockbackByEntityEvent> onBukkitKnockback = event -> { };
    private Consumer<com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent> onPaperKnockback =
            event -> { };
    private PlayerMock source;
    private PlayerMock target;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        Plugin plugin = MockBukkit.createMockPlugin();
        // Registered one by one: registerEvents reads plugin authors when an event class is deprecated.
        Listener listener = new Listener() { };
        listen(server, plugin, listener, EntityCombustByEntityEvent.class, event -> onCombust.accept(event));
        listen(server, plugin, listener, EntityRegainHealthEvent.class, event -> onRegain.accept(event));
        listen(server, plugin, listener, EntityKnockbackByEntityEvent.class,
                event -> onBukkitKnockback.accept(event));
        listen(server, plugin, listener, com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent.class,
                event -> onPaperKnockback.accept(event));
        source = server.addPlayer();
        target = server.addPlayer();
    }

    private <T extends Event> void listen(ServerMock server, Plugin plugin, Listener listener, Class<T> type,
            Consumer<T> handler) {
        server.getPluginManager().registerEvent(type, listener, EventPriority.NORMAL, (ignored, event) -> {
            // Event handlers also receive subclasses; keep only the exact type.
            if (event.getClass() == type) {
                events.add(event);
                handler.accept(type.cast(event));
            }
        }, plugin);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void ignitionUsesTheDurationListenersSettleOn() {
        onCombust = event -> event.setDuration(3.0F);

        assertTrue(CombatEffects.ignite(source, target, 40));

        assertEquals(60, target.getFireTicks());
        assertEquals(source, ((EntityCombustByEntityEvent) events.getFirst()).getCombuster());
    }

    @Test
    void cancelledIgnitionLeavesTheTargetUnburnt() {
        onCombust = event -> event.setCancelled(true);

        assertFalse(CombatEffects.ignite(source, target, 40));

        assertTrue(target.getFireTicks() <= 0);
    }

    @Test
    void ignitionKeepsALongerBurn() {
        target.setFireTicks(200);

        assertTrue(CombatEffects.ignite(source, target, 40));

        assertEquals(200, target.getFireTicks());
    }

    @Test
    void healingUsesTheCustomReasonAndTheChangedAmount() {
        target.setHealth(10.0D);
        onRegain = event -> event.setAmount(event.getAmount() / 2.0D);

        assertEquals(2.0D, CombatEffects.heal(target, 4.0D), 1.0E-9D);

        assertEquals(12.0D, target.getHealth(), 1.0E-9D);
        assertEquals(EntityRegainHealthEvent.RegainReason.CUSTOM,
                ((EntityRegainHealthEvent) events.getFirst()).getRegainReason());
    }

    @Test
    void cancelledHealingRestoresNothingAndHealingStopsAtMaximumHealth() {
        target.setHealth(10.0D);
        onRegain = event -> event.setCancelled(true);
        assertEquals(0.0D, CombatEffects.heal(target, 4.0D));
        assertEquals(10.0D, target.getHealth(), 1.0E-9D);

        onRegain = event -> { };
        target.setHealth(19.0D);
        assertEquals(1.0D, CombatEffects.heal(target, 4.0D), 1.0E-9D);
        assertEquals(20.0D, target.getHealth(), 1.0E-9D);
    }

    @Test
    void knockbackFiresBukkitThenPaperEventsAndAppliesTheResult() {
        target.setVelocity(new Vector(0.0D, 0.0D, 0.0D));
        onBukkitKnockback = event -> event.setFinalKnockback(new Vector(1.0D, 0.2D, 0.0D));
        onPaperKnockback = event -> event.setKnockback(event.getKnockback().multiply(2.0D));

        assertTrue(CombatEffects.knockback(source, target, new Vector(0.5D, 0.1D, 0.0D)));

        assertEquals(new Vector(2.0D, 0.4D, 0.0D), target.getVelocity());
        assertTrue(events.get(0) instanceof EntityKnockbackByEntityEvent);
        var paperEvent = (com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent) events.get(1);
        assertEquals(source, paperEvent.getHitBy());
    }

    @Test
    void knockbackCancelledByABukkitListenerReachesPaperListenersCancelled() {
        Vector before = new Vector(0.0D, 0.1D, 0.0D);
        target.setVelocity(before);
        onBukkitKnockback = event -> event.setCancelled(true);
        List<Boolean> paperSawCancelled = new ArrayList<>();
        onPaperKnockback = event -> paperSawCancelled.add(event.isCancelled());

        assertFalse(CombatEffects.knockback(source, target, new Vector(1.0D, 0.3D, 0.0D)));

        assertEquals(List.of(true), paperSawCancelled);
        assertEquals(before, target.getVelocity());
    }

    @Test
    void bukkitAdapterReturnsTheFinalKnockbackOrNullWhenCancelled() {
        var adapter = new BukkitKnockbackEventAdapter();
        Vector current = new Vector(0.0D, 0.0D, 0.0D);

        assertEquals(new Vector(1.0D, 0.0D, 0.0D), adapter.call(source, target,
                KnockbackEventAdapter.Cause.ENTITY_ATTACK, 1.0D, current, new Vector(1.0D, 0.0D, 0.0D)));

        onBukkitKnockback = event -> event.setCancelled(true);
        assertNull(adapter.call(source, target, KnockbackEventAdapter.Cause.ENTITY_ATTACK, 1.0D, current,
                new Vector(1.0D, 0.0D, 0.0D)));
    }

    @Test
    void paperAdapterAddsThePaperKnockbackToTheCurrentVelocity() {
        var adapter = new PaperKnockbackEventAdapter();

        Vector result = adapter.call(source, target, KnockbackEventAdapter.Cause.SWEEP_ATTACK, 0.4D,
                new Vector(0.0D, -0.1D, 0.0D), new Vector(0.5D, 0.2D, 0.0D));

        assertEquals(new Vector(0.5D, 0.2D, 0.0D), result);
        var bukkitEvent = (EntityKnockbackByEntityEvent) events.get(0);
        assertEquals(org.bukkit.event.entity.EntityKnockbackEvent.KnockbackCause.SWEEP_ATTACK, bukkitEvent.getCause());
        assertEquals(0.4D, bukkitEvent.getForce(), 1.0E-9D);
        var paperEvent = (com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent) events.get(1);
        assertEquals(io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.SWEEP_ATTACK, paperEvent.getCause());
        assertEquals(0.4F, paperEvent.getKnockbackStrength(), 1.0E-6F);
    }
}
