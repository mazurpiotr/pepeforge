package pepin.pepeforge.item.text;

import java.io.InputStreamReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockito.MockedStatic;
import pepin.pepeforge.config.setting.ConfigSpec;
import pepin.pepeforge.weapons.emberfang.EmberfangSettings;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.ItemFactoryTestSupport;
import pepin.pepeforge.item.ItemIds;
import pepin.pepeforge.item.ItemNameColor;
import pepin.pepeforge.item.ItemRarity;
import pepin.pepeforge.item.ItemRuntime;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.util.ColorUtil;
import pepin.pepeforge.util.itemmeta.DataComponentCompat;
import pepin.pepeforge.util.itemmeta.paper.PaperDataComponentAdapter;
import pepin.pepeforge.util.itemmeta.spigot.NoOpDataComponentAdapter;
import pepin.pepeforge.weapons.crimsonsword.CrimsonSwordDefinition;
import pepin.pepeforge.weapons.crimsonsword.CrimsonSwordManager;
import pepin.pepeforge.weapons.crescentkhopesh.CrescentKhopeshDefinition;
import pepin.pepeforge.weapons.emberfang.EmberfangDefinition;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ItemTextRendererTest {
    private JavaPlugin plugin;
    private PluginLang lang;
    private YamlConfiguration config;
    private Map<String, YamlConfiguration> locales;
    private ItemTextRenderer renderer;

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
        plugin = mock(JavaPlugin.class);
        lang = mock(PluginLang.class);
        config = new YamlConfiguration();
        config.set("translations.use_client_side", false);
        when(plugin.getConfig()).thenReturn(config);
        when(plugin.getName()).thenReturn("PepeForge");
        when(plugin.namespace()).thenReturn("pepeforge");
        locales = Map.of("en_us", locale("en_us"), "pl_pl", locale("pl_pl"));
        when(lang.getItemLoreForLang(anyString(), anyString())).thenAnswer(call ->
                new ArrayList<>(locales.get(call.getArgument(1)).getStringList("items." + call.getArgument(0) + ".lore")
                        .stream().map(ColorUtil::translate).toList()));
        when(lang.getItemNameForLang(anyString(), anyString())).thenAnswer(call ->
                locales.get(call.getArgument(1)).getString("items." + call.getArgument(0) + ".fallback_name"));
        when(lang.getTextForLang(anyString(), anyString())).thenAnswer(call ->
                ColorUtil.translate(locales.get(call.getArgument(1)).getString(call.getArgument(0), call.getArgument(0))));
        renderer = new ItemTextRenderer(plugin, lang);
    }

    @ParameterizedTest
    @ValueSource(strings = {"en_us", "pl_pl"})
    void emberfangUsesEffectiveDamageAndPreservesMetadata(String language) {
        config.set("translations.server_language", language);
        config.set("language", language.equals("en_us") ? "pl_pl" : "en_us");
        ItemRuntime runtime = ItemFactoryTestSupport.createRuntime(plugin, lang, null, renderer);
        ItemStack item = namedItem();
        ItemMeta original = item.getItemMeta();
        runtime.emberfangUpdater().updateText(item);
        assertTrue(item.getItemMeta().getLore().get(2).contains("4"));
        config.set(ConfigSpec.Emberfang.FIRE_DAMAGE.path(), 2.5D);
        runtime.emberfangUpdater().updateText(item);
        assertTrue(item.getItemMeta().getLore().get(2).contains("4"));
        assertTrue(runtime.factory().create(ItemIds.EMBERFANG).getItemMeta().getLore().get(2).contains("4"));
        ItemFactoryTestSupport.createRuntime(plugin, lang, null, renderer).emberfangUpdater().updateText(item);
        String expected = locales.get(language).getStringList("items.emberfang.lore").get(2)
                .replace("{fire_damage}", language.equals("pl_pl") ? "2,5" : "2.5");
        assertEquals(ColorUtil.translate(expected), item.getItemMeta().getLore().get(2));
        assertEquals(original.getDisplayName(), item.getItemMeta().getDisplayName());
        assertEquals(original.getEnchants(), item.getItemMeta().getEnchants());
        assertEquals(((Damageable) original).getDamage(), ((Damageable) item.getItemMeta()).getDamage());
        assertEquals("kept", item.getItemMeta().getPersistentDataContainer().get(
                new NamespacedKey(plugin, "foreign"), PersistentDataType.STRING));
        assertFalse(item.getItemMeta().getLore().toString().contains("{"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"en_us", "pl_pl"})
    void khopeshUsesRuntimeSettingsAndReloadDoesNotRefreshOldItems(String language) {
        config.set("translations.server_language", language);
        ItemFactory factory = ItemFactoryTestSupport.create(plugin, lang, null, renderer);
        ItemStack original = factory.create(ItemIds.CRESCENT_KHOPESH);
        List<String> originalLore = new ArrayList<>(original.getItemMeta().getLore());
        assertEquals(7, originalLore.size());
        assertTrue(originalLore.get(2).contains("3"));
        assertTrue(originalLore.get(2).contains(locales.get(language).getString("items.crescent_khopesh.dynamic_text.mode_sweep")));
        config.set("mechanics.crescent_khopesh.hits_required", 1);
        config.set("mechanics.crescent_khopesh.moonstrike_mode", "wave");
        config.set("mechanics.crescent_khopesh.shield_absorption", 7.5);
        assertEquals(originalLore, factory.create(ItemIds.CRESCENT_KHOPESH).getItemMeta().getLore());
        ItemFactory reloaded = ItemFactoryTestSupport.create(plugin, lang, null, new ItemTextRenderer(plugin, lang));
        List<String> lore = reloaded.create(ItemIds.CRESCENT_KHOPESH).getItemMeta().getLore();
        assertTrue(lore.get(2).contains("1"));
        assertTrue(lore.get(2).contains(locales.get(language).getString("items.crescent_khopesh.dynamic_text.mode_wave")));
        assertTrue(lore.get(3).contains(language.equals("pl_pl") ? "7,5" : "7.5"));
        assertEquals(originalLore, original.getItemMeta().getLore());
        assertEquals(CrescentKhopeshDefinition.RARITY.formatLegacy(
                locales.get(language).getStringList("items.crescent_khopesh.lore").get(5)), lore.get(5));
        assertFalse(lore.toString().contains("{"));
        assertEquals(lang.getItemLoreForLang("anchor", language).size(),
                factory.create(ItemIds.ANCHOR).getItemMeta().getLore().size());
        assertFalse(factory.create(ItemIds.ANCHOR).getItemMeta().getLore().toString().contains("{"));
    }

    @ParameterizedTest
    @CsvSource({"1,lifesteal_locked,aura_locked", "5,lifesteal_next,aura_locked",
            "10,lifesteal_next,aura_next", "15,lifesteal_next,aura_next", "20,lifesteal_next,aura_next",
            "25,lifesteal,aura_next", "30,lifesteal,aura"})
    void crimsonChoosesFeaturesOnceAndKeepsClientContract(int level, String lifesteal, String aura) {
        CrimsonSwordManager manager = new CrimsonSwordManager(plugin, renderer);
        for (String language : List.of("en_us", "pl_pl")) {
            config.set("translations.server_language", language);
            ItemStack item = namedItem();
            manager.initialize(item);
            manager.setLevel(item, level);
            List<String> fallback = new ArrayList<>(item.getItemMeta().getLore());
            assertEquals(10, fallback.size());
            assertTrue(plain(fallback).get(1).contains(String.valueOf(level)));
            assertFalse(fallback.toString().contains("{"));
            assertTrue(item.getItemMeta().getDisplayName().contains(locales.get(language)
                    .getString("items.crimson_sword.dynamic_text.level_suffix").replace("{level}", String.valueOf(level))));
            config.set("translations.use_client_side", true);
            AtomicReference<RenderedItemText> captured = new AtomicReference<>();
            try (MockedStatic<DataComponentCompat> compat = mockStatic(DataComponentCompat.class)) {
                compat.when(() -> DataComponentCompat.applyItemText(eq(item), any())).thenAnswer(call -> {
                    captured.set(call.getArgument(1));
                    return true;
                });
                manager.updateText(item);
            }
            RenderedItemText text = captured.get();
            String base = CrimsonSwordDefinition.TRANSLATION_KEY_BASE;
            assertEquals(List.of(base + ".lore.1", base + ".lore.level", base + ".lore.2", base + ".lore.3",
                    base + ".lore.unlocked", base + ".feature.edge", base + ".feature." + lifesteal,
                    base + ".feature." + aura, base + ".lore.rarity", base + ".lore.1"),
                    text.lore().stream().map(RenderedItemText.Part::translationKey).toList());
            assertEquals(fallback, text.lore().stream().map(RenderedItemText.Part::fallback).toList());
            assertEquals(base + ".dynamic.level_suffix", text.name().get(1).translationKey());
            TranslatableComponent line = (TranslatableComponent) PaperDataComponentAdapter.toComponent(text.lore().get(1));
            assertEquals(3, line.arguments().size());
            assertEquals(NamedTextColor.RED, line.arguments().get(0).asComponent().color());
            assertEquals(NamedTextColor.GOLD, PaperDataComponentAdapter.toComponent(text.lore().get(8)).color());
            if (level == 30) {
                assertEquals(base + ".dynamic.max_xp", text.lore().get(1).arguments().get(2).translationKey());
            }
            assertEquals("kept", item.getItemMeta().getPersistentDataContainer().get(new NamespacedKey(plugin, "foreign"), PersistentDataType.STRING));
            config.set("translations.use_client_side", false);
        }
    }

    @Test
    void nestedTranslationsAndRepeatedArgumentsKeepOrderAndColors() {
        when(lang.getItemLoreForLang("example", "en_us")).thenReturn(List.of("{mode}: {hits}/{hits}", "{features}", "Epic"));
        when(lang.getTextForLang("items.example.dynamic_text.mode", "en_us")).thenReturn("Mode {label}");
        ItemTextDefinition definition = new ItemTextDefinition("example", "item.pepeforge.example", ItemRarity.EPIC, ItemNameColor.CRESCENT);
        ItemTextData data = ItemTextData.values(Map.of(
                "mode", TextValue.translated("dynamic_text.mode", Map.of("label", TextValue.literal("A"))).colored("red"),
                "hits", TextValue.literal("2"))).withBlock("features", List.of(TextValue.literal("Extra")));
        RenderedItemText text = renderer.render(definition, data);
        assertEquals("Mode A: 2/2", text.lore().getFirst().fallback());
        assertEquals(List.of("Mode A", "2", "2"), text.lore().getFirst().arguments().stream().map(RenderedItemText.Part::fallback).toList());
        TranslatableComponent line = (TranslatableComponent) PaperDataComponentAdapter.toComponent(text.lore().getFirst());
        Component nested = line.arguments().getFirst().asComponent();
        assertEquals("item.pepeforge.example.dynamic.mode", ((TranslatableComponent) nested).key());
        assertEquals(NamedTextColor.RED, nested.color());
        assertEquals("Extra", text.lore().get(1).fallback());
        assertTrue(text.name().isEmpty());
        assertFalse(new NoOpDataComponentAdapter().applyItemText(new ItemStack(Material.DIAMOND_SWORD), text));
    }

    @Test
    void missingArgumentsFailBeforeChangingItemAndUnavailableAdapterUsesFallback() {
        ItemStack item = namedItem();
        ItemMeta before = item.getItemMeta();
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> renderer.apply(item, EmberfangDefinition.TEXT, ItemTextData.values(Map.of())));
        assertTrue(error.getMessage().contains("emberfang.lore[2]"));
        assertTrue(error.getMessage().contains("fire_damage"));
        assertEquals(before, item.getItemMeta());
        config.set("translations.use_client_side", true);
        try (MockedStatic<DataComponentCompat> compat = mockStatic(DataComponentCompat.class)) {
            compat.when(() -> DataComponentCompat.applyItemText(eq(item), any())).thenReturn(false);
            ItemFactoryTestSupport.createRuntime(plugin, lang, null, renderer).emberfangUpdater().updateText(item);
        }
        assertEquals(7, item.getItemMeta().getLore().size());
        assertFalse(item.getItemMeta().getLore().toString().contains("{"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"en_us", "pl_pl"})
    void generatedPackResolvesAllThreeWeaponsLikeFallback(String language) throws IOException {
        config.set("translations.server_language", language);
        config.set("translations.use_client_side", true);
        config.set("mechanics.crescent_khopesh.moonstrike_mode", "WAVE");
        config.set("mechanics.crescent_khopesh.shield_absorption", 7.5);
        config.set(ConfigSpec.Emberfang.FIRE_DAMAGE.path(), 2.5);
        CrimsonSwordManager manager = new CrimsonSwordManager(plugin, renderer);
        ItemFactory factory = ItemFactoryTestSupport.create(plugin, lang, manager, renderer);
        List<RenderedItemText> rendered = new ArrayList<>();
        try (MockedStatic<DataComponentCompat> compat = mockStatic(DataComponentCompat.class)) {
            compat.when(() -> DataComponentCompat.applyItemText(any(), any())).thenAnswer(call -> {
                rendered.add(call.getArgument(1));
                return true;
            });
            factory.create(ItemIds.EMBERFANG);
            factory.create(ItemIds.CRESCENT_KHOPESH);
            ItemStack crimson = factory.create(ItemIds.CRIMSON_SWORD);
            manager.setLevel(crimson, 30);
        }
        JsonObject translations = JsonParser.parseString(Files.readString(
                Path.of("resourcepack/assets/pepeforge/lang/" + language + ".json"))).getAsJsonObject();
        // Creators render once and the configured item updater renders again; every rendering must match.
        assertTrue(rendered.size() >= 4);
        for (RenderedItemText text : rendered) {
            for (RenderedItemText.Part part : text.lore()) {
                assertEquals(ChatColor.stripColor(part.fallback()), ChatColor.stripColor(clientText(part, translations)));
                PaperDataComponentAdapter.toComponent(part);
            }
        }
        RenderedItemText khopesh = rendered.stream()
                .filter(text -> text.lore().get(2).translationKey().startsWith("item.pepeforge.crescent_khopesh."))
                .findFirst().orElseThrow();
        RenderedItemText.Part mode = khopesh.lore().get(2).arguments().get(1);
        assertEquals("item.pepeforge.crescent_khopesh.dynamic.mode_wave", mode.translationKey());
        String otherLanguage = language.equals("en_us") ? "pl_pl" : "en_us";
        JsonObject otherTranslations = JsonParser.parseString(Files.readString(
                Path.of("resourcepack/assets/pepeforge/lang/" + otherLanguage + ".json"))).getAsJsonObject();
        assertEquals(locales.get(otherLanguage).getString("items.crescent_khopesh.dynamic_text.mode_wave"),
                clientText(mode, otherTranslations));
    }

    @Test
    void crimsonXpUpdatesUseTheSameRendererWithoutLosingProgression() {
        CrimsonSwordManager manager = new CrimsonSwordManager(plugin, renderer);
        ItemStack item = namedItem();
        manager.initialize(item);
        assertTrue(manager.addXp(MockBukkit.getMock().addPlayer(), item, 105));
        assertEquals(2, manager.getLevel(item));
        assertEquals(5.0, item.getItemMeta().getPersistentDataContainer().get(
                new NamespacedKey(plugin, CrimsonSwordDefinition.XP_KEY), PersistentDataType.DOUBLE));
        assertTrue(item.getItemMeta().getLore().get(1).contains("5/"));
        manager.setLevel(item, 30);
        assertFalse(manager.addXp(MockBukkit.getMock().addPlayer(), item, 10));
        assertEquals(30, manager.getLevel(item));
    }

    private static String clientText(RenderedItemText.Part part, JsonObject translations) {
        if (part.translationKey() == null) {
            return part.fallback();
        }
        assertTrue(translations.has(part.translationKey()), part.translationKey());
        return String.format(Locale.ROOT, translations.get(part.translationKey()).getAsString(),
                part.arguments().stream().map(argument -> clientText(argument, translations)).toArray());
    }

    private ItemStack namedItem() {
        ItemStack item = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("Custom name");
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "item_id"), PersistentDataType.STRING, "emberfang");
        ((Damageable) meta).setDamage(12);
        meta.addEnchant(Enchantment.UNBREAKING, 2, true);
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "foreign"), PersistentDataType.STRING, "kept");
        item.setItemMeta(meta);
        return item;
    }

    private static YamlConfiguration locale(String language) {
        return YamlConfiguration.loadConfiguration(new InputStreamReader(Objects.requireNonNull(
                ItemTextRendererTest.class.getResourceAsStream("/lang/" + language + ".yml")), StandardCharsets.UTF_8));
    }

    private static List<String> plain(List<String> lines) {
        return lines.stream().map(ChatColor::stripColor).toList();
    }
}
