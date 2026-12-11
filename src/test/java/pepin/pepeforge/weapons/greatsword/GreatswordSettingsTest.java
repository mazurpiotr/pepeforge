package pepin.pepeforge.weapons.greatsword;

import java.util.logging.Logger;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

class GreatswordSettingsTest {

    @Test
    void defaultsUseTheWindowModeAndTwentyIdleTicks() {
        Logger logger = mock(Logger.class);

        GreatswordSettings settings = GreatswordSettings.fromConfig(new YamlConfiguration(), logger);

        assertEquals(GreatswordMomentumMode.WINDOW, settings.momentumMode());
        assertEquals(20, settings.momentumIdleTicks());
        verifyNoInteractions(logger);
    }

    @Test
    void modeIsCaseInsensitiveAndIdleTicksAreBounded() {
        YamlConfiguration config = new YamlConfiguration();
        config.set(GreatswordDefinition.MOMENTUM_MODE_PATH, " continuous ");
        config.set(GreatswordDefinition.MOMENTUM_IDLE_TICKS_PATH, 5);
        GreatswordSettings low = GreatswordSettings.fromConfig(config, mock(Logger.class));
        config.set(GreatswordDefinition.MOMENTUM_IDLE_TICKS_PATH, 500);
        GreatswordSettings high = GreatswordSettings.fromConfig(config, mock(Logger.class));

        assertEquals(GreatswordMomentumMode.CONTINUOUS, low.momentumMode());
        assertEquals(10, low.momentumIdleTicks());
        assertEquals(60, high.momentumIdleTicks());
    }

    @Test
    void unknownModeFallsBackToWindowWithAWarning() {
        YamlConfiguration config = new YamlConfiguration();
        config.set(GreatswordDefinition.MOMENTUM_MODE_PATH, "RHYTHM");
        Logger logger = mock(Logger.class);

        GreatswordSettings settings = GreatswordSettings.fromConfig(config, logger);

        assertEquals(GreatswordMomentumMode.WINDOW, settings.momentumMode());
        verify(logger).warning(contains("RHYTHM"));
    }
}
