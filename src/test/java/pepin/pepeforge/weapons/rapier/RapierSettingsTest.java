package pepin.pepeforge.weapons.rapier;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class RapierSettingsTest {
    @Test
    void emptyConfigurationUsesDocumentedDefaults() {
        RapierSettings settings = RapierSettings.fromConfig(new YamlConfiguration());
        assertEquals(5.0D, settings.attackDamage(RapierTier.IRON));
        assertEquals(6.0D, settings.attackDamage(RapierTier.DIAMOND));
        assertEquals(7.0D, settings.attackDamage(RapierTier.NETHERITE));
        assertEquals(2.0D, settings.attackSpeed());
        assertFalse(settings.frontalBonusEnabled());
        assertEquals(20.0D, settings.frontalBonusPercent());
        assertEquals(120.0D, settings.frontalConeDegrees());
    }

    @Test
    void invalidNumbersFallBackAndFiniteValuesAreClamped() {
        YamlConfiguration config = new YamlConfiguration();
        config.set("mechanics.rapier.damage.iron", Double.NaN);
        config.set("mechanics.rapier.damage.diamond", Double.POSITIVE_INFINITY);
        config.set("mechanics.rapier.damage.netherite", -4);
        config.set("mechanics.rapier.attack_speed", 100);
        config.set("mechanics.rapier.frontal_bonus_percent", 200);
        config.set("mechanics.rapier.frontal_cone_degrees", Double.NEGATIVE_INFINITY);
        RapierSettings settings = RapierSettings.fromConfig(config);
        assertEquals(5.0D, settings.ironDamage());
        assertEquals(6.0D, settings.diamondDamage());
        assertEquals(1.0D, settings.netheriteDamage());
        assertEquals(4.0D, settings.attackSpeed());
        assertEquals(100.0D, settings.frontalBonusPercent());
        assertEquals(120.0D, settings.frontalConeDegrees());
    }

    @Test
    void changedValuesAndBothBoundsRemainStableUntilRebuilt() {
        YamlConfiguration config = new YamlConfiguration();
        config.set("mechanics.rapier.damage.iron", 8.25);
        config.set("mechanics.rapier.damage.diamond", 9.5);
        config.set("mechanics.rapier.damage.netherite", 10.75);
        config.set("mechanics.rapier.attack_speed", 2.5);
        config.set("mechanics.rapier.frontal_bonus_enabled", true);
        config.set("mechanics.rapier.frontal_bonus_percent", 25.5);
        config.set("mechanics.rapier.frontal_cone_degrees", 90.5);
        RapierSettings captured = RapierSettings.fromConfig(config);
        for (String key : new String[]{"damage.iron", "damage.diamond", "damage.netherite", "attack_speed",
                "frontal_bonus_percent", "frontal_cone_degrees"}) {
            config.set("mechanics.rapier." + key, -100);
        }
        assertEquals(new RapierSettings(8.25, 9.5, 10.75, 2.5, true, 25.5, 90.5), captured);
        assertEquals(new RapierSettings(1, 1, 1, 0.5, true, 0, 1), RapierSettings.fromConfig(config));
        for (String key : new String[]{"damage.iron", "damage.diamond", "damage.netherite", "attack_speed",
                "frontal_bonus_percent", "frontal_cone_degrees"}) {
            config.set("mechanics.rapier." + key, 1000);
        }
        assertEquals(new RapierSettings(40, 40, 40, 4, true, 100, 180), RapierSettings.fromConfig(config));
    }
}
