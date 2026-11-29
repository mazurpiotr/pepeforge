package pepin.pepeforge.weapons.emberfang;

import org.bukkit.configuration.file.FileConfiguration;

public record EmberfangSettings(double fireDamage) {
    public static final String FIRE_DAMAGE_CONFIG_PATH = "mechanics.emberfang.fire_damage";
    public static final double DEFAULT_FIRE_DAMAGE = 4.0D;
    public static final double MIN_FIRE_DAMAGE = 0.0D;
    public static final double GUI_MAX_FIRE_DAMAGE = 6.0D;
    public static final double FIRE_DAMAGE_STEP = 0.5D;

    public static EmberfangSettings fromConfig(FileConfiguration config) {
        double value = config.getDouble(FIRE_DAMAGE_CONFIG_PATH, DEFAULT_FIRE_DAMAGE);
        return new EmberfangSettings(Double.isFinite(value) ? Math.max(MIN_FIRE_DAMAGE, value) : DEFAULT_FIRE_DAMAGE);
    }
}
