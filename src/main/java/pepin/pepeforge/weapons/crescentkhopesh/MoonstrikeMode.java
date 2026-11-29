package pepin.pepeforge.weapons.crescentkhopesh;

import java.util.Locale;

import org.jspecify.annotations.Nullable;

public enum MoonstrikeMode {
    WAVE,
    SWEEP;

    public static MoonstrikeMode parse(@Nullable String value) {
        return value != null && WAVE.name().equals(value.trim().toUpperCase(Locale.ROOT)) ? WAVE : SWEEP;
    }
}
