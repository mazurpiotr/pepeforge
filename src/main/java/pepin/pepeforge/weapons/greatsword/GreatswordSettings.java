package pepin.pepeforge.weapons.greatsword;

import java.util.Objects;

import org.bukkit.configuration.file.FileConfiguration;
import pepin.pepeforge.config.setting.ConfigSpec;

/** Momentum settings captured when the Greatsword module is enabled. */
public record GreatswordSettings(GreatswordMomentumMode momentumMode, int momentumIdleTicks) {

    public static final GreatswordSettings DEFAULTS = new GreatswordSettings(
            GreatswordDefinition.DEFAULT_MOMENTUM_MODE,
            (int) ConfigSpec.Greatsword.MOMENTUM_IDLE_TICKS.defaultValue());

    public GreatswordSettings {
        Objects.requireNonNull(momentumMode);
        momentumIdleTicks = clampIdleTicks(momentumIdleTicks);
    }

    public static GreatswordSettings fromConfig(FileConfiguration config) {
        GreatswordMomentumMode mode = GreatswordMomentumMode.parse(config.getString(
                ConfigSpec.Greatsword.MOMENTUM_MODE.path(), ConfigSpec.Greatsword.MOMENTUM_MODE.defaultValue()));
        return new GreatswordSettings(mode == null ? GreatswordDefinition.DEFAULT_MOMENTUM_MODE : mode,
                ConfigSpec.Greatsword.MOMENTUM_IDLE_TICKS.readInt(config));
    }

    public static int clampIdleTicks(int ticks) {
        return (int) ConfigSpec.Greatsword.MOMENTUM_IDLE_TICKS.clamp(ticks);
    }
}
