package pepin.pepeforge.tools.chisel;

import java.util.Objects;

import org.bukkit.configuration.file.FileConfiguration;

public record ChiselSettings(ChiselProtectionEvent protectionEvent) {
    public static final String PROTECTION_EVENT_CONFIG_PATH = "mechanics.chisel.protection_event";
    public static final ChiselProtectionEvent DEFAULT_PROTECTION_EVENT = ChiselProtectionEvent.PLACE;

    public ChiselSettings {
        Objects.requireNonNull(protectionEvent);
    }

    public static ChiselSettings fromConfig(FileConfiguration config) {
        return new ChiselSettings(ChiselProtectionEvent.parse(
                config.getString(PROTECTION_EVENT_CONFIG_PATH, DEFAULT_PROTECTION_EVENT.name())));
    }
}
