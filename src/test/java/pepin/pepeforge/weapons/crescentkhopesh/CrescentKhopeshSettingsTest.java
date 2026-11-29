package pepin.pepeforge.weapons.crescentkhopesh;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CrescentKhopeshSettingsTest {
    private static final String PREFIX = "mechanics.crescent_khopesh.";
    private static final CrescentKhopeshSettings DEFAULTS =
            new CrescentKhopeshSettings(3, MoonstrikeMode.SWEEP, 4, 4.5, 2.8, 0.65, 2, 3);

    @Test
    void defaultsAndMalformedValuesRetainExistingFallbacks() {
        YamlConfiguration config = new YamlConfiguration();
        assertEquals(DEFAULTS, CrescentKhopeshSettings.fromConfig(config));
        for (Object value : new Object[]{"invalid", Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            for (String key : new String[]{"shield_absorption", "wave_range", "wave_width", "wave_speed", "sweep_range", "sweep_width"}) {
                config.set(PREFIX + key, value);
            }
            config.set(PREFIX + "hits_required", "invalid");
            config.set(PREFIX + "moonstrike_mode", "unknown");
            assertEquals(DEFAULTS, CrescentKhopeshSettings.fromConfig(config));
        }
    }

    @Test
    void changedValuesAndCaseInsensitiveModeAreCaptured() {
        YamlConfiguration config = new YamlConfiguration();
        config.set(PREFIX + "hits_required", 5);
        config.set(PREFIX + "moonstrike_mode", " wave ");
        config.set(PREFIX + "shield_absorption", 7.5);
        config.set(PREFIX + "wave_range", 8.25);
        config.set(PREFIX + "wave_width", 5.5);
        config.set(PREFIX + "wave_speed", 1.25);
        config.set(PREFIX + "sweep_range", 3.75);
        config.set(PREFIX + "sweep_width", 4.25);
        CrescentKhopeshSettings captured = CrescentKhopeshSettings.fromConfig(config);
        config.set(PREFIX + "wave_range", 10);
        assertEquals(new CrescentKhopeshSettings(5, MoonstrikeMode.WAVE, 7.5, 8.25, 5.5, 1.25, 3.75, 4.25), captured);
    }

    @ParameterizedTest
    @ValueSource(doubles = {-100, 0, 0.05, 0.1, 16, 40, 100, 200})
    void finiteNumbersRespectExistingBounds(double value) {
        YamlConfiguration config = new YamlConfiguration();
        for (String key : new String[]{"hits_required", "shield_absorption", "wave_range", "wave_width", "wave_speed", "sweep_range", "sweep_width"}) {
            config.set(PREFIX + key, value);
        }
        double dimension = Math.max(0.1, Math.min(16, value));
        assertEquals(new CrescentKhopeshSettings(Math.max(1, Math.min(100, (int) value)), MoonstrikeMode.SWEEP,
                Math.max(0, Math.min(40, value)), dimension, dimension, Math.max(0.05, Math.min(16, value)),
                dimension, dimension), CrescentKhopeshSettings.fromConfig(config));
    }
}
