package pepin.pepeforge.weapons.rapier;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IceRapierSettingsTest {

    @Test
    void damageFallsLinearlyWithActualWearAndNeverExceedsEndpoints() {
        IceRapierSettings settings = IceRapierSettings.fromConfig(new YamlConfiguration());
        assertEquals(128, settings.maxDurability());
        assertEquals(200, settings.freezeTicks());
        assertEquals(6.0, settings.attackDamage(0, 32));
        assertEquals(5.0, settings.attackDamage(16, 32));
        assertEquals(4.0625, settings.attackDamage(31, 32));
        assertEquals(4.0, settings.attackDamage(32, 32));
        assertEquals(4.0, settings.attackDamage(100, 32));
        assertEquals(6.0, settings.attackDamage(-1, 32));
        assertEquals(4.0, settings.attackDamage(1, 0));
    }

    @Test
    void malformedValuesRecoverAndEndpointsRemainOrdered() {
        YamlConfiguration config = new YamlConfiguration();
        config.set("mechanics.ice_rapier.min_damage", Double.NaN);
        config.set("mechanics.ice_rapier.max_damage", -20);
        config.set("mechanics.ice_rapier.max_durability", Double.POSITIVE_INFINITY);
        config.set("mechanics.ice_rapier.freeze_ticks", 2000);
        IceRapierSettings settings = IceRapierSettings.fromConfig(config);
        assertEquals(4.0, settings.minDamage());
        assertEquals(4.0, settings.maxDamage());
        assertEquals(128, settings.maxDurability());
        assertEquals(600, settings.freezeTicks());
    }

    @Test
    void hitSoundIsOnByDefaultAndCanBeDisabled() {
        YamlConfiguration config = new YamlConfiguration();
        assertTrue(IceRapierSettings.fromConfig(config).hitSound());
        config.set("mechanics.ice_rapier.hit_sound", false);
        assertFalse(IceRapierSettings.fromConfig(config).hitSound());
    }

    @Test
    void changedValuesAndBothBoundsRemainStableUntilRebuilt() {
        YamlConfiguration config = new YamlConfiguration();
        config.set("mechanics.ice_rapier.min_damage", 5.25);
        config.set("mechanics.ice_rapier.max_damage", 9.75);
        config.set("mechanics.ice_rapier.max_durability", 40.75);
        config.set("mechanics.ice_rapier.freeze_ticks", 150.5);
        IceRapierSettings captured = IceRapierSettings.fromConfig(config);
        for (String key : new String[]{"min_damage", "max_damage", "max_durability", "freeze_ticks"}) {
            config.set("mechanics.ice_rapier." + key, -100);
        }
        assertEquals(new IceRapierSettings(5.25, 9.75, 40, 150, true), captured);
        assertEquals(new IceRapierSettings(1, 1, 1, 1, true), IceRapierSettings.fromConfig(config));
        for (String key : new String[]{"min_damage", "max_damage", "max_durability", "freeze_ticks"}) {
            config.set("mechanics.ice_rapier." + key, 1000);
        }
        assertEquals(new IceRapierSettings(40, 40, 250, 600, true), IceRapierSettings.fromConfig(config));
    }
}
