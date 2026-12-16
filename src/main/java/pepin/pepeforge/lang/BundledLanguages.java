package pepin.pepeforge.lang;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Language codes shipped in the plugin JAR, listed in {@code lang/languages.txt}. */
public final class BundledLanguages {

    /** Language used as the fallback for missing keys and unsupported settings. */
    public static final String DEFAULT = "en_us";

    private static final String INDEX_RESOURCE = "lang/languages.txt";
    private static final List<String> IDS = load();

    private BundledLanguages() {
    }

    /** Returns the bundled language codes in index order; {@link #DEFAULT} is always present. */
    public static List<String> ids() {
        return IDS;
    }

    private static List<String> load() {
        try (InputStream stream = BundledLanguages.class.getClassLoader().getResourceAsStream(INDEX_RESOURCE)) {
            if (stream == null) {
                throw new IllegalStateException("Missing bundled resource " + INDEX_RESOURCE);
            }
            Set<String> ids = new LinkedHashSet<>();
            for (String line : new String(stream.readAllBytes(), StandardCharsets.UTF_8).split("\\R")) {
                String id = line.trim().toLowerCase(Locale.ROOT);
                if (!id.isEmpty() && !id.startsWith("#") && !ids.add(id)) {
                    throw new IllegalStateException("Duplicate language '" + id + "' in " + INDEX_RESOURCE);
                }
            }
            if (!ids.contains(DEFAULT)) {
                throw new IllegalStateException(INDEX_RESOURCE + " must list " + DEFAULT);
            }
            return List.copyOf(ids);
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not read " + INDEX_RESOURCE, exception);
        }
    }
}
