package pepin.pepeforge.weapons.crescent;

import org.bukkit.util.Vector;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CrescentAuraEffectTest {

    @Test
    void handSitsRightOfAndBelowTheEyesForTheBodyDirection() {
        // Facing south (+Z): the right hand is on the west (-X) side.
        Vector south = CrescentAuraEffect.handPosition(0, 65, 0, 0);
        assertEquals(-0.4, south.getX(), 1.0E-6);
        assertEquals(64.2, south.getY(), 1.0E-6);
        assertEquals(0.15, south.getZ(), 1.0E-6);

        // Facing west (-X): the right hand is on the north (-Z) side.
        Vector west = CrescentAuraEffect.handPosition(0, 65, 0, 90);
        assertEquals(-0.15, west.getX(), 1.0E-6);
        assertEquals(-0.4, west.getZ(), 1.0E-6);
    }

    @Test
    void moteAppearsOncePerThirtyTicksForEveryPollingPhase() {
        for (int phase = 0; phase < CrescentAuraEffect.TICK_INTERVAL; phase++) {
            int motes = 0;
            for (long tick = phase; tick < phase + 300; tick += CrescentAuraEffect.TICK_INTERVAL) {
                if (CrescentAuraEffect.isMoteTick(tick)) {
                    motes++;
                }
            }
            assertEquals(10, motes);
        }
    }
}
