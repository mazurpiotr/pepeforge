package pepin.pepeforge.gui;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.config.setting.ConfigSpec;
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

class FamilyConfigMenuTest {

    private PepeForgePlugin plugin;
    private ItemFactory factory;
    private ItemRegistry registry;
    private ItemAvailabilityService availability;
    private ItemIdentificationService identification;
    private Player player;
    private YamlConfiguration config;
    private PluginLang polish;
    private ConfigMenuListener listener;
    private Inventory inventory;

    @BeforeAll
    static void startServer() {
        MockBukkit.mock();
    }

    @AfterAll
    static void stopServer() {
        MockBukkit.unmock();
    }

    @BeforeEach
    void setup() {
        plugin = mock(PepeForgePlugin.class);
        factory = mock(ItemFactory.class);
        registry = mock(ItemRegistry.class);
        availability = mock(ItemAvailabilityService.class);
        identification = mock(ItemIdentificationService.class);
        player = mock(Player.class);
        config = new YamlConfiguration();
        when(plugin.getConfig()).thenReturn(config);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(player.isOnline()).thenReturn(true);
        when(player.hasPermission("pepeforge.config")).thenReturn(true);
        when(availability.isEnabled(anyString())).thenReturn(true);
        when(availability.isRecipeEnabled(anyString())).thenReturn(true);
        when(factory.create(anyString())).thenAnswer(call -> new ItemStack(Material.IRON_SWORD));
        polish = TestLanguages.answerText(mock(PluginLang.class), "pl_pl");
        InventoryView view = mock(InventoryView.class);
        when(view.getTopInventory()).thenAnswer(call -> inventory);
        when(player.getOpenInventory()).thenReturn(view);
        doAnswer(call -> {
            inventory = call.getArgument(0);
            return view;
        }).when(player).openInventory(any(Inventory.class));
        listener = new ConfigMenuListener(plugin, registry, factory, identification, availability, polish);
    }

    @Test
    void mainMenuShowsOneTilePerFamilyAtItsFirstTier() {
        when(registry.itemIds()).thenReturn(List.of(ItemIds.IRON_RAPIER, ItemIds.DIAMOND_RAPIER, ItemIds.KATANA,
                ItemIds.NETHERITE_RAPIER, ItemIds.ICE_RAPIER, ItemIds.IRON_SCYTHE, ItemIds.DIAMOND_SCYTHE,
                ItemIds.NETHERITE_SCYTHE));

        Inventory menu = ConfigMenu.create(registry, factory, availability, plugin, polish);

        verify(factory).create(ItemIds.NETHERITE_RAPIER);
        verify(factory).create(ItemIds.KATANA);
        verify(factory).create(ItemIds.ICE_RAPIER);
        verify(factory).create(ItemIds.NETHERITE_SCYTHE);
        verify(factory, never()).create(ItemIds.IRON_RAPIER);
        verify(factory, never()).create(ItemIds.DIAMOND_SCYTHE);
        assertEquals("§6Rapiery", menu.getItem(0).getItemMeta().getDisplayName());
        assertEquals("§6Kosy", menu.getItem(3).getItemMeta().getDisplayName());
        assertNull(menu.getItem(4));
    }

    @Test
    void tileListsTheStateOfEachTier() {
        when(availability.isEnabled(ItemIds.NETHERITE_RAPIER)).thenReturn(false);

        ItemStack tile = FamilyConfigMenu.createTile(ItemFamily.RAPIER, factory, availability, polish);

        assertEquals(List.of("§7Żelazny: §awłączony", "§7Diamentowy: §awłączony", "§7Netherytowy: §cwyłączony",
                "§eKliknij, aby skonfigurować"), tile.getItemMeta().getLore());
    }

    @Test
    void familyTileOpensTheFamilyMenuAndBackReturnsToTheMainMenu() {
        when(registry.itemIds()).thenReturn(List.of(ItemIds.IRON_WIND_BLADE));
        when(identification.getItemId(any(ItemStack.class))).thenReturn(ItemIds.NETHERITE_WIND_BLADE);

        openFromMainMenu(0);
        assertEquals(ItemFamily.WIND_BLADE, FamilyConfigMenu.getFamily(inventory));
        assertEquals("§fUlepszenie: §aWŁĄCZONE",
                inventory.getItem(18 + FamilyConfigMenu.RECIPE_COLUMN).getItemMeta().getDisplayName());

        openFromMainMenu(FamilyConfigMenu.BACK_SLOT);
        assertTrue(ConfigMenu.isConfigMenu(inventory));
    }

    @Test
    void sharedSectionAndTierRowsChangeTheirOwnSettings() {
        when(registry.itemIds()).thenReturn(List.of(ItemIds.IRON_SCYTHE));
        when(identification.getItemId(any(ItemStack.class))).thenReturn(ItemIds.NETHERITE_SCYTHE);
        openFromMainMenu(0);

        listener.onClick(click(FamilyConfigMenu.SHARED_OFFSET + 19, true));
        assertFalse(config.getBoolean(ConfigSpec.Scythe.REPLANT_ENABLED.path()));

        listener.onClick(click(9 + FamilyConfigMenu.ENABLED_COLUMN, true));
        assertFalse(config.getBoolean("items.diamond_scythe.enabled"));
        verify(plugin, times(2)).saveConfig();
    }

    private void openFromMainMenu(int slot) {
        AtomicReference<Runnable> navigation = new AtomicReference<>();
        try (var scheduler = mockStatic(SchedulerCompat.class)) {
            scheduler.when(() -> SchedulerCompat.runLaterForPlayer(
                    eq(player), eq(plugin), any(Runnable.class), any(Runnable.class), eq(1L)))
                    .thenAnswer(call -> {
                        navigation.set(call.getArgument(2));
                        return (ScheduledTaskCompat) () -> { };
                    });
            if (inventory == null) {
                listener.open(player);
            }
            listener.onClick(click(slot, true));
            assertNotNull(navigation.get());
            navigation.get().run();
        }
    }

    private InventoryClickEvent click(int slot, boolean left) {
        InventoryClickEvent event = mock(InventoryClickEvent.class);
        InventoryView view = mock(InventoryView.class);
        when(view.getTopInventory()).thenReturn(inventory);
        when(event.getView()).thenReturn(view);
        when(event.getClickedInventory()).thenReturn(inventory);
        when(event.getWhoClicked()).thenReturn(player);
        when(event.getSlot()).thenReturn(slot);
        when(event.getCurrentItem()).thenReturn(inventory.getItem(slot));
        when(event.isLeftClick()).thenReturn(left);
        when(event.isRightClick()).thenReturn(!left);
        return event;
    }
}
