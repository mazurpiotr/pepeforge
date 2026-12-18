package pepin.pepeforge.lang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

class BundledLanguagesTest {

    private static final Path LANG_DIRECTORY = Path.of("src/main/resources/lang");

    @Test
    void indexListsTheDefaultLanguage() {
        assertTrue(BundledLanguages.ids().contains(BundledLanguages.DEFAULT));
    }

    @Test
    void indexMatchesTheBundledLanguageFiles() throws IOException {
        Set<String> files = new TreeSet<>();
        try (Stream<Path> paths = Files.list(LANG_DIRECTORY)) {
            paths.map(path -> path.getFileName().toString())
                    .filter(name -> name.endsWith(".yml"))
                    .forEach(name -> files.add(name.substring(0, name.length() - ".yml".length())));
        }

        assertEquals(files, new TreeSet<>(BundledLanguages.ids()),
                "lang/languages.txt must list exactly the lang/*.yml files");
    }
}
