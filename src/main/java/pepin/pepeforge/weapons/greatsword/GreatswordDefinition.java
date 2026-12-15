package pepin.pepeforge.weapons.greatsword;

public final class GreatswordDefinition {

    public static final boolean DEFAULT_PROJECTILE_KNOCKBACK_IMMUNITY = true;
    public static final boolean DEFAULT_MICRO_DASH_ENABLED = true;
    public static final double DEFAULT_MICRO_DASH_STRENGTH = 0.15D;
    public static final double MIN_MICRO_DASH_STRENGTH = 0.0D;
    public static final double MAX_MICRO_DASH_STRENGTH = 1.0D;
    public static final double MICRO_DASH_STRENGTH_STEP = 0.05D;
    public static final long PROJECTILE_KNOCKBACK_WINDOW_TICKS = 1L;
    public static final String MOMENTUM_CUE_ENABLED_PATH = "mechanics.greatsword.momentum_cue_enabled";
    public static final boolean DEFAULT_MOMENTUM_CUE_ENABLED = true;
    public static final String MOMENTUM_MODE_PATH = "mechanics.greatsword.momentum_mode";
    public static final String MOMENTUM_IDLE_TICKS_PATH = "mechanics.greatsword.momentum_idle_ticks";
    public static final GreatswordMomentumMode DEFAULT_MOMENTUM_MODE = GreatswordMomentumMode.WINDOW;
    public static final int DEFAULT_MOMENTUM_IDLE_TICKS = 20;
    public static final int MIN_MOMENTUM_IDLE_TICKS = 10;
    public static final int MAX_MOMENTUM_IDLE_TICKS = 60;
    public static final int MOMENTUM_IDLE_TICKS_STEP = 5;

    private GreatswordDefinition() {
    }
}
