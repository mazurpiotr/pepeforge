package pepin.pepeforge.config;

import org.jspecify.annotations.Nullable;

import java.nio.file.Path;

/**
 * Signals that a YAML file could not be read or parsed. The file on disk is never modified when this is thrown.
 */
public final class ConfigLoadException extends Exception {

    private final Path file;
    private final String detail;
    private final @Nullable Integer tabIndentedLine;

    ConfigLoadException(Path file, String detail, @Nullable Integer tabIndentedLine, Throwable cause) {
        super("Could not load " + file + ": " + detail, cause);
        this.file = file;
        this.detail = detail;
        this.tabIndentedLine = tabIndentedLine;
    }

    public Path file() {
        return file;
    }

    /**
     * Returns the reader or parser message, including the position reported by the YAML parser when available.
     */
    public String detail() {
        return detail;
    }

    /**
     * Returns the first 1-based line whose indentation contains a tab, or {@code null} if there is none.
     */
    public @Nullable Integer tabIndentedLine() {
        return tabIndentedLine;
    }

    /**
     * Returns a multi-line, administrator-facing description of the failure.
     */
    public String describe() {
        StringBuilder description = new StringBuilder();
        if (tabIndentedLine != null) {
            description.append("Hint: line ").append(tabIndentedLine)
                    .append(" is indented with a tab; YAML allows only spaces for indentation.\n");
        }
        description.append("Parser error: ").append(detail);
        return description.toString();
    }
}
