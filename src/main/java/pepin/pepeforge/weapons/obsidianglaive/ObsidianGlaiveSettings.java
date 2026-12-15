package pepin.pepeforge.weapons.obsidianglaive;

import org.bukkit.configuration.file.FileConfiguration;
import pepin.pepeforge.config.setting.ConfigSpec;

public record ObsidianGlaiveSettings(double damage, boolean stabEnabled, boolean stabLiftEnabled,
        boolean twoHanded) {

    public static final ObsidianGlaiveSettings DEFAULTS = new ObsidianGlaiveSettings(
            ConfigSpec.ObsidianGlaive.DAMAGE.defaultValue(), ConfigSpec.ObsidianGlaive.STAB_ENABLED.defaultValue(),
            ConfigSpec.ObsidianGlaive.STAB_LIFT_ENABLED.defaultValue(), ConfigSpec.ObsidianGlaive.TWO_HANDED.defaultValue());

    public static ObsidianGlaiveSettings fromConfig(FileConfiguration config) {
        return new ObsidianGlaiveSettings(ConfigSpec.ObsidianGlaive.DAMAGE.read(config),
                ConfigSpec.ObsidianGlaive.STAB_ENABLED.read(config),
                ConfigSpec.ObsidianGlaive.STAB_LIFT_ENABLED.read(config),
                ConfigSpec.ObsidianGlaive.TWO_HANDED.read(config));
    }
}
