package pepin.pepeforge.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockbukkit.mockbukkit.MockBukkit;
import pepin.pepeforge.config.setting.ConfigSpec;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.ItemIds;
import pepin.pepeforge.item.ItemRegistry;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.lang.TestLanguages;
import pepin.pepeforge.weapons.crescentkhopesh.CrescentKhopeshSettings;
import pepin.pepeforge.weapons.greatsword.GreatswordDefinition;

class ConfigMenuLocalizationTest {

    /** English fragments that must not appear in the Polish menus. */
    private static final List<String> ENGLISH_FRAGMENTS = List.of(
            "left-click", "right-click", "range:", "reset", "click to", "enabled", "disabled",
            "damage", "cooldown", "blocks", "ticks", "back", "reload", "config");

    private PepeForgePlugin plugin;
    private YamlConfiguration config;
    private ItemAvailabilityService availability;
    private PluginLang polish;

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
        config = new YamlConfiguration();
        when(plugin.getConfig()).thenReturn(config);
        availability = mock(ItemAvailabilityService.class);
        polish = TestLanguages.answerText(mock(PluginLang.class), "pl_pl");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            ItemIds.ANCHOR, ItemIds.ICE_RAPIER, ItemIds.STORMCLEAVER, ItemIds.EMBERFANG, ItemIds.OBSIDIAN_GLAIVE,
            ItemIds.CRESCENT_KHOPESH})
    void itemMenusAreFullyTranslated(String itemId) {
        when(availability.isEnabled(itemId)).thenReturn(true);
        assertTranslated(ItemConfigMenu.create(itemId, availability, plugin, polish), itemId);
    }

    @ParameterizedTest
    @EnumSource(ItemFamily.class)
    void familyMenusAndTilesAreFullyTranslated(ItemFamily family) {
        ItemFactory factory = mock(ItemFactory.class);
        when(factory.create(anyString())).thenAnswer(call -> new ItemStack(Material.IRON_SWORD));
        when(availability.isEnabled(anyString())).thenReturn(true);

        assertTranslated(FamilyConfigMenu.create(family, factory, availability, plugin, polish), family.name());
        Inventory tile = Bukkit.createInventory(null, 9);
        tile.setItem(0, FamilyConfigMenu.createTile(family, factory, availability, polish));
        assertTranslated(tile, family.name() + " tile");
    }

    @Test
    void alternativeModeControlsAreTranslated() {
        config.set(ConfigSpec.Greatsword.MOMENTUM_MODE.path(), "CONTINUOUS");
        config.set(ConfigSpec.CrescentKhopesh.MOONSTRIKE_MODE.path(), "WAVE");

        ItemFactory factory = mock(ItemFactory.class);
        when(factory.create(anyString())).thenAnswer(call -> new ItemStack(Material.IRON_SWORD));
        Inventory greatsword = FamilyConfigMenu.create(ItemFamily.GREATSWORD, factory, availability, plugin, polish);
        Inventory khopesh = ItemConfigMenu.create(ItemIds.CRESCENT_KHOPESH, availability, plugin, polish);

        assertTrue(greatsword.getItem(FamilyConfigMenu.SHARED_OFFSET + 23) != null,
                "The idle limit button is shown in CONTINUOUS mode");
        assertTranslated(greatsword, "greatsword CONTINUOUS");
        assertTranslated(khopesh, "khopesh WAVE");
    }

    @Test
    void mainMenuIsTranslated() {
        ItemRegistry registry = mock(ItemRegistry.class);
        ItemFactory factory = mock(ItemFactory.class);
        when(registry.itemIds()).thenReturn(List.of(ItemIds.ANCHOR));
        when(factory.create(ItemIds.ANCHOR)).thenReturn(new ItemStack(Material.ANVIL));

        Inventory inventory = ConfigMenu.create(registry, factory, availability, plugin, polish);

        assertEquals("§cWYŁĄCZONY", inventory.getItem(0).getItemMeta().getLore().getFirst());
        assertEquals("§ePrzeładuj plugin", inventory.getItem(53).getItemMeta().getDisplayName());
        assertTranslated(inventory, "main menu");
    }

    @Test
    void englishTextsKeepTheirPreviousWording() {
        PluginLang english = TestLanguages.answerText(mock(PluginLang.class), "en_us");
        config.set("mechanics.anchor.snare_duration", 30);

        Inventory inventory = ItemConfigMenu.create(ItemIds.ANCHOR, availability, plugin, english);

        assertEquals("§6Snare Duration: §a1.5s (30 ticks)", inventory.getItem(24).getItemMeta().getDisplayName());
        assertEquals(List.of("§7Range: 0.5s - 30s", "§8Default: 5s", "§7Left-Click: -0.5s", "§7Right-Click: +0.5s"),
                inventory.getItem(20).getItemMeta().getLore());
        assertEquals("§eBack", inventory.getItem(26).getItemMeta().getDisplayName());
    }

    @Test
    void unitsUseTheLanguagePluralFormsAndDecimalSeparator() {
        PluginLang german = TestLanguages.answerText(mock(PluginLang.class), "de_de");
        config.set("mechanics.anchor.snare_duration", 30);

        Inventory germanMenu = ItemConfigMenu.create(ItemIds.ANCHOR, availability, plugin, german);
        Inventory polishMenu = ItemConfigMenu.create(ItemIds.ANCHOR, availability, plugin, polish);

        assertEquals("§6Fesseldauer: §a1,5 s (30 Ticks)", germanMenu.getItem(24).getItemMeta().getDisplayName());
        assertTrue(germanMenu.getItem(24).getItemMeta().getLore()
                .contains("§7Bereich: 0,05 s (1 Tick) - 10 s (200 Ticks)"));
        assertTrue(germanMenu.getItem(21).getItemMeta().getLore().contains("§7Linksklick: -1 Block"));
        assertTrue(polishMenu.getItem(24).getItemMeta().getDisplayName().endsWith("1,5 s (30 ticków)"));
        List<String> polishRange = polishMenu.getItem(21).getItemMeta().getLore();
        assertTrue(polishRange.stream().anyMatch(line -> line.endsWith("-1 blok")), polishRange.toString());
        assertTrue(polishRange.stream().anyMatch(line -> line.endsWith("50 bloków")), polishRange.toString());
    }

    private static void assertTranslated(Inventory inventory, String menu) {
        List<String> texts = new ArrayList<>();
        for (ItemStack item : inventory.getContents()) {
            if (item == null) {
                continue;
            }
            ItemMeta meta = item.getItemMeta();
            if (meta == null) {
                continue;
            }
            texts.add(meta.getDisplayName());
            if (meta.hasLore()) {
                texts.addAll(meta.getLore());
            }
        }
        assertFalse(texts.isEmpty(), "No controls in " + menu);
        for (String text : texts) {
            assertFalse(text.contains("messages."), menu + " shows a missing key: " + text);
            assertFalse(text.matches(".*\\{[a-z_]+}.*"), menu + " shows an unresolved placeholder: " + text);
            String lower = text.toLowerCase(Locale.ROOT);
            for (String fragment : ENGLISH_FRAGMENTS) {
                assertFalse(lower.contains(fragment), menu + " shows English text '" + fragment + "': " + text);
            }
        }
    }
}
