package pepin.pepeforge.lang;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

import org.bukkit.configuration.file.YamlConfiguration;
import pepin.pepeforge.util.ColorUtil;

/** Loads the bundled language files for tests that mock {@link PluginLang}. */
public final class TestLanguages {

    private TestLanguages() {
    }

    public static YamlConfiguration bundled(String language) {
        String resource = "lang/" + language + ".yml";
        try (InputStream stream = TestLanguages.class.getClassLoader().getResourceAsStream(resource)) {
            if (stream == null) {
                throw new IllegalArgumentException("Missing bundled language file " + resource);
            }
            return YamlConfiguration.loadConfiguration(new InputStreamReader(stream, StandardCharsets.UTF_8));
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    /**
     * Makes {@code lang.text(path)} and {@code lang.pluralText(path, count)} answer with the bundled, colored
     * text, or the path when missing, and {@code lang.language()} with the language.
     */
    public static PluginLang answerText(PluginLang lang, String language) {
        YamlConfiguration messages = bundled(language);
        when(lang.language()).thenReturn(language);
        when(lang.text(anyString())).thenAnswer(call -> {
            String path = call.getArgument(0);
            return ColorUtil.translate(messages.getString(path, path));
        });
        when(lang.pluralText(anyString(), any(BigDecimal.class))).thenAnswer(call -> {
            String path = call.getArgument(0);
            String text = PluralForms.find(messages, path, PluralRules.select(language, call.getArgument(1)));
            return ColorUtil.translate(text != null ? text : path);
        });
        return lang;
    }
}
