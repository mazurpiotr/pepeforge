package pepin.pepeforge.util.charge;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import pepin.pepeforge.util.persistence.PersistentDataCompat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChargeManagerTest {

    private static JavaPlugin plugin;

    @BeforeAll
    static void setUpServer() {
        MockBukkit.mock();
        plugin = MockBukkit.createMockPlugin();
    }

    @AfterAll
    static void tearDownServer() {
        MockBukkit.unmock();
    }

    @Test
    void chargesAreLimitedAndDecayAfterInterval() {
        Player player = MockBukkit.getMock().addPlayer();
        ChargeManager manager = new ChargeManager(new NamespacedKey(plugin, "test_charges"));

        assertEquals(1, manager.addCharge(player, 2, 10));
        assertEquals(2, manager.addCharge(player, 2, 11));
        assertEquals(2, manager.addCharge(player, 2, 12));
        assertEquals(2, manager.decay(player, 12, 5, 1));
        assertEquals(1, manager.decay(player, 17, 5, 1));
        assertEquals(1, PersistentDataCompat.getInt(player, new NamespacedKey(plugin, "test_charges")));
    }

    @Test
    void decayRestartsWindowWhenClockMovesBackwards() {
        Player player = MockBukkit.getMock().addPlayer();
        ChargeManager manager = new ChargeManager(new NamespacedKey(plugin, "test_backwards"));

        manager.addCharge(player, 5, 10_000);
        manager.addCharge(player, 5, 10_000);

        assertEquals(2, manager.decay(player, 100, 5, 1));
        assertEquals(2, manager.decay(player, 104, 5, 1));
        assertEquals(1, manager.decay(player, 105, 5, 1));
    }

    @Test
    void resetClearsChargesAndTransientDecayState() {
        Player player = MockBukkit.getMock().addPlayer();
        ChargeManager manager = new ChargeManager(new NamespacedKey(plugin, "test_reset"));

        manager.addChargeOncePerTick(player, 5, 10);
        manager.reset(player);

        assertEquals(0, manager.getCharges(player));
        ChargeManager.ChargeResult result = manager.addChargeOncePerTick(player, 5, 10);
        assertEquals(1, result.charges());
        assertTrue(result.added());
    }
}
