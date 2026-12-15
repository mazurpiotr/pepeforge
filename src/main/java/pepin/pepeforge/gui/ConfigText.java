package pepin.pepeforge.gui;

import java.util.Objects;

import pepin.pepeforge.lang.PluginLang;

/**
 * Builds localized configuration menu texts from {@code messages.config.*} keys.
 * Shared phrases live under {@code messages.config.common}.
 */
public final class ConfigText {

    private static final String CONFIG = "messages.config.";
    private static final String COMMON = CONFIG + "common.";

    private final PluginLang lang;

    public ConfigText(PluginLang lang) {
        this.lang = Objects.requireNonNull(lang, "lang");
    }

    /** Returns {@code messages.config.<path>} with each {@code {name}} replaced by its value. */
    public String config(String path, String... pairs) {
        return format(CONFIG + path, pairs);
    }

    /** Returns {@code messages.config.common.<path>} with each {@code {name}} replaced by its value. */
    public String common(String path, String... pairs) {
        return format(COMMON + path, pairs);
    }

    public String state(boolean enabled) {
        return common(enabled ? "state.enabled" : "state.disabled");
    }

    /** A setting title such as "Dash Cooldown: 3.0s". */
    public String setting(String name, String value) {
        return common("setting", "name", name, "value", value);
    }

    /** A toggle title such as "Hook Ability: ENABLED". */
    public String toggle(String name, boolean enabled) {
        return common("toggle", "name", name, "state", state(enabled));
    }

    public String range(String min, String max) {
        return common("range", "min", min, "max", max);
    }

    /** A lore line such as "Default: 5.0s". */
    public String defaultValue(String value) {
        return common("default", "value", value);
    }

    public String decrease(String step) {
        return common("decrease", "step", step);
    }

    public String increase(String step) {
        return common("increase", "step", step);
    }

    /** Formats a value with a unit from {@code messages.config.common.units}. */
    public String unit(String unit, String value) {
        return common("units." + unit, "value", value);
    }

    public String secondsAndTicks(String seconds, String ticks) {
        return common("units.seconds_ticks", "seconds", seconds, "ticks", ticks);
    }

    /** Formats a number without trailing zeros, such as "4", "0.15" or "2.5". */
    public static String number(double value) {
        String formatted = String.format(java.util.Locale.ROOT, "%.2f", value);
        return formatted.contains(".") ? formatted.replaceAll("0+$", "").replaceAll("\\.$", "") : formatted;
    }

    private String format(String path, String... pairs) {
        if (pairs.length % 2 != 0) {
            throw new IllegalArgumentException("Placeholders must be given as name and value pairs");
        }
        String value = lang.text(path);
        for (int index = 0; index < pairs.length; index += 2) {
            value = value.replace("{" + pairs[index] + "}", pairs[index + 1]);
        }
        return value;
    }
}
