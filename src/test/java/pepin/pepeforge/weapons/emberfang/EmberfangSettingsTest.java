package pepin.pepeforge.weapons.emberfang;

import pepin.pepeforge.config.setting.ConfigSpec;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EmberfangSettingsTest {
    @Test
    void missingAndMalformedValuesUseDefault() {
        YamlConfiguration config = new YamlConfiguration();
        assertEquals(4, EmberfangSettings.fromConfig(config).fireDamage());
        for (Object value : new Object[]{"invalid", Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            config.set(ConfigSpec.Emberfang.FIRE_DAMAGE.path(), value);
            assertEquals(4, EmberfangSettings.fromConfig(config).fireDamage());
        }
    }

    @ParameterizedTest
    @CsvSource({"-5,0", "0,0", "2.5,2.5", "6,6", "10.75,10.75"})
    void runtimeClampsOnlyTheLowerBoundAndDoesNotApplyGuiMaximum(double value, double expected) {
        YamlConfiguration config = new YamlConfiguration();
        config.set(ConfigSpec.Emberfang.FIRE_DAMAGE.path(), value);
        assertEquals(expected, EmberfangSettings.fromConfig(config).fireDamage());
    }
}
