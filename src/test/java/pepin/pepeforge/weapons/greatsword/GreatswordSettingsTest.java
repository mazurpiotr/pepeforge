package pepin.pepeforge.weapons.greatsword;

import pepin.pepeforge.config.setting.ConfigSpec;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GreatswordSettingsTest {

    @Test
    void defaultsUseTheWindowModeAndTwentyIdleTicks() {
        GreatswordSettings settings = GreatswordSettings.fromConfig(new YamlConfiguration());

        assertEquals(GreatswordMomentumMode.WINDOW, settings.momentumMode());
        assertEquals(20, settings.momentumIdleTicks());
    }

    @Test
    void modeIsCaseInsensitiveAndIdleTicksAreBounded() {
        YamlConfiguration config = new YamlConfiguration();
        config.set(ConfigSpec.Greatsword.MOMENTUM_MODE.path(), " continuous ");
        config.set(ConfigSpec.Greatsword.MOMENTUM_IDLE_TICKS.path(), 5);
        GreatswordSettings low = GreatswordSettings.fromConfig(config);
        config.set(ConfigSpec.Greatsword.MOMENTUM_IDLE_TICKS.path(), 500);
        GreatswordSettings high = GreatswordSettings.fromConfig(config);

        assertEquals(GreatswordMomentumMode.CONTINUOUS, low.momentumMode());
        assertEquals(10, low.momentumIdleTicks());
        assertEquals(60, high.momentumIdleTicks());
    }

    @Test
    void unknownModeFallsBackToWindowWithAWarning() {
        YamlConfiguration config = new YamlConfiguration();
        config.set(ConfigSpec.Greatsword.MOMENTUM_MODE.path(), "RHYTHM");
        GreatswordSettings settings = GreatswordSettings.fromConfig(config);

        assertEquals(GreatswordMomentumMode.WINDOW, settings.momentumMode());
        assertTrue(ConfigSpec.validate(config).stream().anyMatch(warning -> warning.contains("RHYTHM")));
    }
}
