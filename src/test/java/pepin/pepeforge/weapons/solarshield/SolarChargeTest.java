package pepin.pepeforge.weapons.solarshield;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SolarChargeTest {

    private static final int STEP_TICKS = 2;
    private static final int CHARGE_TICKS = 300;

    @Test
    void fullSunlightGainsOneChargePerChargeTime() {
        SolarCharge charge = advance(SolarCharge.EMPTY, 1.0D, CHARGE_TICKS - STEP_TICKS);
        assertEquals(0, charge.charges());

        // One extra step absorbs floating-point rounding at the boundary.
        charge = advance(charge, 1.0D, 2 * STEP_TICKS);

        assertEquals(1, charge.charges());
    }

    @Test
    void weakerSunlightChargesProportionallySlower() {
        SolarCharge charge = advance(SolarCharge.EMPTY, 0.5D, CHARGE_TICKS);

        assertEquals(0, charge.charges());
        assertEquals(0.5D, charge.progress(), 1.0E-9D);
    }

    @Test
    void fullShieldKeepsOnlyTheOverchargeBuffer() {
        SolarCharge charge = advance(new SolarCharge(SolarShieldDefinition.MAX_CHARGES, 0.0D), 1.0D,
                CHARGE_TICKS);

        assertEquals(SolarShieldDefinition.MAX_CHARGES, charge.charges());
        assertEquals(SolarShieldDefinition.OVERCHARGE_BUFFER, charge.progress(), 1.0E-9D);
    }

    @Test
    void shadeLosesOneChargePerDischargeTime() {
        SolarCharge charge = advance(new SolarCharge(2, 1.0D), 0.0D, SolarShieldDefinition.DISCHARGE_TICKS + STEP_TICKS);

        assertEquals(1, charge.charges());
    }

    @Test
    void shadeEmptiesTheShieldAndStops() {
        SolarCharge charge = advance(new SolarCharge(1, 0.5D), 0.0D, SolarShieldDefinition.DISCHARGE_TICKS * 3);

        assertTrue(charge.isEmpty());
        assertEquals(SolarCharge.EMPTY, charge.advance(0.0D, STEP_TICKS, CHARGE_TICKS));
    }

    private static SolarCharge advance(SolarCharge start, double intensity, int ticks) {
        SolarCharge charge = start;
        for (int elapsed = 0; elapsed < ticks; elapsed += STEP_TICKS) {
            charge = charge.advance(intensity, STEP_TICKS, CHARGE_TICKS);
        }
        return charge;
    }
}
