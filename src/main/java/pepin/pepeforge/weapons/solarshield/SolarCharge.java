package pepin.pepeforge.weapons.solarshield;

/**
 * Charge state of one Solar Shield: whole charges plus progress towards the next change. Held and dropped
 * shields advance by the same rule, so a shield behaves the same wherever it is exposed to the sky.
 *
 * @param charges  whole charges, from 0 to {@link SolarShieldDefinition#MAX_CHARGES}
 * @param progress progress towards the next charge in light, or the remainder of the current charge in shade
 */
record SolarCharge(int charges, double progress) {

    static final SolarCharge EMPTY = new SolarCharge(0, 0.0D);

    /**
     * Advances the state by {@code ticks} server ticks of the given solar intensity (0 means shade or darkness).
     * One charge takes {@code chargeTicks} ticks in full light.
     */
    SolarCharge advance(double intensity, int ticks, int chargeTicks) {
        if (intensity > 0.0D) {
            double gained = ((double) ticks / Math.max(1, chargeTicks)) * intensity;
            if (charges < SolarShieldDefinition.MAX_CHARGES) {
                double next = progress + gained;
                return next >= 1.0D ? new SolarCharge(charges + 1, next - 1.0D) : new SolarCharge(charges, next);
            }
            // A small buffer at full charge keeps a shield at the edge of shade from flickering.
            return new SolarCharge(charges, Math.max(progress,
                    Math.min(progress + gained, SolarShieldDefinition.OVERCHARGE_BUFFER)));
        }

        if (isEmpty()) {
            return EMPTY;
        }
        int nextCharges = charges;
        double next = progress;
        if (next <= 0.0D) {
            nextCharges--;
            next = 1.0D;
        }
        next -= (double) ticks / SolarShieldDefinition.DISCHARGE_TICKS;
        if (next <= 0.0D) {
            if (nextCharges > 0) {
                nextCharges--;
                next = 1.0D;
            } else {
                next = 0.0D;
            }
        }
        return new SolarCharge(nextCharges, next);
    }

    boolean isEmpty() {
        return charges <= 0 && progress <= 0.0D;
    }
}
