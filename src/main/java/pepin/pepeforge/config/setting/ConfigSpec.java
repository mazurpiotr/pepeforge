package pepin.pepeforge.config.setting;

import java.util.List;
import java.util.Optional;

import org.bukkit.configuration.ConfigurationSection;
import pepin.pepeforge.tools.chisel.ChiselProtectionEvent;
import pepin.pepeforge.weapons.crescentkhopesh.MoonstrikeMode;
import pepin.pepeforge.weapons.greatsword.GreatswordMomentumMode;

/**
 * Every validated {@code mechanics.*} option with its default and accepted values. Mechanics read their
 * values and the configuration menu bounds its buttons through these settings, so both share one range.
 */
public final class ConfigSpec {

    private static final String MECHANICS = "mechanics.";

    public static final class Chisel {
        public static final ChoiceSetting PROTECTION_EVENT = ChoiceSetting.of(
                MECHANICS + "chisel.protection_event", ChiselProtectionEvent.PLACE);

        private Chisel() {
        }
    }

    public static final class Rapier {
        private static final String PATH = MECHANICS + "rapier.";
        public static final NumberSetting IRON_DAMAGE = NumberSetting.decimal(PATH + "damage.iron", 5.0D, 1.0D, 40.0D, 1.0D);
        public static final NumberSetting DIAMOND_DAMAGE = NumberSetting.decimal(PATH + "damage.diamond", 6.0D, 1.0D, 40.0D, 1.0D);
        public static final NumberSetting NETHERITE_DAMAGE = NumberSetting.decimal(PATH + "damage.netherite", 7.0D, 1.0D, 40.0D, 1.0D);
        public static final NumberSetting ATTACK_SPEED = NumberSetting.decimal(PATH + "attack_speed", 1.8D, 0.5D, 4.0D, 0.1D);
        public static final BooleanSetting FRONTAL_BONUS_ENABLED = new BooleanSetting(PATH + "frontal_bonus_enabled", false);
        public static final NumberSetting FRONTAL_BONUS_PERCENT = NumberSetting.decimal(PATH + "frontal_bonus_percent", 20.0D, 0.0D, 100.0D, 1.0D);
        public static final NumberSetting FRONTAL_CONE_DEGREES = NumberSetting.decimal(PATH + "frontal_cone_degrees", 120.0D, 1.0D, 180.0D, 1.0D);

        private Rapier() {
        }
    }

    public static final class IceRapier {
        private static final String PATH = MECHANICS + "ice_rapier.";
        public static final NumberSetting MIN_DAMAGE = NumberSetting.decimal(PATH + "min_damage", 4.0D, 1.0D, 40.0D, 1.0D);
        public static final NumberSetting MAX_DAMAGE = NumberSetting.decimal(PATH + "max_damage", 8.0D, 1.0D, 40.0D, 1.0D);
        public static final NumberSetting MAX_DURABILITY = NumberSetting.whole(PATH + "max_durability", 128, 1, 250, 1);
        public static final NumberSetting FREEZE_TICKS = NumberSetting.whole(PATH + "freeze_ticks", 200, 1, 600, 1);
        public static final BooleanSetting HIT_SOUND = new BooleanSetting(PATH + "hit_sound", true);

        private IceRapier() {
        }
    }

    public static final class WindBlade {
        private static final String PATH = MECHANICS + "wind_blade.";
        public static final NumberSetting DASH_COOLDOWN = NumberSetting.whole(PATH + "dash_cooldown", 5_000, 500, 30_000, 500);
        public static final NumberSetting DASH_STRENGTH = NumberSetting.decimal(PATH + "dash_strength", 1.5D, 0.1D, 5.0D, 0.1D);
        public static final BooleanSetting DASH_WHILE_GLIDING = new BooleanSetting(PATH + "dash_while_gliding", false);

        private WindBlade() {
        }
    }

    public static final class Anchor {
        private static final String PATH = MECHANICS + "anchor.";
        public static final NumberSetting ABILITY_COOLDOWN = NumberSetting.whole(PATH + "ability_cooldown", 5_000, 500, 30_000, 500);
        public static final NumberSetting SNARE_DURATION = NumberSetting.whole(PATH + "snare_duration", 40, 1, 200, 10);
        public static final NumberSetting SNARE_COOLDOWN = NumberSetting.whole(PATH + "snare_cooldown", 5_000, 1_000, 60_000, 1_000);
        public static final NumberSetting ABILITY_RANGE = NumberSetting.decimal(PATH + "ability_range", 20.0D, 5.0D, 50.0D, 1.0D);
        public static final BooleanSetting SNARE_ENABLED = new BooleanSetting(PATH + "snare_enabled", true);
        public static final BooleanSetting HOOK_ENABLED = new BooleanSetting(PATH + "hook_enabled", true);

        private Anchor() {
        }
    }

    public static final class CrescentSpear {
        private static final String PATH = MECHANICS + "crescent_spear.";
        public static final NumberSetting CHARGES_REQUIRED = NumberSetting.whole(PATH + "charges_required", 5, 1, 100, 1);
        public static final NumberSetting ACTIVE_HIT_COUNT = NumberSetting.whole(PATH + "active_hit_count", 2, 1, 20, 1);

