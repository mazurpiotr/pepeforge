package pepin.pepeforge;

import org.bukkit.Server;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.PluginManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pepin.pepeforge.command.InactivePepeForgeCommand;
import pepin.pepeforge.config.PluginConfigStore;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.module.ItemModule;
import pepin.pepeforge.stats.StatisticsManager;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PluginConfigLifecycleTest {

    private static final String BUNDLED = "language: en_us\nitems:\n  katana:\n    enabled: true\n";
    private static final String VALID = "items:\n  katana:\n    enabled: false\n";
    private static final String INVALID = "items:\n  katana:\n\tenabled: false\n";
    private static final String CHANGED = "items:\n  katana:\n    enabled: true\n";

    @TempDir
    Path dataFolder;

    @Test
    void invalidConfigOnStartupDisablesThePluginWithoutRewritingTheFile() throws Exception {
        Path config = Files.writeString(dataFolder.resolve("config.yml"), INVALID);
        byte[] before = Files.readAllBytes(config);
        PepeForgePlugin plugin = plugin();
        doNothing().when(plugin).saveDefaultConfig();
        Server server = mock(Server.class);
        PluginManager pluginManager = mock(PluginManager.class);
        when(server.getPluginManager()).thenReturn(pluginManager);
        doReturn(server).when(plugin).getServer();

        plugin.onEnable();

        verify(pluginManager).disablePlugin(plugin);
        assertArrayEquals(before, Files.readAllBytes(config));
        assertEquals(BUNDLED, Files.readString(dataFolder.resolve(PluginConfigStore.DEFAULT_COPY_FILE)));
    }

    @Test
    void invalidConfigOnReloadKeepsTheActiveConfigAndBlocksWrites() throws Exception {
        Path config = Files.writeString(dataFolder.resolve("config.yml"), VALID);
        PepeForgePlugin plugin = plugin();
        plugin.reloadConfig();
        FileConfiguration active = plugin.getConfig();
        Files.writeString(config, INVALID);
        byte[] before = Files.readAllBytes(config);
        PluginLang lang = mock(PluginLang.class);
        when(lang.message(anyString())).thenAnswer(call -> call.getArgument(0));
        set(plugin, "lang", lang);

        assertEquals(ReloadResult.CONFIG_INVALID, plugin.reloadPlugin());

        assertSame(active, plugin.getConfig());
        plugin.getConfig().set("items.katana.enabled", true);
        plugin.saveConfig();
        assertArrayEquals(before, Files.readAllBytes(config));

        Player player = mock(Player.class);
        plugin.openConfigMenu(player);
        verify(player).sendMessage("messages.config.config_invalid");
    }

    @Test
    void reloadConfigKeepsThePreviousConfigWhenTheFileIsInvalid() throws Exception {
        Path config = Files.writeString(dataFolder.resolve("config.yml"), VALID);
        PepeForgePlugin plugin = plugin();
        plugin.reloadConfig();
        FileConfiguration active = plugin.getConfig();
        Files.writeString(config, INVALID);

        plugin.reloadConfig();

        assertSame(active, plugin.getConfig());
        assertFalse(plugin.getConfig().getBoolean("items.katana.enabled"));
        assertTrue(Files.exists(dataFolder.resolve(PluginConfigStore.DEFAULT_COPY_FILE)));
    }

    @Test
    void failingModuleDisableDoesNotSkipLaterModulesOrStatisticsFlush() throws Exception {
        PepeForgePlugin plugin = plugin();
        ItemModule failing = mock(ItemModule.class);
        doThrow(new IllegalPluginAccessException("disabled")).when(failing).onDisable();
        ItemModule later = mock(ItemModule.class);
        StatisticsManager stats = mock(StatisticsManager.class);
        set(plugin, "modules", List.of(failing, later));
        set(plugin, "statsManager", stats);

        assertDoesNotThrow(plugin::onDisable);

        verify(later).onDisable();
        verify(stats).forceSave();
    }

    @Test
    void preparationFailureKeepsTheRuntimeAndBlocksWritesToTheNewFile() throws Exception {
        Path config = Files.writeString(dataFolder.resolve("config.yml"), VALID);
        PepeForgePlugin plugin = plugin();
        plugin.reloadConfig();
        FileConfiguration active = plugin.getConfig();
        ItemModule module = mock(ItemModule.class);
        set(plugin, "modules", List.of(module));
        set(plugin, "lang", messageKeys());
        Files.writeString(config, CHANGED);
        doThrow(new IllegalArgumentException("Missing item text template")).when(plugin).prepareRuntime();

        assertEquals(ReloadResult.VALIDATION_FAILED, plugin.reloadPlugin());

        verify(plugin, never()).stopRuntime(anyBoolean());
        verify(module, never()).onDisable();
        assertSame(active, plugin.getConfig());
        plugin.saveConfig();
        assertEquals(CHANGED, Files.readString(config));
        Player player = mock(Player.class);
        plugin.openConfigMenu(player);
        verify(player).sendMessage("messages.config.config_rejected");
    }

    @Test
    void startFailureRestartsThePreviousConfigurationWithoutRecordingTheNewOne() throws Exception {
        Path config = Files.writeString(dataFolder.resolve("config.yml"), VALID);
        PepeForgePlugin plugin = plugin();
        plugin.reloadConfig();
        FileConfiguration active = plugin.getConfig();
        Files.writeString(config, CHANGED);
        doReturn(mock(PepeForgePlugin.PreparedRuntime.class)).when(plugin).prepareRuntime();
        doNothing().when(plugin).stopRuntime(anyBoolean());
        doThrow(new IllegalStateException("module failed")).doNothing().when(plugin).startRuntime(any());

        assertEquals(ReloadResult.ROLLED_BACK, plugin.reloadPlugin());

        verify(plugin, times(2)).startRuntime(any());
        verify(plugin, times(2)).stopRuntime(false);
        assertSame(active, plugin.getConfig());
        assertEquals(CHANGED, Files.readString(config));
        assertFalse(Files.exists(dataFolder.resolve(PluginConfigStore.LAST_GOOD_FILE)));
    }

    @Test
    void failedRollbackLeavesOnlyReloadAvailableUntilAReloadSucceeds() throws Exception {
        Path config = Files.writeString(dataFolder.resolve("config.yml"), VALID);
        PepeForgePlugin plugin = plugin();
        plugin.reloadConfig();
        set(plugin, "lang", messageKeys());
        PluginCommand command = mock(PluginCommand.class);
        doReturn(command).when(plugin).getCommand("pepeforge");
        doReturn(mock(PepeForgePlugin.PreparedRuntime.class)).when(plugin).prepareRuntime();
        doNothing().when(plugin).stopRuntime(anyBoolean());
        doThrow(new IllegalStateException("platform mismatch")).when(plugin).startRuntime(any());

        assertEquals(ReloadResult.FAILED, plugin.reloadPlugin());

        verify(plugin, times(3)).stopRuntime(false);
        verify(command).setExecutor(any(InactivePepeForgeCommand.class));
        verify(command).setTabCompleter(any(InactivePepeForgeCommand.class));

        Files.writeString(config, CHANGED);
        doNothing().when(plugin).startRuntime(any());

        assertEquals(ReloadResult.RELOADED, plugin.reloadPlugin());

        assertTrue(plugin.getConfig().getBoolean("items.katana.enabled"));
        assertEquals(Files.readString(config),
                Files.readString(dataFolder.resolve(PluginConfigStore.LAST_GOOD_FILE)));
        Player player = mock(Player.class);
        plugin.openConfigMenu(player);
        verify(player, never()).sendMessage(anyString());
    }

    @Test
    void failingModuleEnableLeavesEveryStartedModuleForTeardown() throws Exception {
        PepeForgePlugin plugin = plugin();
        ItemModule first = mock(ItemModule.class);
        ItemModule failing = mock(ItemModule.class);
        doThrow(new IllegalStateException("recipe error")).when(failing).onEnable();
        ItemModule never = mock(ItemModule.class);

        assertThrows(IllegalStateException.class, () -> plugin.enableModules(List.of(first, failing, never)));
        plugin.onDisable();

        verify(first).onDisable();
        verify(failing).onDisable();
        verify(never, never()).onEnable();
        verify(never, never()).onDisable();
    }

    @Test
    void startupFailureDisablesThePluginWithoutWritingTheConfig() throws Exception {
        Path config = Files.writeString(dataFolder.resolve("config.yml"), VALID);
        PepeForgePlugin plugin = plugin();
        doNothing().when(plugin).saveDefaultConfig();
        doReturn(new PluginDescriptionFile("PepeForge", "test", PepeForgePlugin.class.getName()))
                .when(plugin).getDescription();
        Server server = mock(Server.class);
        PluginManager pluginManager = mock(PluginManager.class);
        when(server.getPluginManager()).thenReturn(pluginManager);
        doReturn(server).when(plugin).getServer();
        doThrow(new NoClassDefFoundError("net/md_5/bungee/api/chat/BaseComponent")).when(plugin).prepareRuntime();

        plugin.onEnable();

        verify(pluginManager).disablePlugin(plugin);
        verify(plugin, never()).startRuntime(any());
        assertEquals(VALID, Files.readString(config));
    }

    private static PluginLang messageKeys() {
        PluginLang lang = mock(PluginLang.class);
        when(lang.message(anyString())).thenAnswer(call -> call.getArgument(0));
        return lang;
    }

    private PepeForgePlugin plugin() throws ReflectiveOperationException {
        PepeForgePlugin plugin = mock(PepeForgePlugin.class, CALLS_REAL_METHODS);
        Logger logger = Logger.getLogger("PluginConfigLifecycleTest");
        doReturn(logger).when(plugin).getLogger();
        doReturn(dataFolder.toFile()).when(plugin).getDataFolder();
        doAnswer(call -> new ByteArrayInputStream(BUNDLED.getBytes(StandardCharsets.UTF_8)))
                .when(plugin).getResource("config.yml");
        // Mocks skip field initializers, so provide the state a constructed plugin would have.
        set(plugin, "reloading", new AtomicBoolean());
        return plugin;
    }

    private static void set(PepeForgePlugin plugin, String name, Object value) throws ReflectiveOperationException {
        Field field = PepeForgePlugin.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(plugin, value);
    }
}
