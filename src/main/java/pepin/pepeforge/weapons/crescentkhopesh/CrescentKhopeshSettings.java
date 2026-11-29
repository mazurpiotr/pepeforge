package pepin.pepeforge.weapons.crescentkhopesh;

import java.util.Objects;
import org.bukkit.configuration.file.FileConfiguration;

public record CrescentKhopeshSettings(int hitsRequired, MoonstrikeMode mode, double shieldLimit,
        double waveRange, double waveWidth, double waveSpeed,
        double sweepRange, double sweepWidth) {
    public static final String PREFIX = "mechanics.crescent_khopesh.";
    public static final String MODE_CONFIG_PATH = PREFIX + "moonstrike_mode";
    public static final MoonstrikeMode DEFAULT_MODE = MoonstrikeMode.SWEEP;
    public static final int DEFAULT_HITS_REQUIRED = 3;
    public static final int MIN_HITS_REQUIRED = 1;
    public static final int MAX_HITS_REQUIRED = 100;
    public static final double DEFAULT_SHIELD_ABSORPTION = 4.0D;
    public static final double MIN_SHIELD_ABSORPTION = 0.0D;
    public static final double MAX_SHIELD_ABSORPTION = 40.0D;
    public static final double DEFAULT_WAVE_RANGE = 4.5D;
    public static final double DEFAULT_WAVE_WIDTH = 2.8D;
    public static final double DEFAULT_WAVE_SPEED = 0.65D;
    public static final double DEFAULT_SWEEP_RANGE = 2.0D;
    public static final double DEFAULT_SWEEP_WIDTH = 3.0D;
    public static final double MIN_DIMENSION = 0.1D;
    public static final double MAX_DIMENSION = 16.0D;
    public static final double MIN_WAVE_SPEED = 0.05D;
    public static final double MAX_WAVE_SPEED = 16.0D;

    public CrescentKhopeshSettings {
        Objects.requireNonNull(mode);
    }

    public static CrescentKhopeshSettings fromConfig(FileConfiguration config) {
        return new CrescentKhopeshSettings(
                Math.max(MIN_HITS_REQUIRED, Math.min(MAX_HITS_REQUIRED,
                        config.getInt(PREFIX + "hits_required", DEFAULT_HITS_REQUIRED))),
                MoonstrikeMode.parse(config.getString(MODE_CONFIG_PATH, DEFAULT_MODE.name())),
                bounded(config, "shield_absorption", DEFAULT_SHIELD_ABSORPTION, MIN_SHIELD_ABSORPTION, MAX_SHIELD_ABSORPTION),
                bounded(config, "wave_range", DEFAULT_WAVE_RANGE, MIN_DIMENSION, MAX_DIMENSION),
                bounded(config, "wave_width", DEFAULT_WAVE_WIDTH, MIN_DIMENSION, MAX_DIMENSION),
                bounded(config, "wave_speed", DEFAULT_WAVE_SPEED, MIN_WAVE_SPEED, MAX_WAVE_SPEED),
                bounded(config, "sweep_range", DEFAULT_SWEEP_RANGE, MIN_DIMENSION, MAX_DIMENSION),
                bounded(config, "sweep_width", DEFAULT_SWEEP_WIDTH, MIN_DIMENSION, MAX_DIMENSION));
    }

    private static double bounded(FileConfiguration config, String key, double fallback, double min, double max) {
        double value = config.getDouble(PREFIX + key, fallback);
        return Double.isFinite(value) ? Math.max(min, Math.min(max, value)) : fallback;
    }
}
