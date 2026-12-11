package pepin.pepeforge.config;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Loads YAML files without Bukkit's silent fallback to an empty configuration.
 *
 * <p>{@link YamlConfiguration#loadConfiguration(java.io.File)} logs parse errors and returns an empty
 * configuration, which callers can then save over the original file. This loader throws instead.
 */
public final class StrictYamlLoader {

    private StrictYamlLoader() {
    }

    public static YamlConfiguration load(Path file) throws ConfigLoadException {
        String content;
        try {
            content = Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new ConfigLoadException(file, String.valueOf(exception.getMessage()), null, exception);
        }

        YamlConfiguration configuration = new YamlConfiguration();
        try {
            configuration.loadFromString(content);
        } catch (InvalidConfigurationException exception) {
            Throwable cause = exception.getCause();
            String detail = cause != null && cause.getMessage() != null
                    ? cause.getMessage()
                    : String.valueOf(exception.getMessage());
            throw new ConfigLoadException(file, detail, firstTabIndentedLine(content), exception);
        }
        return configuration;
    }

    static @Nullable Integer firstTabIndentedLine(String content) {
        String[] lines = content.split("\\R", -1);
        for (int index = 0; index < lines.length; index++) {
            String line = lines[index];
            for (int position = 0; position < line.length(); position++) {
                char character = line.charAt(position);
                if (character == '\t') {
                    return index + 1;
                }
                if (character != ' ') {
                    break;
                }
            }
        }
        return null;
    }
}
