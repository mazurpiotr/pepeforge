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
    void everyMessageKeyExistsInBothBundledLanguages() {
        Set<String> english = messageKeys(TestLanguages.bundled("en_us"));
        Set<String> polish = messageKeys(TestLanguages.bundled("pl_pl"));

        assertEquals(Set.of(), difference(english, polish), "Keys missing from pl_pl.yml");
        assertEquals(Set.of(), difference(polish, english), "Keys missing from en_us.yml");
    }

    @Test
    void translatedMessagesKeepTheSamePlaceholders() {
        YamlConfiguration english = TestLanguages.bundled("en_us");
        YamlConfiguration polish = TestLanguages.bundled("pl_pl");
        List<String> mismatches = new ArrayList<>();
        for (String key : messageKeys(english)) {
            if (!polish.isString(key)) {
                continue;
            }
            Set<String> expected = placeholders(english.getString(key, ""));
            Set<String> actual = placeholders(polish.getString(key, ""));
            if (!expected.equals(actual)) {
                mismatches.add(key + ": en_us " + expected + ", pl_pl " + actual);
            }
        }

        assertTrue(mismatches.isEmpty(), String.join("\n", mismatches));
    }

    private static Set<String> messageKeys(YamlConfiguration language) {
        ConfigurationSection messages = language.getConfigurationSection("messages");
        Set<String> keys = new TreeSet<>();
        if (messages == null) {
            return keys;
        }
        for (String key : messages.getKeys(true)) {
            if (!messages.isConfigurationSection(key)) {
                keys.add("messages." + key);
            }
        }
        return keys;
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
