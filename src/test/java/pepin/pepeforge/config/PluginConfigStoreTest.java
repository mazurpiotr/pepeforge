package pepin.pepeforge.config;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PluginConfigStoreTest {

    private static final String BUNDLED = "language: en_us\nitems:\n  katana:\n    enabled: true\n";
    private static final String TAB_INDENTED = "items:\n  katana:\n\tenabled: false\n";

    @TempDir
    Path dataFolder;

    private final List<LogRecord> records = new ArrayList<>();

    @Test
    void validFileLoadsWithBundledDefaultsAndWritesNothing() throws Exception {
        Path config = Files.writeString(dataFolder.resolve("config.yml"), "items:\n  katana:\n    enabled: false\n");

        YamlConfiguration loaded = store().load();

        assertFalse(loaded.getBoolean("items.katana.enabled"));
        assertEquals("en_us", loaded.getString("language"));
        assertFalse(Files.exists(dataFolder.resolve(PluginConfigStore.DEFAULT_COPY_FILE)));
        assertFalse(Files.exists(dataFolder.resolve(PluginConfigStore.LAST_GOOD_FILE)));
        assertEquals("items:\n  katana:\n    enabled: false\n", Files.readString(config));
    }

    @Test
    void invalidFileThrowsAndLeavesTheFileUnchanged() throws IOException {
        Path config = Files.writeString(dataFolder.resolve("config.yml"), TAB_INDENTED);
        byte[] before = Files.readAllBytes(config);

        ConfigLoadException failure = assertThrows(ConfigLoadException.class, () -> store().load());

        assertEquals(3, failure.tabIndentedLine());
        assertTrue(failure.describe().contains("line 3 is indented with a tab"));
        assertArrayEquals(before, Files.readAllBytes(config));
    }

    @Test
    void failureReportWritesDefaultCopyAndNamesRecoveryFiles() throws Exception {
        Path config = Files.writeString(dataFolder.resolve("config.yml"), "items:\n  katana:\n    enabled: false\n");
        PluginConfigStore store = store();
        store.load();
        store.rememberLastGood();
        String lastGood = Files.readString(config);
        Files.writeString(config, TAB_INDENTED);
        byte[] broken = Files.readAllBytes(config);

        ConfigLoadException failure = assertThrows(ConfigLoadException.class, store::load);
        store.reportLoadFailure(failure, "The reload was aborted.");

        assertArrayEquals(broken, Files.readAllBytes(config));
        assertEquals(BUNDLED, Files.readString(dataFolder.resolve(PluginConfigStore.DEFAULT_COPY_FILE)));
        assertEquals(lastGood, Files.readString(dataFolder.resolve(PluginConfigStore.LAST_GOOD_FILE)));
        LogRecord report = records.getLast();
        assertEquals(Level.SEVERE, report.getLevel());
        assertTrue(report.getMessage().contains("The file was left unchanged. The reload was aborted."));
        assertTrue(report.getMessage().contains("Hint: line 3"));
        assertTrue(report.getMessage().contains(PluginConfigStore.DEFAULT_COPY_FILE));
        assertTrue(report.getMessage().contains(PluginConfigStore.LAST_GOOD_FILE));
    }

    @Test
    void tabInsideAValueIsNotReportedAsIndentation() {
        assertNull(StrictYamlLoader.firstTabIndentedLine("key: \"a\tb\"\n  nested: 1\n"));
        assertEquals(2, StrictYamlLoader.firstTabIndentedLine("root:\n \tchild: 1\n"));
    }

    private PluginConfigStore store() {
        Logger logger = Logger.getAnonymousLogger();
        logger.setUseParentHandlers(false);
        logger.addHandler(new Handler() {
            @Override
            public void publish(LogRecord record) {
                records.add(record);
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        });
        return new PluginConfigStore(dataFolder,
                () -> new ByteArrayInputStream(BUNDLED.getBytes(StandardCharsets.UTF_8)), logger);
    }
}
