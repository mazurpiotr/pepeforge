package pepin.pepeforge.weapons.emberfang;

import org.bukkit.configuration.file.FileConfiguration;
import pepin.pepeforge.config.setting.ConfigSpec;

public record EmberfangSettings(double fireDamage, double igniteChance, boolean twoHanded) {

    public static EmberfangSettings fromConfig(FileConfiguration config) {
        return new EmberfangSettings(ConfigSpec.Emberfang.FIRE_DAMAGE.read(config),
                ConfigSpec.Emberfang.IGNITE_CHANCE.read(config) / 100.0D,
                ConfigSpec.Emberfang.TWO_HANDED.read(config));
    }
}
