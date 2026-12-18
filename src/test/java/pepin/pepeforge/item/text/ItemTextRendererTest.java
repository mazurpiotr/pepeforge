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
import pepin.pepeforge.util.itemmeta.AttackAnimationCompat;
import pepin.pepeforge.weapons.rapier.RapierMode;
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
        String expected = locales.get(language).getString("items.emberfang.dynamic_text.ember")
                .replace("{fire_damage}", language.equals("pl_pl") ? "2,5" : "2.5");
        assertEquals(ColorUtil.translate(expected), item.getItemMeta().getLore().get(2));
        String ignite = locales.get(language).getString("items.emberfang.dynamic_text.ignite")
                .replace("{ignite_chance}", "5");
        assertEquals(ColorUtil.translate(ignite), item.getItemMeta().getLore().get(3));
        assertEquals(original.getDisplayName(), item.getItemMeta().getDisplayName());
        assertEquals(original.getEnchants(), item.getItemMeta().getEnchants());
        assertEquals(((Damageable) original).getDamage(), ((Damageable) item.getItemMeta()).getDamage());
        assertEquals("kept", item.getItemMeta().getPersistentDataContainer().get(
                new NamespacedKey(plugin, "foreign"), PersistentDataType.STRING));
        assertFalse(item.getItemMeta().getLore().toString().contains("{"));
    }

    @Test
    void emberfangLeavesOutEffectsConfiguredToZero() {
        config.set(ConfigSpec.Emberfang.FIRE_DAMAGE.path(), 0.0D);
        config.set(ConfigSpec.Emberfang.IGNITE_CHANCE.path(), 0);
        ItemStack item = namedItem();
        ItemFactoryTestSupport.createRuntime(plugin, lang, null, renderer).emberfangUpdater().updateText(item);
        List<String> lore = item.getItemMeta().getLore();
        List<String> template = locales.get("en_us").getStringList("items.emberfang.lore");
        // Both effect blocks are empty, so the self-burn warning follows the ability title.
        assertEquals(template.size() - 2, lore.size());
        assertEquals(ColorUtil.translate(template.get(4)), lore.get(2));
    }

    @ParameterizedTest
    @ValueSource(strings = {"en_us", "pl_pl"})
    void khopeshUsesRuntimeSettingsAndReloadDoesNotRefreshOldItems(String language) {
        config.set("translations.server_language", language);
        ItemFactory factory = ItemFactoryTestSupport.create(plugin, lang, null, renderer);
        ItemStack original = factory.create(ItemIds.CRESCENT_KHOPESH);
        List<String> originalLore = new ArrayList<>(original.getItemMeta().getLore());
        assertEquals(9, originalLore.size());
        assertEquals(khopeshText(language, "strike_sweep_1").replace("{hits}", "3"),
                ChatColor.stripColor(originalLore.get(2)));
        assertEquals(khopeshText(language, "strike_sweep_2"), ChatColor.stripColor(originalLore.get(3)));
        assertTrue(originalLore.get(5).contains(" 2 "));
        config.set("mechanics.crescent_khopesh.hits_required", 1);
        config.set("mechanics.crescent_khopesh.moonstrike_mode", "wave");
        config.set("mechanics.crescent_khopesh.shield_absorption", 7.5);
        assertEquals(originalLore, factory.create(ItemIds.CRESCENT_KHOPESH).getItemMeta().getLore());
        ItemFactory reloaded = ItemFactoryTestSupport.create(plugin, lang, null, new ItemTextRenderer(plugin, lang));
        List<String> lore = reloaded.create(ItemIds.CRESCENT_KHOPESH).getItemMeta().getLore();
        // A single required hit selects the "every hit" wording instead of an ordinal.
        assertEquals(khopeshText(language, "strike_wave_every_hit_1"), ChatColor.stripColor(lore.get(2)));
        assertEquals(khopeshText(language, "strike_wave_2"), ChatColor.stripColor(lore.get(3)));
        // The shield limit is shown in hearts: 7.5 HP is 3.75 hearts.
        assertTrue(lore.get(5).contains(language.equals("pl_pl") ? "3,75" : "3.75"));
        assertEquals(originalLore, original.getItemMeta().getLore());
        assertEquals(CrescentKhopeshDefinition.RARITY.formatLegacy(
                locales.get(language).getStringList("items.crescent_khopesh.lore").get(7)), lore.get(7));
        assertFalse(lore.toString().contains("{"));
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
            if (level >= 10) {
                String radius = language.equals("pl_pl") ? "2,5" : "2.5";
                assertTrue(plain(fallback).get(7).contains(radius), plain(fallback).get(7));
            }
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
                // Arguments follow sorted placeholder names: level, max_xp, xp.
                assertEquals(base + ".dynamic.max_xp", text.lore().get(1).arguments().get(1).translationKey());
            }
            assertEquals("kept", item.getItemMeta().getPersistentDataContainer().get(new NamespacedKey(plugin, "foreign"), PersistentDataType.STRING));
            config.set("translations.use_client_side", false);
        }
    }

    @Test
    void nestedTranslationsAndRepeatedArgumentsUseSortedUniqueOrderAndKeepColors() {
        when(lang.getItemLoreForLang("example", "en_us")).thenReturn(List.of("{mode}: {hits}/{hits}", "{features}", "Epic"));
        when(lang.getTextForLang("items.example.dynamic_text.mode", "en_us")).thenReturn("Mode {label}");
        ItemTextDefinition definition = new ItemTextDefinition("example", "item.pepeforge.example", ItemRarity.EPIC, ItemNameColor.CRESCENT);
        ItemTextData data = ItemTextData.values(Map.of(
                "mode", TextValue.translated("dynamic_text.mode", Map.of("label", TextValue.literal("A"))).colored("red"),
                "hits", TextValue.literal("2"))).withBlock("features", List.of(TextValue.literal("Extra")));
        RenderedItemText text = renderer.render(definition, data);
        assertEquals("Mode A: 2/2", text.lore().getFirst().fallback());
        assertEquals(List.of("2", "Mode A"), text.lore().getFirst().arguments().stream().map(RenderedItemText.Part::fallback).toList());
        TranslatableComponent line = (TranslatableComponent) PaperDataComponentAdapter.toComponent(text.lore().getFirst());
        Component nested = line.arguments().get(1).asComponent();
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
        assertTrue(error.getMessage().contains("'ember'"));
        assertEquals(before, item.getItemMeta());
        config.set("translations.use_client_side", true);
        try (MockedStatic<DataComponentCompat> compat = mockStatic(DataComponentCompat.class)) {
            compat.when(() -> DataComponentCompat.applyItemText(eq(item), any())).thenReturn(false);
            ItemFactoryTestSupport.createRuntime(plugin, lang, null, renderer).emberfangUpdater().updateText(item);
        }
        // Both effect blocks hold one line, so the fallback keeps every template line.
        assertEquals(locales.get("en_us").getStringList("items.emberfang.lore").size(),
                item.getItemMeta().getLore().size());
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
        RenderedItemText.Part strike = khopesh.lore().get(2).arguments().getFirst();
        assertEquals("item.pepeforge.crescent_khopesh.dynamic.strike_wave_1", strike.translationKey());
        String otherLanguage = language.equals("en_us") ? "pl_pl" : "en_us";
        JsonObject otherTranslations = JsonParser.parseString(Files.readString(
                Path.of("resourcepack/assets/pepeforge/lang/" + otherLanguage + ".json"))).getAsJsonObject();
        assertEquals(khopeshText(otherLanguage, "strike_wave_1").replace("{hits}", "3"),
                ChatColor.stripColor(clientText(strike, otherTranslations)));
    }

    @ParameterizedTest
    @CsvSource({"en_us, true, true", "pl_pl, true, true", "en_us, true, false", "pl_pl, true, false",
            "en_us, false, true", "pl_pl, false, false"})
    void glaiveLoreListsOnlyEnabledThrustEffects(String language, boolean stab, boolean lift) throws IOException {
        config.set("translations.server_language", language);
        config.set("translations.use_client_side", true);
        config.set("mechanics.obsidian_glaive.stab_enabled", stab);
        config.set("mechanics.obsidian_glaive.stab_lift_enabled", lift);
        ItemFactory factory = ItemFactoryTestSupport.create(plugin, lang, null, renderer);
        List<RenderedItemText> rendered = new ArrayList<>();
        try (MockedStatic<DataComponentCompat> compat = mockStatic(DataComponentCompat.class)) {
            compat.when(() -> DataComponentCompat.applyItemText(any(), any())).thenAnswer(call -> {
                rendered.add(call.getArgument(1));
                return true;
            });
            factory.create(ItemIds.OBSIDIAN_GLAIVE);
        }
        RenderedItemText glaive = rendered.getLast();
        List<String> lore = glaive.lore().stream().map(part -> ChatColor.stripColor(part.fallback())).toList();
        List<String> expected = new ArrayList<>();
        if (stab) {
            expected.add(glaiveText(language, "thrust_1"));
            expected.add(glaiveText(language, "thrust_2"));
            if (lift) {
                expected.add(glaiveText(language, "lift"));
            }
        }
        // Six fixed lines before the thrust block, then handedness, rarity and the closing separator.
        assertEquals(expected, lore.subList(6, lore.size() - 3));
        assertEquals(glaiveText(language, stab ? "combo_thrust" : "combo_cut"), lore.get(1));
        assertFalse(lore.toString().contains("{"));
        JsonObject translations = JsonParser.parseString(Files.readString(
                Path.of("resourcepack/assets/pepeforge/lang/" + language + ".json"))).getAsJsonObject();
        for (RenderedItemText.Part part : glaive.lore()) {
            assertEquals(ChatColor.stripColor(part.fallback()), ChatColor.stripColor(clientText(part, translations)));
        }
    }

    @Test
    void glaiveHandednessFollowsMenuChangesWithoutRebuildingTheFactory() {
        config.set("translations.server_language", "en_us");
        config.set("translations.use_client_side", true);
        ItemFactory factory = ItemFactoryTestSupport.create(plugin, lang, null, renderer);
        List<RenderedItemText> rendered = new ArrayList<>();
        try (MockedStatic<DataComponentCompat> compat = mockStatic(DataComponentCompat.class)) {
            compat.when(() -> DataComponentCompat.applyItemText(any(), any())).thenAnswer(call -> {
                rendered.add(call.getArgument(1));
                return true;
            });
            for (boolean twoHanded : List.of(true, false, true)) {
                config.set(ConfigSpec.ObsidianGlaive.TWO_HANDED.path(), twoHanded);
                factory.create(ItemIds.OBSIDIAN_GLAIVE);
                var lore = rendered.getLast().lore();
                assertEquals(glaiveText("en_us", twoHanded ? "two_handed" : "one_handed"),
                        ChatColor.stripColor(lore.get(lore.size() - 3).fallback()));
            }
        }
    }

    private String glaiveText(String language, String key) {
        return ChatColor.stripColor(ColorUtil.translate(
                locales.get(language).getString("items.obsidian_glaive.dynamic_text." + key)));
    }

    @ParameterizedTest
    @CsvSource({"en_us, false, 200", "pl_pl, false, 200", "en_us, true, 100", "pl_pl, true, 100"})
    void rapierLoreDescribesTheActiveModeAndConfiguredEffects(String language, boolean frontal, int freezeTicks)
            throws IOException {
        config.set("translations.server_language", language);
        config.set("translations.use_client_side", true);
        config.set(ConfigSpec.Rapier.FRONTAL_BONUS_ENABLED.path(), frontal);
        config.set(ConfigSpec.IceRapier.FREEZE_TICKS.path(), freezeTicks);
        ItemRuntime runtime = ItemFactoryTestSupport.createRuntime(plugin, lang, null, renderer);
        List<RenderedItemText> rendered = new ArrayList<>();
        try (MockedStatic<DataComponentCompat> compat = mockStatic(DataComponentCompat.class);
             MockedStatic<AttackAnimationCompat> animation = mockStatic(AttackAnimationCompat.class)) {
            animation.when(() -> AttackAnimationCompat.apply(any(), anyBoolean())).thenReturn(true);
            compat.when(() -> DataComponentCompat.applyItemText(any(), any())).thenAnswer(call -> {
                rendered.add(call.getArgument(1));
                return true;
            });
            ItemStack ice = runtime.factory().create(ItemIds.ICE_RAPIER);
            List<String> thrust = plainLore(rendered.getLast());
            runtime.rapierUpdater().updateMode(ice, RapierMode.CUT);
            List<String> cut = plainLore(rendered.getLast());

            List<String> thrustLines = new ArrayList<>(List.of(rapierText(language, "mode_title_thrust"),
                    rapierText(language, "thrust_1"), rapierText(language, "thrust_2")));
            if (frontal) {
                thrustLines.add(rapierText(language, "frontal_1").replace("{percent}", "20"));
                thrustLines.add(rapierText(language, "frontal_2"));
            }
            assertEquals(thrustLines, thrust.subList(1, 1 + thrustLines.size()));
            // The frontal bonus belongs to Thrust only.
            assertEquals(List.of(rapierText(language, "mode_title_cut"), rapierText(language, "cut_1"),
                    rapierText(language, "cut_2")), cut.subList(1, 4));
            // Below the vanilla full-freeze threshold the meter only slows, so frost damage is not promised.
            List<String> freeze = freezeTicks >= 140
                    ? List.of(rapierText(language, "freeze_1"), rapierText(language, "freeze_2"))
                    : List.of(rapierText(language, "freeze_slow"));
            assertEquals(freeze, cut.subList(4, 4 + freeze.size()));
            assertTrue(cut.get(4 + freeze.size()).contains("8 → 4"));
        }
        JsonObject translations = JsonParser.parseString(Files.readString(
                Path.of("resourcepack/assets/pepeforge/lang/" + language + ".json"))).getAsJsonObject();
        for (RenderedItemText text : rendered) {
            assertFalse(plainLore(text).toString().contains("{"));
            for (RenderedItemText.Part part : text.lore()) {
                assertEquals(ChatColor.stripColor(part.fallback()), ChatColor.stripColor(clientText(part, translations)));
            }
        }
    }

    private static List<String> plainLore(RenderedItemText text) {
        return text.lore().stream().map(part -> ChatColor.stripColor(part.fallback())).toList();
    }

    private String rapierText(String language, String key) {
        return ChatColor.stripColor(ColorUtil.translate(
                locales.get(language).getString("items.ice_rapier.dynamic_text." + key)));
    }

    @ParameterizedTest
    @CsvSource({"en_us, true, true", "pl_pl, true, true", "en_us, true, false", "pl_pl, false, true",
            "en_us, false, false"})
    void anchorLoreListsOnlyEnabledAbilities(String language, boolean snare, boolean hook) throws IOException {
        config.set("translations.server_language", language);
        config.set("translations.use_client_side", true);
        config.set(ConfigSpec.Anchor.SNARE_ENABLED.path(), snare);
        config.set(ConfigSpec.Anchor.HOOK_ENABLED.path(), hook);
        config.set(ConfigSpec.Anchor.SNARE_DURATION.path(), 30);
        ItemFactory factory = ItemFactoryTestSupport.create(plugin, lang, null, renderer);
        List<RenderedItemText> rendered = new ArrayList<>();
        try (MockedStatic<DataComponentCompat> compat = mockStatic(DataComponentCompat.class)) {
            compat.when(() -> DataComponentCompat.applyItemText(any(), any())).thenAnswer(call -> {
                rendered.add(call.getArgument(1));
                return true;
            });
            factory.create(ItemIds.ANCHOR);
        }
        RenderedItemText anchor = rendered.getLast();
        List<String> lore = plainLore(anchor);
        List<String> expected = new ArrayList<>();
        if (snare) {
            expected.add(anchorText(language, "snare_title"));
            expected.add(anchorText(language, "snare_text")
                    .replace("{snare_seconds}", language.equals("pl_pl") ? "1,5" : "1.5"));
        }
        if (hook) {
            for (String key : List.of("hook_title", "hook_text_1", "hook_text_2", "hook_text_3")) {
                expected.add(anchorText(language, key));
            }
        }
        // The opening separator precedes the abilities; the rarity and closing separator follow them.
        assertEquals(expected, lore.subList(1, lore.size() - 2));
        JsonObject translations = JsonParser.parseString(Files.readString(
                Path.of("resourcepack/assets/pepeforge/lang/" + language + ".json"))).getAsJsonObject();
        for (RenderedItemText.Part part : anchor.lore()) {
            assertEquals(ChatColor.stripColor(part.fallback()), ChatColor.stripColor(clientText(part, translations)));
        }
    }

    private String anchorText(String language, String key) {
        return ChatColor.stripColor(ColorUtil.translate(
                locales.get(language).getString("items.anchor.dynamic_text." + key)));
    }

    @ParameterizedTest
    @CsvSource({"en_us, true", "pl_pl, true", "en_us, false", "pl_pl, false"})
    void scytheLoreListsReplantingOnlyWhenEnabled(String language, boolean replant) throws IOException {
        config.set("translations.server_language", language);
        config.set("translations.use_client_side", true);
        config.set(ConfigSpec.Scythe.REPLANT_ENABLED.path(), replant);
        ItemFactory factory = ItemFactoryTestSupport.create(plugin, lang, null, renderer);
        List<RenderedItemText> rendered = new ArrayList<>();
        try (MockedStatic<DataComponentCompat> compat = mockStatic(DataComponentCompat.class)) {
            compat.when(() -> DataComponentCompat.applyItemText(any(), any())).thenAnswer(call -> {
                rendered.add(call.getArgument(1));
                return true;
            });
            factory.create(ItemIds.DIAMOND_SCYTHE);
        }
        RenderedItemText scythe = rendered.getLast();
        List<String> lore = plainLore(scythe);
        String replantLine = ChatColor.stripColor(ColorUtil.translate(
                locales.get(language).getString("items.diamond_scythe.dynamic_text.replant")));
        int templateSize = locales.get(language).getStringList("items.diamond_scythe.lore").size();
        assertEquals(replant ? templateSize : templateSize - 1, lore.size());
        assertEquals(replant, lore.contains(replantLine));
        JsonObject translations = JsonParser.parseString(Files.readString(
                Path.of("resourcepack/assets/pepeforge/lang/" + language + ".json"))).getAsJsonObject();
        for (RenderedItemText.Part part : scythe.lore()) {
            assertEquals(ChatColor.stripColor(part.fallback()), ChatColor.stripColor(clientText(part, translations)));
        }
    }

    private String khopeshText(String language, String key) {
        return ChatColor.stripColor(ColorUtil.translate(
                locales.get(language).getString("items.crescent_khopesh.dynamic_text." + key)));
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
