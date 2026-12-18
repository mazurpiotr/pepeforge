package pepin.pepeforge.lang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class LangKeyParityTest {

    private static final Pattern PLACEHOLDER = Pattern.compile("\\{[a-z_]+}");

    @Test
    void everyMessageKeyExistsInEveryBundledLanguage() {
        Set<String> reference = messageKeys(TestLanguages.bundled(BundledLanguages.DEFAULT));
        for (String language : otherLanguages()) {
            Set<String> keys = messageKeys(TestLanguages.bundled(language));
            assertEquals(Set.of(), difference(reference, keys), "Keys missing from " + language + ".yml");
            assertEquals(Set.of(), difference(keys, reference),
                    "Keys missing from " + BundledLanguages.DEFAULT + ".yml");
        }
    }

    @Test
    void translatedMessagesKeepTheSamePlaceholders() {
        YamlConfiguration reference = TestLanguages.bundled(BundledLanguages.DEFAULT);
        List<String> mismatches = new ArrayList<>();
        for (String language : otherLanguages()) {
            YamlConfiguration translation = TestLanguages.bundled(language);
            for (String key : messageKeys(reference)) {
                Set<String> expected = placeholders(texts(reference, key).getFirst());
                for (String text : texts(translation, key)) {
                    Set<String> actual = placeholders(text);
                    if (!expected.equals(actual)) {
                        mismatches.add(key + ": " + BundledLanguages.DEFAULT + " " + expected + ", " + language + " "
                                + actual);
                    }
                }
            }
        }

        assertTrue(mismatches.isEmpty(), String.join("\n", mismatches));
    }

    @Test
    void pluralMessagesDefineExactlyTheCategoriesOfTheirLanguage() {
        List<String> mismatches = new ArrayList<>();
        for (String language : BundledLanguages.ids()) {
            YamlConfiguration translation = TestLanguages.bundled(language);
            Set<String> expected = new TreeSet<>();
            PluralRules.categories(language).forEach(category -> expected.add(category.key()));
            for (String key : messageKeys(translation)) {
                ConfigurationSection forms = translation.getConfigurationSection(key);
                if (forms != null && !new TreeSet<>(forms.getKeys(false)).equals(expected)) {
                    mismatches.add(language + " " + key + ": " + forms.getKeys(false) + ", expected " + expected);
                }
            }
        }

        assertTrue(mismatches.isEmpty(), String.join("\n", mismatches));
    }

    private static List<String> otherLanguages() {
        return BundledLanguages.ids().stream().filter(id -> !id.equals(BundledLanguages.DEFAULT)).toList();
    }

    private static Set<String> messageKeys(YamlConfiguration language) {
        ConfigurationSection messages = language.getConfigurationSection("messages");
        Set<String> keys = new TreeSet<>();
        if (messages == null) {
            return keys;
        }
        Set<String> pluralSections = new TreeSet<>();
        for (String key : messages.getKeys(true)) {
            if (pluralSections.stream().anyMatch(section -> key.startsWith(section + "."))) {
                continue;
            }
            ConfigurationSection section = messages.getConfigurationSection(key);
            if (section == null) {
                keys.add("messages." + key);
            } else if (PluralForms.isPluralSection(section)) {
                // A message split into plural forms counts as one key, whichever forms its language needs.
                pluralSections.add(key);
                keys.add("messages." + key);
            }
        }
        return keys;
    }

    /** The plain message, or every plural form of it with {@code other} first. */
    private static List<String> texts(YamlConfiguration language, String key) {
        ConfigurationSection forms = language.getConfigurationSection(key);
        if (forms == null) {
            return List.of(language.getString(key, ""));
        }
        List<String> texts = new ArrayList<>();
        texts.add(forms.getString(PluralCategory.OTHER.key(), ""));
        for (String form : forms.getKeys(false)) {
            texts.add(forms.getString(form, ""));
        }
        return texts;
    }

    private static Set<String> difference(Set<String> left, Set<String> right) {
        Set<String> result = new TreeSet<>(left);
        result.removeAll(right);
        return result;
    }

    private static Set<String> placeholders(String text) {
        Set<String> found = new TreeSet<>();
        Matcher matcher = PLACEHOLDER.matcher(text);
        while (matcher.find()) {
            found.add(matcher.group());
        }
        return found;
    }
}
