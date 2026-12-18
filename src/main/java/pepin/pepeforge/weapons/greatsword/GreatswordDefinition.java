package pepin.pepeforge.weapons.greatsword;

public final class GreatswordDefinition {

    public static final long PROJECTILE_KNOCKBACK_WINDOW_TICKS = 1L;
    /** A heavier WHACK than the vanilla 6 ticks gives the blow its weight. */
    public static final int SWING_DURATION_TICKS = 9;
    public static final GreatswordMomentumMode DEFAULT_MOMENTUM_MODE = GreatswordMomentumMode.WINDOW;

    private GreatswordDefinition() {
    }
}
