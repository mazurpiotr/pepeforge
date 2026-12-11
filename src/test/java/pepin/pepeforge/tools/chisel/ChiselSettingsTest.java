package pepin.pepeforge.tools.chisel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ChiselSettingsTest {
    @Test
    void missingValueDefaultsToPlace() {
        assertEquals(ChiselProtectionEvent.PLACE,
                ChiselSettings.fromConfig(new YamlConfiguration()).protectionEvent());
    }

    @ParameterizedTest
    @CsvSource({"PLACE,PLACE", "place,PLACE", "BREAK,BREAK", "' break ',BREAK", "invalid,PLACE", "'',PLACE"})
    void parsesConfiguredValue(String value, ChiselProtectionEvent expected) {
        YamlConfiguration config = new YamlConfiguration();
        config.set(ChiselSettings.PROTECTION_EVENT_CONFIG_PATH, value);
        assertEquals(expected, ChiselSettings.fromConfig(config).protectionEvent());
    }
}
