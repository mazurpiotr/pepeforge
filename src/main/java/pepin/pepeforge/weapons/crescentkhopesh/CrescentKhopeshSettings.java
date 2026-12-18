package pepin.pepeforge.weapons.crescentkhopesh;

import java.util.Objects;
import org.bukkit.configuration.file.FileConfiguration;
import pepin.pepeforge.config.setting.ConfigSpec;

public record CrescentKhopeshSettings(int hitsRequired, MoonstrikeMode mode, double shieldLimit,
        double waveRange, double waveWidth, double waveSpeed,
        double sweepRange, double sweepWidth) {
    public CrescentKhopeshSettings {
        Objects.requireNonNull(mode);
    }

    public static CrescentKhopeshSettings fromConfig(FileConfiguration config) {
        return new CrescentKhopeshSettings(
                ConfigSpec.CrescentKhopesh.HITS_REQUIRED.readInt(config),
                MoonstrikeMode.parse(config.getString(ConfigSpec.CrescentKhopesh.MOONSTRIKE_MODE.path(),
                        ConfigSpec.CrescentKhopesh.MOONSTRIKE_MODE.defaultValue())),
                ConfigSpec.CrescentKhopesh.SHIELD_ABSORPTION.read(config),
                ConfigSpec.CrescentKhopesh.WAVE_RANGE.read(config),
                ConfigSpec.CrescentKhopesh.WAVE_WIDTH.read(config),
                ConfigSpec.CrescentKhopesh.WAVE_SPEED.read(config),
                ConfigSpec.CrescentKhopesh.SWEEP_RANGE.read(config),
                ConfigSpec.CrescentKhopesh.SWEEP_WIDTH.read(config));
    }
}
