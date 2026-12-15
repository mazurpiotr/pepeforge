package pepin.pepeforge.config.setting;

import java.util.Objects;
import java.util.Optional;

import org.bukkit.configuration.ConfigurationSection;

/**
 * A numeric option. The same range bounds the value read from {@code config.yml} and the value an
 * administrator can select in the configuration menu.
 */
public record NumberSetting(String path, double defaultValue, double min, double max, double step,
        boolean integer) implements ConfigSetting {

    public NumberSetting {
        Objects.requireNonNull(path, "path");
        if (!(min <= defaultValue && defaultValue <= max) || !(step > 0.0D)
                || (integer && max > Integer.MAX_VALUE)) {
            throw new IllegalArgumentException("Invalid number setting " + path);
        }
    }

    public static NumberSetting decimal(String path, double defaultValue, double min, double max, double step) {
        return new NumberSetting(path, defaultValue, min, max, step, false);
    }

    public static NumberSetting whole(String path, long defaultValue, long min, long max, long step) {
        return new NumberSetting(path, defaultValue, min, max, step, true);
    }

    /** Returns the configured value within the range, or the default when it is not a finite number. */
    public double read(ConfigurationSection config) {
        Object raw = config.get(path);
        if (!(raw instanceof Number number) || !Double.isFinite(number.doubleValue())) {
            return defaultValue;
        }
        return clamp(number.doubleValue());
    }

    public int readInt(ConfigurationSection config) {
        return (int) read(config);
    }

    public long readLong(ConfigurationSection config) {
        return (long) read(config);
    }

    /** Bounds a value to the range; whole-number options are also truncated. */
    public double clamp(double value) {
        double bounded = Math.max(min, Math.min(max, value));
        return integer ? Math.floor(bounded) : bounded;
    }

    /**
     * Moves the configured value by one step, as a menu click does, and stores the result.
     *
     * @return whether the value changed; it does not at the end of the range
     */
    public boolean adjust(ConfigurationSection config, boolean decrease) {
        double current = read(config);
        double next = clamp(current + (decrease ? -step : step));
        next = integer ? next : Math.round(next * 1000.0D) / 1000.0D;
        write(config, next);
        return Double.compare(current, next) != 0;
    }

    public void write(ConfigurationSection config, double value) {
        double bounded = clamp(value);
        if (integer) {
            config.set(path, (int) bounded);
        } else {
            config.set(path, bounded);
        }
    }

    @Override
    public void reset(ConfigurationSection config) {
        write(config, defaultValue);
    }

    @Override
    public Optional<String> problem(ConfigurationSection config) {
        if (!config.isSet(path)) {
            return Optional.empty();
        }
        Object raw = config.get(path);
        if (!(raw instanceof Number number) || !Double.isFinite(number.doubleValue())) {
            return Optional.of(describe(raw, "is not a number", defaultValue));
        }
        double value = number.doubleValue();
        if (value < min || value > max) {
            return Optional.of(describe(raw, "is outside " + format(min) + "-" + format(max), clamp(value)));
        }
        if (integer && value != Math.floor(value)) {
            return Optional.of(describe(raw, "is not a whole number", clamp(value)));
        }
        return Optional.empty();
    }

    private String describe(Object raw, String reason, double used) {
        return "Config value " + path + " = " + raw + " " + reason + "; using " + format(used) + ".";
    }

    public String format(double value) {
        return integer ? Long.toString((long) value) : trim(value);
    }

    private static String trim(double value) {
        return value == Math.rint(value) ? Long.toString((long) value) : Double.toString(value);
    }
}
