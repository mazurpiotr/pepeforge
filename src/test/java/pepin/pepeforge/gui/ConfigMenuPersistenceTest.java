package pepin.pepeforge.gui;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.MockedStatic;
import org.mockbukkit.mockbukkit.MockBukkit;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.ItemIds;
import pepin.pepeforge.item.ItemRegistry;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.lang.TestLanguages;
import pepin.pepeforge.util.scheduler.ScheduledTaskCompat;
import pepin.pepeforge.util.scheduler.SchedulerCompat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ConfigMenuPersistenceTest {
    @TempDir
    Path directory;

    @BeforeAll
    static void startServer() {
        MockBukkit.mock();
    }

    @AfterAll
    static void stopServer() {
        MockBukkit.unmock();
    }

    @ParameterizedTest
    @CsvSource({
            "11, true, true, false, false, false",
            "11, false, true, true, true, true",
            "11, false, false, true, true, false",
            "15, false, false, true, false, false",
            "15, true, true, false, true, false",
            "15, true, false, true, true, true"
    })
    void availabilityAndRecipeChangesSurviveDiskReload(int slot, boolean itemEnabled, boolean recipeEnabled,
            boolean expectedValue, boolean expectedItemEnabled, boolean expectedRecipeEnabled) throws Exception {
        try (Fixture fixture = new Fixture(directory, itemEnabled, recipeEnabled)) {
            String changedPath = slot == 11 ? "items.anchor.enabled" : "items.anchor.recipe_enabled";
            String unchangedPath = slot == 11 ? "items.anchor.recipe_enabled" : "items.anchor.enabled";
            fixture.enterAnchorMenu();
            Inventory editedInventory = fixture.inventory;

            fixture.click(slot);

            assertSame(editedInventory, fixture.inventory);
            FileConfiguration disk = fixture.readDisk();
            assertEquals(expectedValue, disk.getBoolean(changedPath));
            assertEquals(slot == 11 ? recipeEnabled : itemEnabled, disk.getBoolean(unchangedPath));
            assertEquals("keep this value", disk.getString("custom.setting"));
            fixture.assertAvailability(expectedItemEnabled, expectedRecipeEnabled);

            FileConfiguration previousConfig = fixture.plugin.getConfig();
            previousConfig.set(changedPath, !expectedValue);
            fixture.plugin.reloadConfig();
            assertNotSame(previousConfig, fixture.plugin.getConfig());
            assertEquals(expectedValue, fixture.plugin.getConfig().getBoolean(changedPath));

            fixture.reopenWithFreshListener();
            fixture.enterAnchorMenu();
            fixture.assertAvailability(expectedItemEnabled, expectedRecipeEnabled);
            assertEquals("keep this value", fixture.plugin.getConfig().getString("custom.setting"));
        }
    }

    @Test
    void anchorMechanicChangeSurvivesDiskReloadAndFreshMenu() throws Exception {
        try (Fixture fixture = new Fixture(directory)) {
            fixture.enterAnchorMenu();

            fixture.click(21);

            FileConfiguration disk = fixture.readDisk();
            assertEquals(14.0D, disk.getDouble("mechanics.anchor.ability_range"));
            assertEquals(4500L, disk.getLong("mechanics.anchor.ability_cooldown"));
            assertTrue(disk.getBoolean("items.anchor.enabled"));
            assertEquals("keep this value", disk.getString("custom.setting"));

            fixture.plugin.getConfig().set("mechanics.anchor.ability_range", 49.0D);
            fixture.plugin.reloadConfig();
            assertEquals(14.0D, fixture.plugin.getConfig().getDouble("mechanics.anchor.ability_range"));
            fixture.reopenWithFreshListener();
            fixture.enterAnchorMenu();
            assertTrue(fixture.inventory.getItem(21).getItemMeta().getDisplayName().contains("14.0 blocks"));
        }
    }

    private static final class Fixture implements AutoCloseable {
        private final PepeForgePlugin plugin = mock(PepeForgePlugin.class);
        private final Player player = mock(Player.class);
        private final ItemRegistry registry = mock(ItemRegistry.class);
        private final ItemFactory factory = mock(ItemFactory.class);
        private final ItemIdentificationService identification = mock(ItemIdentificationService.class);
        private final ItemAvailabilityService availability = mock(ItemAvailabilityService.class);
        private final PluginLang lang = mock(PluginLang.class);
        private final List<Runnable> pending = new ArrayList<>();
        private final MockedStatic<SchedulerCompat> scheduler = mockStatic(SchedulerCompat.class);
        private final File configFile;
        private ConfigMenuListener listener;
        private Inventory inventory = Bukkit.createInventory(null, 9);

        private Fixture(Path directory) throws Exception {
            this(directory, true, true);
        }

        private Fixture(Path directory, boolean itemEnabled, boolean recipeEnabled) throws Exception {
            configFile = directory.resolve("config.yml").toFile();
            Files.writeString(configFile.toPath(), """
                    items:
                      anchor:
                        enabled: %s
                        recipe_enabled: %s
                    mechanics:
                      anchor:
                        ability_range: 13.0
                        ability_cooldown: 4500
                    custom:
                      setting: keep this value
                    """.formatted(itemEnabled, recipeEnabled));
            setPluginField("configFile", configFile);
            when(plugin.getDataFolder()).thenReturn(directory.toFile());
            when(plugin.getLogger()).thenReturn(Logger.getLogger(ConfigMenuPersistenceTest.class.getName()));
            setPluginField("logger", Logger.getLogger(ConfigMenuPersistenceTest.class.getName()));
            doCallRealMethod().when(plugin).getConfig();
            doCallRealMethod().when(plugin).saveConfig();
            doCallRealMethod().when(plugin).reloadConfig();
            when(plugin.getResource("config.yml")).thenAnswer(call ->
                    PepeForgePlugin.class.getClassLoader().getResourceAsStream("config.yml"));
            when(player.getUniqueId()).thenReturn(UUID.randomUUID());
            when(player.isOnline()).thenReturn(true);
            when(player.hasPermission("pepeforge.config")).thenReturn(true);
            InventoryView view = mock(InventoryView.class);
            when(view.getTopInventory()).thenAnswer(call -> inventory);
            when(player.getOpenInventory()).thenReturn(view);
            doAnswer(call -> {
                listener.onClose(closeEvent());
                inventory = call.getArgument(0);
                return view;
            }).when(player).openInventory(any(Inventory.class));
            doAnswer(call -> {
                listener.onClose(closeEvent());
                inventory = Bukkit.createInventory(null, 9);
                return null;
            }).when(player).closeInventory();
            when(registry.itemIds()).thenReturn(List.of(ItemIds.ANCHOR));
            when(factory.create(ItemIds.ANCHOR)).thenAnswer(call -> new ItemStack(Material.HEAVY_CORE));
            when(identification.getItemId(any(ItemStack.class))).thenReturn(ItemIds.ANCHOR);
            when(availability.isEnabled(ItemIds.ANCHOR)).thenAnswer(call ->
                    plugin.getConfig().getBoolean("items.anchor.enabled", true));
            when(availability.isRecipeEnabled(ItemIds.ANCHOR)).thenAnswer(call ->
                    plugin.getConfig().getBoolean("items.anchor.enabled", true)
                            && plugin.getConfig().getBoolean("items.anchor.recipe_enabled", true));
            TestLanguages.answerText(lang, "en_us");
            when(lang.message(anyString())).thenAnswer(call -> call.getArgument(0));
            scheduler.when(() -> SchedulerCompat.isOwnedByCurrentRegion(any(Entity.class))).thenReturn(true);
            scheduler.when(() -> SchedulerCompat.runLaterForPlayer(
                    eq(player), eq(plugin), any(Runnable.class), any(Runnable.class), eq(1L)))
                    .thenAnswer(call -> {
                        pending.add(call.getArgument(2));
                        return (ScheduledTaskCompat) () -> { };
                    });
            listener = newListener();
            listener.open(player);
        }

        private ConfigMenuListener newListener() {
            return new ConfigMenuListener(
                    plugin, registry, factory, identification, availability, lang);
        }

        private void setPluginField(String name, Object value) throws ReflectiveOperationException {
            Field field = JavaPlugin.class.getDeclaredField(name);
            field.setAccessible(true);
            field.set(plugin, value);
        }

        private YamlConfiguration readDisk() {
            return YamlConfiguration.loadConfiguration(configFile);
        }

        private void assertAvailability(boolean itemEnabled, boolean recipeEnabled) {
            assertTrue(inventory.getItem(11).getItemMeta().getDisplayName()
                    .contains(itemEnabled ? "ENABLED" : "DISABLED"));
            assertTrue(inventory.getItem(15).getItemMeta().getDisplayName()
                    .contains(recipeEnabled ? "ENABLED" : "DISABLED"));
        }

        private void enterAnchorMenu() {
            int before = pending.size();
            click(0);
            assertEquals(before + 1, pending.size());
            pending.getLast().run();
            assertEquals(ItemIds.ANCHOR, ItemConfigMenu.getItemId(inventory));
        }

        private void click(int slot) {
            InventoryView view = mock(InventoryView.class);
            when(view.getTopInventory()).thenReturn(inventory);
            InventoryClickEvent event = mock(InventoryClickEvent.class);
            when(event.getWhoClicked()).thenReturn(player);
            when(event.getView()).thenReturn(view);
            when(event.getClickedInventory()).thenReturn(inventory);
            when(event.getCurrentItem()).thenReturn(inventory.getItem(slot));
            when(event.getSlot()).thenReturn(slot);
            when(event.isRightClick()).thenReturn(true);
            listener.onClick(event);
        }

        private InventoryCloseEvent closeEvent() {
            InventoryCloseEvent event = mock(InventoryCloseEvent.class);
            when(event.getPlayer()).thenReturn(player);
            when(event.getInventory()).thenReturn(inventory);
            return event;
        }

        private void reopenWithFreshListener() {
            listener.stop();
            listener = newListener();
            listener.open(player);
        }

        @Override
        public void close() {
            listener.stop();
            scheduler.close();
        }
    }
}
