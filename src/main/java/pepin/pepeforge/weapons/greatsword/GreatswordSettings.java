package pepin.pepeforge.weapons.greatsword;

import java.util.Objects;
import java.util.logging.Logger;

import org.bukkit.configuration.file.FileConfiguration;

/** Momentum settings captured when the Greatsword module is enabled. */
public record GreatswordSettings(GreatswordMomentumMode momentumMode, int momentumIdleTicks) {

    public static final GreatswordSettings DEFAULTS = new GreatswordSettings(
            GreatswordDefinition.DEFAULT_MOMENTUM_MODE, GreatswordDefinition.DEFAULT_MOMENTUM_IDLE_TICKS);

    public GreatswordSettings {
        Objects.requireNonNull(momentumMode);
        momentumIdleTicks = clampIdleTicks(momentumIdleTicks);
    }

    public static GreatswordSettings fromConfig(FileConfiguration config, Logger logger) {
        String rawMode = config.getString(GreatswordDefinition.MOMENTUM_MODE_PATH,
                GreatswordDefinition.DEFAULT_MOMENTUM_MODE.name());
        GreatswordMomentumMode mode = GreatswordMomentumMode.parse(rawMode);
        if (mode == null) {
            logger.warning("Unknown " + GreatswordDefinition.MOMENTUM_MODE_PATH + " '" + rawMode + "'; using "
                    + GreatswordDefinition.DEFAULT_MOMENTUM_MODE.name() + ".");
            mode = GreatswordDefinition.DEFAULT_MOMENTUM_MODE;
        }
        return new GreatswordSettings(mode, config.getInt(GreatswordDefinition.MOMENTUM_IDLE_TICKS_PATH,
                GreatswordDefinition.DEFAULT_MOMENTUM_IDLE_TICKS));
    }

    public static int clampIdleTicks(int ticks) {
        return Math.max(GreatswordDefinition.MIN_MOMENTUM_IDLE_TICKS,
                Math.min(GreatswordDefinition.MAX_MOMENTUM_IDLE_TICKS, ticks));
    }
}
