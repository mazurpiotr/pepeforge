package pepin.pepeforge.tools.chisel;

import java.util.Locale;

import org.jspecify.annotations.Nullable;

/**
 * Selects which standard block event Chisel dispatches to let protection plugins authorize a conversion.
 */
public enum ChiselProtectionEvent {
    /**
     * Treats a conversion as placing the new variant in place of the old one. Break-reward plugins do not observe it.
     */
    PLACE,
    /**
     * Legacy check that reports the old variant as broken. Break-reward plugins may reward every conversion.
     */
    BREAK;

    public static ChiselProtectionEvent parse(@Nullable String value) {
        return value != null && BREAK.name().equals(value.trim().toUpperCase(Locale.ROOT)) ? BREAK : PLACE;
    }
}
