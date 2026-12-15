package pepin.pepeforge.config.setting;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.bukkit.configuration.ConfigurationSection;

/** An option that accepts one name from a fixed list, ignoring case. */
public record ChoiceSetting(String path, String defaultValue, List<String> values) implements ConfigSetting {

    public ChoiceSetting {
        Objects.requireNonNull(path, "path");
        values = List.copyOf(values);
        if (!values.contains(defaultValue)) {
            throw new IllegalArgumentException("Invalid choice setting " + path);
        }
    }

    public static <E extends Enum<E>> ChoiceSetting of(String path, E defaultValue) {
        return new ChoiceSetting(path, defaultValue.name(),
                java.util.Arrays.stream(defaultValue.getDeclaringClass().getEnumConstants()).map(Enum::name).toList());
    }

    @Override
    public void reset(ConfigurationSection config) {
        config.set(path, defaultValue);
    }

    @Override
    public Optional<String> problem(ConfigurationSection config) {
        if (!config.isSet(path)) {
            return Optional.empty();
        }
        Object raw = config.get(path);
        if (raw instanceof String value && values.contains(value.trim().toUpperCase(Locale.ROOT))) {
            return Optional.empty();
        }
        return Optional.of("Config value " + path + " = " + raw + " is not one of " + String.join(", ", values)
                + "; using " + defaultValue + ".");
    }
}
