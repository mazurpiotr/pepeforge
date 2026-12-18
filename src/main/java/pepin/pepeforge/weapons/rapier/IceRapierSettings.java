package pepin.pepeforge.weapons.rapier;

import org.bukkit.configuration.file.FileConfiguration;
import pepin.pepeforge.config.setting.ConfigSpec;

public record IceRapierSettings(double minDamage, double maxDamage, int maxDurability, int freezeTicks,
        boolean hitSound) {

    public static IceRapierSettings fromConfig(FileConfiguration config) {
        double minimum = ConfigSpec.IceRapier.MIN_DAMAGE.read(config);
        double maximum = Math.max(minimum, ConfigSpec.IceRapier.MAX_DAMAGE.read(config));
        return new IceRapierSettings(minimum, maximum,
                ConfigSpec.IceRapier.MAX_DURABILITY.readInt(config),
                ConfigSpec.IceRapier.FREEZE_TICKS.readInt(config),
                ConfigSpec.IceRapier.HIT_SOUND.read(config));
    }

    public double attackDamage(int damage, int durability) {
        double remaining = 1.0D - Math.max(0, damage) / (double) Math.max(1, durability);
        return minDamage + (maxDamage - minDamage) * Math.max(0.0D, Math.min(1.0D, remaining));
    }
}
