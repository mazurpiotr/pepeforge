package pepin.pepeforge.weapons.rapier;

import org.bukkit.configuration.file.FileConfiguration;
import pepin.pepeforge.config.setting.ConfigSpec;

public record RapierSettings(double ironDamage, double diamondDamage, double netheriteDamage,
        double attackSpeed, boolean frontalBonusEnabled,
        double frontalBonusPercent, double frontalConeDegrees) {

    public static RapierSettings fromConfig(FileConfiguration config) {
        return new RapierSettings(
                ConfigSpec.Rapier.IRON_DAMAGE.read(config),
                ConfigSpec.Rapier.DIAMOND_DAMAGE.read(config),
                ConfigSpec.Rapier.NETHERITE_DAMAGE.read(config),
                ConfigSpec.Rapier.ATTACK_SPEED.read(config),
                ConfigSpec.Rapier.FRONTAL_BONUS_ENABLED.read(config),
                ConfigSpec.Rapier.FRONTAL_BONUS_PERCENT.read(config),
                ConfigSpec.Rapier.FRONTAL_CONE_DEGREES.read(config));
    }

    public double attackDamage(RapierTier tier) {
        return switch (tier) {
            case IRON -> ironDamage;
            case DIAMOND -> diamondDamage;
            case NETHERITE -> netheriteDamage;
            case ICE -> ConfigSpec.IceRapier.MAX_DAMAGE.defaultValue();
        };
    }
}
