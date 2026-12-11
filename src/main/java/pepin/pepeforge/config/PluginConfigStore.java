package pepin.pepeforge.config;

import org.bukkit.configuration.file.YamlConfiguration;
import org.jspecify.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.function.Supplier;
import java.util.logging.Logger;

/**
 * Owns strict loading of {@code config.yml} and the recovery files offered to administrators.
 *
 * <p>{@code config.yml} itself is only written by the plugin after a successful load. On a load failure the
 * store writes {@value #DEFAULT_COPY_FILE} with the bundled defaults; after every successful load and save,
 * {@value #LAST_GOOD_FILE} keeps a byte-for-byte copy of the configuration that was accepted.
 */
public final class PluginConfigStore {

    public static final String CONFIG_FILE = "config.yml";
    public static final String DEFAULT_COPY_FILE = "config.default.yml";
    public static final String LAST_GOOD_FILE = "config.last-good.yml";

    private final Path configFile;
    private final Path defaultCopyFile;
    private final Path lastGoodFile;
    private final Supplier<@Nullable InputStream> bundledConfig;
    private final Logger logger;

    public PluginConfigStore(Path dataFolder, Supplier<@Nullable InputStream> bundledConfig, Logger logger) {
        this.configFile = dataFolder.resolve(CONFIG_FILE);
        this.defaultCopyFile = dataFolder.resolve(DEFAULT_COPY_FILE);
        this.lastGoodFile = dataFolder.resolve(LAST_GOOD_FILE);
        this.bundledConfig = bundledConfig;
        this.logger = logger;
    }

    public Path configFile() {
        return configFile;
    }

    /**
     * Parses {@code config.yml} with the bundled configuration as defaults. Never writes any file.
     */
    public YamlConfiguration load() throws ConfigLoadException {
        YamlConfiguration configuration = StrictYamlLoader.load(configFile);
        byte @Nullable [] bundled = readBundledConfig();
        if (bundled != null) {
            configuration.setDefaults(YamlConfiguration.loadConfiguration(new InputStreamReader(
                    new ByteArrayInputStream(bundled), StandardCharsets.UTF_8)));
        }
        return configuration;
    }

    /**
     * Stores the current {@code config.yml} as the last configuration that loaded successfully.
     */
    public void rememberLastGood() {
        try {
            copyIfDifferent(Files.readAllBytes(configFile), lastGoodFile);
        } catch (IOException exception) {
            logger.warning("Could not update " + LAST_GOOD_FILE + ": " + exception.getMessage());
        }
    }

    /**
     * Logs a load failure together with the recovery files available to the administrator.
     *
     * @param outcome what happened to the plugin and what the administrator should do next
     */
    public void reportLoadFailure(ConfigLoadException failure, String outcome) {
        boolean defaultCopyAvailable = writeDefaultCopy();
        StringBuilder message = new StringBuilder()
                .append("Could not load ").append(failure.file()).append(". The file was left unchanged. ")
                .append(outcome).append('\n')
                .append(failure.describe());
        if (defaultCopyAvailable || Files.isRegularFile(lastGoodFile)) {
            message.append("\nRecovery files in ").append(configFile.getParent()).append(':');
            if (defaultCopyAvailable) {
                message.append("\n- ").append(DEFAULT_COPY_FILE).append(": default settings of this plugin version");
            }
            if (Files.isRegularFile(lastGoodFile)) {
                message.append("\n- ").append(LAST_GOOD_FILE)
                        .append(": the last configuration that loaded successfully");
            }
        }
        logger.severe(message.toString());
    }

    private boolean writeDefaultCopy() {
        try {
            byte @Nullable [] bundled = readBundledConfig();
            if (bundled == null) {
                return false;
            }
            copyIfDifferent(bundled, defaultCopyFile);
            return true;
        } catch (IOException | UncheckedIOException exception) {
            logger.warning("Could not write " + DEFAULT_COPY_FILE + ": " + exception.getMessage());
            return false;
        }
    }

    private byte @Nullable [] readBundledConfig() {
        try (InputStream stream = bundledConfig.get()) {
            return stream == null ? null : stream.readAllBytes();
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not read the bundled " + CONFIG_FILE, exception);
        }
    }

    private static void copyIfDifferent(byte[] content, Path target) throws IOException {
        if (Files.isRegularFile(target) && Arrays.equals(Files.readAllBytes(target), content)) {
            return;
        }
        Files.write(target, content);
    }
}
