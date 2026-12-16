package pepin.pepeforge.gui;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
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

    /**
     * Formats a value with a unit from {@code messages.config.common.units}, choosing the plural form that
     * matches the displayed number.
     */
    public String unit(String unit, double value) {
        BigDecimal rounded = round(value);
        return replace(lang.pluralText(COMMON + "units." + unit, rounded), "value", number(rounded));
    }

    /** Formats a tick count as seconds and ticks; the plural form follows the tick count. */
    public String secondsAndTicks(double ticks) {
        BigDecimal roundedTicks = round(ticks);
        return replace(lang.pluralText(COMMON + "units.seconds_ticks", roundedTicks),
                "seconds", number(round(ticks / 20.0D)), "ticks", number(roundedTicks));
    }

    /**
     * Formats a number with at most two decimals, without trailing zeros and with the decimal separator of
     * the menu language, such as "4", "0.15" or "2,5".
     */
    public String number(double value) {
        return number(round(value));
    }

    private String number(BigDecimal value) {
        char separator = DecimalFormatSymbols.getInstance(
                Locale.forLanguageTag(lang.language().replace('_', '-'))).getDecimalSeparator();
        return value.toPlainString().replace('.', separator);
    }

    private static BigDecimal round(double value) {
        BigDecimal rounded = BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros();
        // stripTrailingZeros turns 100 into 1E+2; keep the scale non-negative for plain output.
        return rounded.scale() < 0 ? rounded.setScale(0) : rounded;
    }

    private String format(String path, String... pairs) {
        return replace(lang.text(path), pairs);
    }

    private static String replace(String text, String... pairs) {
        if (pairs.length % 2 != 0) {
            throw new IllegalArgumentException("Placeholders must be given as name and value pairs");
        }
        String value = text;
        for (int index = 0; index < pairs.length; index += 2) {
            value = value.replace("{" + pairs[index] + "}", pairs[index + 1]);
        }
        return value;
    }
}
