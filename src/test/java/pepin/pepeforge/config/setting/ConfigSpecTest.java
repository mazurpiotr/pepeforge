package pepin.pepeforge.config.setting;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConfigSpecTest {

    @Test
    void bundledConfigListsEveryOptionWithItsDefaultAndNoWarnings() throws Exception {
        YamlConfiguration bundled;
        try (InputStreamReader reader = new InputStreamReader(
                Objects.requireNonNull(getClass().getResourceAsStream("/config.yml")), StandardCharsets.UTF_8)) {
            bundled = YamlConfiguration.loadConfiguration(reader);
        }
        for (ConfigSetting setting : ConfigSpec.ALL) {
            assertTrue(bundled.isSet(setting.path()), "Missing " + setting.path());
            Object value = bundled.get(setting.path());
            switch (setting) {
                case NumberSetting number -> assertEquals(number.defaultValue(),
                        ((Number) value).doubleValue(), 1.0E-9, setting.path());
                case BooleanSetting toggle -> assertEquals(toggle.defaultValue(), value, setting.path());
                case ChoiceSetting choice -> assertEquals(choice.defaultValue(), value, setting.path());
            }
        }
        assertEquals(List.of(), ConfigSpec.validate(bundled));
    }

    @Test
    void validationNamesEachInvalidValueAndTheValueUsed() {
        YamlConfiguration config = new YamlConfiguration();
        config.set(ConfigSpec.Anchor.SNARE_DURATION.path(), 500);
        config.set(ConfigSpec.Emberfang.FIRE_DAMAGE.path(), "hot");
        config.set(ConfigSpec.Katana.TWO_HANDED.path(), "yes");
        config.set(ConfigSpec.Greatsword.MOMENTUM_MODE.path(), "RHYTHM");
        config.set(ConfigSpec.Katana.PARRY_COOLDOWN.path(), 12.5);
        config.set(ConfigSpec.Rapier.ATTACK_SPEED.path(), 2.2);

        List<String> warnings = ConfigSpec.validate(config);

        assertEquals(5, warnings.size(), warnings.toString());
        assertTrue(warnings.contains(
                "Config value mechanics.anchor.snare_duration = 500 is outside 1-200; using 200."));
        assertTrue(warnings.contains(
                "Config value mechanics.emberfang.fire_damage = hot is not a number; using 4."));
        assertTrue(warnings.contains(
                "Config value mechanics.katana.two_handed = yes is not true or false; using true."));
        assertTrue(warnings.stream().anyMatch(warning -> warning.contains("RHYTHM")
                && warning.endsWith("using WINDOW.")));
        assertTrue(warnings.contains(
                "Config value mechanics.katana.parry_cooldown = 12.5 is not a whole number; using 12."));
    }

    @Test
    void numberSettingsClampReadAndStepInsideOneRange() {
        YamlConfiguration config = new YamlConfiguration();
        NumberSetting snare = ConfigSpec.Anchor.SNARE_DURATION;

        assertEquals(40, snare.readInt(config));
        config.set(snare.path(), Double.NaN);
        assertEquals(40, snare.readInt(config));
        config.set(snare.path(), 5);
        assertTrue(snare.adjust(config, true));
        assertEquals(1, config.getInt(snare.path()));
        assertFalse(snare.adjust(config, true));
        config.set(snare.path(), 195);
        assertTrue(snare.adjust(config, false));
        assertEquals(200, config.getInt(snare.path()));

        NumberSetting fire = ConfigSpec.Emberfang.FIRE_DAMAGE;
        config.set(fire.path(), 39.8);
        fire.adjust(config, false);
        assertEquals(40.0D, config.getDouble(fire.path()));
        assertEquals(0.0D, fire.min());
    }
}