        private CrescentSpear() {
        }
    }

    public static final class CrescentKhopesh {
        private static final String PATH = MECHANICS + "crescent_khopesh.";
        public static final ChoiceSetting MOONSTRIKE_MODE = ChoiceSetting.of(PATH + "moonstrike_mode", MoonstrikeMode.SWEEP);
        public static final NumberSetting HITS_REQUIRED = NumberSetting.whole(PATH + "hits_required", 3, 1, 100, 1);
        public static final NumberSetting SHIELD_ABSORPTION = NumberSetting.decimal(PATH + "shield_absorption", 4.0D, 0.0D, 40.0D, 1.0D);
        public static final NumberSetting WAVE_RANGE = NumberSetting.decimal(PATH + "wave_range", 4.5D, 0.1D, 16.0D, 0.1D);
        public static final NumberSetting WAVE_WIDTH = NumberSetting.decimal(PATH + "wave_width", 2.8D, 0.1D, 16.0D, 0.1D);
        public static final NumberSetting WAVE_SPEED = NumberSetting.decimal(PATH + "wave_speed", 0.65D, 0.05D, 16.0D, 0.05D);
        public static final NumberSetting SWEEP_WIDTH = NumberSetting.decimal(PATH + "sweep_width", 3.0D, 0.1D, 16.0D, 0.1D);
        public static final NumberSetting SWEEP_RANGE = NumberSetting.decimal(PATH + "sweep_range", 2.0D, 0.1D, 16.0D, 0.1D);

        private CrescentKhopesh() {
        }
    }

    public static final class CrescentBow {
        private static final String PATH = MECHANICS + "crescent_bow.";
        public static final NumberSetting SIDE_ARROW_SPREAD = NumberSetting.decimal(PATH + "side_arrow_spread", 6.0D, 1.0D, 45.0D, 1.0D);

        private CrescentBow() {
        }
    }

    public static final class Stormcleaver {
        private static final String PATH = MECHANICS + "stormcleaver.";
        public static final NumberSetting CHARGES_REQUIRED = NumberSetting.whole(PATH + "charges_required", 5, 1, 10, 1);
        public static final NumberSetting JUMP_VELOCITY_MULTIPLIER = NumberSetting.decimal(PATH + "jump_velocity_multiplier", 1.5D, 0.1D, 5.0D, 0.1D);
        public static final NumberSetting CHARGE_DECAY_INTERVAL = NumberSetting.whole(PATH + "charge_decay_interval", 40, 1, 1_200, 10);

        private Stormcleaver() {
        }
    }

    public static final class Greatsword {
        private static final String PATH = MECHANICS + "greatsword.";
        public static final BooleanSetting PROJECTILE_KNOCKBACK_IMMUNITY = new BooleanSetting(PATH + "projectile_knockback_immunity", true);
        public static final BooleanSetting MICRO_DASH_ENABLED = new BooleanSetting(PATH + "micro_dash_enabled", true);
        public static final NumberSetting MICRO_DASH_STRENGTH = NumberSetting.decimal(PATH + "micro_dash_strength", 0.15D, 0.0D, 1.0D, 0.05D);
        public static final ChoiceSetting MOMENTUM_MODE = ChoiceSetting.of(PATH + "momentum_mode", GreatswordMomentumMode.WINDOW);
        public static final BooleanSetting MOMENTUM_CUE_ENABLED = new BooleanSetting(PATH + "momentum_cue_enabled", true);
        public static final NumberSetting MOMENTUM_IDLE_TICKS = NumberSetting.whole(PATH + "momentum_idle_ticks", 20, 10, 60, 5);
        public static final BooleanSetting TWO_HANDED = new BooleanSetting(PATH + "two_handed", true);

        private Greatsword() {
        }
    }

    public static final class Katana {
        private static final String PATH = MECHANICS + "katana.";
        public static final NumberSetting PARRY_COOLDOWN = NumberSetting.whole(PATH + "parry_cooldown", 40, 0, 600, 5);
        public static final BooleanSetting TWO_HANDED = new BooleanSetting(PATH + "two_handed", true);

        private Katana() {
        }
    }

    public static final class Emberfang {
        private static final String PATH = MECHANICS + "emberfang.";
        public static final NumberSetting FIRE_DAMAGE = NumberSetting.decimal(PATH + "fire_damage", 4.0D, 0.0D, 40.0D, 0.5D);
        public static final NumberSetting IGNITE_CHANCE = NumberSetting.whole(PATH + "ignite_chance", 5, 0, 100, 1);
        public static final BooleanSetting TWO_HANDED = new BooleanSetting(PATH + "two_handed", false);

        private Emberfang() {
        }
    }

