package pepin.pepeforge.lang;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import org.bukkit.configuration.ConfigurationSection;
import org.jspecify.annotations.Nullable;

/**
 * Reads a message that may be split into plural forms ({@code one}, {@code few}, {@code many}, {@code other}).
 * A plain string is still accepted and used for every number, so older custom language files keep working.
 */
public final class PluralForms {

    private static final Set<String> KEYS = Arrays.stream(PluralCategory.values())
            .map(PluralCategory::key)
            .collect(Collectors.toUnmodifiableSet());

    private PluralForms() {
    }

    /**
     * The form of {@code path} for the category, its {@code other} form when that form is missing, or a plain
     * string at {@code path}; {@code null} when the file defines none of these.
     */
    public static @Nullable String find(ConfigurationSection root, String path, PluralCategory category) {
        Object node = root.get(path);
        if (node instanceof String text) {
            return text;
        }
        if (node instanceof ConfigurationSection forms) {
            String form = ownString(forms, category.key());
            return form != null ? form : ownString(forms, PluralCategory.OTHER.key());
        }
        return null;
    }

    /** Whether the section holds plural forms: only category keys, including {@code other}. */
    public static boolean isPluralSection(ConfigurationSection section) {
        Set<String> keys = section.getKeys(false);
        return keys.contains(PluralCategory.OTHER.key()) && KEYS.containsAll(keys);
    }

    private static @Nullable String ownString(ConfigurationSection forms, String key) {
        // Ignore defaults so a partly translated section does not borrow a form from the English file.
        return forms.contains(key, true) ? forms.getString(key) : null;
    }
}
