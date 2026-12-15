package pepin.pepeforge.config.setting;

import java.util.Objects;
import java.util.Optional;

import org.bukkit.configuration.ConfigurationSection;

/** An on/off option. */
public record BooleanSetting(String path, boolean defaultValue) implements ConfigSetting {

    public BooleanSetting {
        Objects.requireNonNull(path, "path");
    }

    public boolean read(ConfigurationSection config) {
        return config.get(path) instanceof Boolean value ? value : defaultValue;
    }

    public void toggle(ConfigurationSection config) {
        config.set(path, !read(config));
    }

    @Override
    public void reset(ConfigurationSection config) {
        config.set(path, defaultValue);
    }

    @Override
    public Optional<String> problem(ConfigurationSection config) {
        if (!config.isSet(path) || config.get(path) instanceof Boolean) {
            return Optional.empty();
        }
        return Optional.of("Config value " + path + " = " + config.get(path)
                + " is not true or false; using " + defaultValue + ".");
    }
}
