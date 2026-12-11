package pepin.pepeforge.weapons.greatsword;

import java.util.Locale;

import org.jspecify.annotations.Nullable;

/** Selects how Greatsword swings sustain Momentum. */
public enum GreatswordMomentumMode {
    /** A charged swing must land inside a fixed window that opens when the attack is charged. */
    WINDOW,
    /** Any charged swing sustains Momentum until the idle limit expires. */
    CONTINUOUS;

    /** Returns the matching mode, or {@code null} when the value names no mode. */
    public static @Nullable GreatswordMomentumMode parse(@Nullable String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        for (GreatswordMomentumMode mode : values()) {
            if (mode.name().equals(normalized)) {
                return mode;
            }
        }
        return null;
    }

    public GreatswordMomentumMode next() {
        return this == WINDOW ? CONTINUOUS : WINDOW;
    }
}