    public static final class ObsidianGlaive {
        private static final String PATH = MECHANICS + "obsidian_glaive.";
        public static final NumberSetting DAMAGE = NumberSetting.decimal(PATH + "damage", 7.0D, 1.0D, 40.0D, 0.5D);
        public static final BooleanSetting STAB_ENABLED = new BooleanSetting(PATH + "stab_enabled", true);
        public static final BooleanSetting STAB_LIFT_ENABLED = new BooleanSetting(PATH + "stab_lift_enabled", true);
        public static final BooleanSetting TWO_HANDED = new BooleanSetting(PATH + "two_handed", true);

        private ObsidianGlaive() {
        }
    }

    public static final class CrimsonSword {
        public static final NumberSetting XP_MULTIPLIER = NumberSetting.decimal(
                MECHANICS + "crimson_sword.xp_multiplier", 1.0D, 0.1D, 10.0D, 0.1D);

        private CrimsonSword() {
        }
    }

    public static final class SolarShield {
        private static final String PATH = MECHANICS + "solar_shield.";
        public static final NumberSetting CHARGE_SECONDS = NumberSetting.whole(PATH + "charge_seconds", 15, 1, 300, 1);
        public static final NumberSetting RETALIATION_FIRE_SECONDS = NumberSetting.whole(PATH + "retaliation_fire_seconds", 4, 0, 30, 1);

        private SolarShield() {
        }
    }

    public static final class ThrowingKnife {
        private static final String PATH = MECHANICS + "throwing_knife.";
        public static final NumberSetting DAMAGE = NumberSetting.decimal(PATH + "damage", 5.0D, 1.0D, 40.0D, 0.5D);
        public static final NumberSetting COOLDOWN_MS = NumberSetting.whole(PATH + "cooldown_ms", 400, 0, 5_000, 50);

        private ThrowingKnife() {
        }
    }

    public static final class Scythe {
        public static final BooleanSetting REPLANT_ENABLED = new BooleanSetting(MECHANICS + "scythe.replant_enabled", true);

        private Scythe() {
        }
    }

    public static final List<ConfigSetting> ALL = List.of(
            Chisel.PROTECTION_EVENT,
            Rapier.IRON_DAMAGE, Rapier.DIAMOND_DAMAGE, Rapier.NETHERITE_DAMAGE, Rapier.ATTACK_SPEED,
            Rapier.FRONTAL_BONUS_ENABLED, Rapier.FRONTAL_BONUS_PERCENT, Rapier.FRONTAL_CONE_DEGREES,
            IceRapier.MIN_DAMAGE, IceRapier.MAX_DAMAGE, IceRapier.MAX_DURABILITY, IceRapier.FREEZE_TICKS,
            IceRapier.HIT_SOUND,
            WindBlade.DASH_COOLDOWN, WindBlade.DASH_STRENGTH, WindBlade.DASH_WHILE_GLIDING,
            Anchor.ABILITY_COOLDOWN, Anchor.SNARE_DURATION, Anchor.SNARE_COOLDOWN, Anchor.ABILITY_RANGE,
            Anchor.SNARE_ENABLED, Anchor.HOOK_ENABLED,
            CrescentSpear.CHARGES_REQUIRED, CrescentSpear.ACTIVE_HIT_COUNT,
            CrescentKhopesh.MOONSTRIKE_MODE, CrescentKhopesh.HITS_REQUIRED, CrescentKhopesh.SHIELD_ABSORPTION,
            CrescentKhopesh.WAVE_RANGE, CrescentKhopesh.WAVE_WIDTH, CrescentKhopesh.WAVE_SPEED,
            CrescentKhopesh.SWEEP_WIDTH, CrescentKhopesh.SWEEP_RANGE,
            CrescentBow.SIDE_ARROW_SPREAD,
            Stormcleaver.CHARGES_REQUIRED, Stormcleaver.JUMP_VELOCITY_MULTIPLIER, Stormcleaver.CHARGE_DECAY_INTERVAL,
            Greatsword.PROJECTILE_KNOCKBACK_IMMUNITY, Greatsword.MICRO_DASH_ENABLED, Greatsword.MICRO_DASH_STRENGTH,
            Greatsword.MOMENTUM_MODE, Greatsword.MOMENTUM_CUE_ENABLED, Greatsword.MOMENTUM_IDLE_TICKS,
            Greatsword.TWO_HANDED,
            Katana.PARRY_COOLDOWN, Katana.TWO_HANDED,
            Emberfang.FIRE_DAMAGE, Emberfang.IGNITE_CHANCE, Emberfang.TWO_HANDED,
            ObsidianGlaive.DAMAGE, ObsidianGlaive.STAB_ENABLED, ObsidianGlaive.STAB_LIFT_ENABLED,
            ObsidianGlaive.TWO_HANDED,
            CrimsonSword.XP_MULTIPLIER,
            SolarShield.CHARGE_SECONDS, SolarShield.RETALIATION_FIRE_SECONDS,
            ThrowingKnife.DAMAGE, ThrowingKnife.COOLDOWN_MS,
            Scythe.REPLANT_ENABLED);

    private ConfigSpec() {
    }

    /** Returns one warning for each configured value that is not accepted. */
    public static List<String> validate(ConfigurationSection config) {
        return ALL.stream().map(setting -> setting.problem(config)).flatMap(Optional::stream).toList();
    }
}
