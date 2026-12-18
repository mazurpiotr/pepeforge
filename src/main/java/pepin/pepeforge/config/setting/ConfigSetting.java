package pepin.pepeforge.config.setting;

import java.util.Optional;

import org.bukkit.configuration.ConfigurationSection;

/** One documented {@code config.yml} option with its default and the values it accepts. */
public sealed interface ConfigSetting permits NumberSetting, BooleanSetting, ChoiceSetting {

    String path();

    /** Resets the option to its default value. */
    void reset(ConfigurationSection config);

    /**
     * Describes an explicitly configured value that is not accepted, together with the value the plugin
     * uses instead. A missing value is not a problem, because the bundled default applies.
     */
    Optional<String> problem(ConfigurationSection config);
}
