package pepin.pepeforge.weapons.obsidianglaive;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ObsidianGlaiveSettingsTest {
    @Test
    void defaultsAndMalformedValuesUseExistingFallbacks() {
        YamlConfiguration config = new YamlConfiguration();
        ObsidianGlaiveSettings defaults = new ObsidianGlaiveSettings(7, true, true, true);
        assertEquals(defaults, ObsidianGlaiveSettings.fromConfig(config));
        for (Object value : new Object[]{"invalid", Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            config.set("mechanics.obsidian_glaive.damage", value);
            config.set("mechanics.obsidian_glaive.stab_enabled", "invalid");
            config.set("mechanics.obsidian_glaive.stab_lift_enabled", "invalid");
            assertEquals(defaults, ObsidianGlaiveSettings.fromConfig(config));
        }
    }

    @ParameterizedTest
    @CsvSource({"-1,1", "1,1", "8.25,8.25", "40,40", "100,40"})
    void changedValuesAreBoundedAndImmutable(double value, double expected) {
        YamlConfiguration config = new YamlConfiguration();
        config.set("mechanics.obsidian_glaive.damage", value);
        config.set("mechanics.obsidian_glaive.stab_enabled", false);
        config.set("mechanics.obsidian_glaive.stab_lift_enabled", false);
        ObsidianGlaiveSettings captured = ObsidianGlaiveSettings.fromConfig(config);
        config.set("mechanics.obsidian_glaive.damage", 12);
        assertEquals(new ObsidianGlaiveSettings(expected, false, false, true), captured);
    }
}
