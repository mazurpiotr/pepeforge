package pepin.pepeforge.item.text;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import pepin.pepeforge.config.setting.ConfigSpec;
import pepin.pepeforge.item.ItemIds;
import pepin.pepeforge.item.creator.CrescentKhopeshItemCreator;
import pepin.pepeforge.tools.scythe.ScytheTier;
import pepin.pepeforge.weapons.anchor.AnchorDefinition;
import pepin.pepeforge.weapons.crescentkhopesh.CrescentKhopeshSettings;
import pepin.pepeforge.weapons.crescentspear.CrescentSpearDefinition;
import pepin.pepeforge.weapons.crimsonsword.CrimsonSwordManager;
import pepin.pepeforge.weapons.emberfang.EmberfangItemUpdater;
import pepin.pepeforge.weapons.greatsword.GreatswordTier;
import pepin.pepeforge.weapons.katana.KatanaDefinition;
import pepin.pepeforge.weapons.obsidianglaive.ObsidianGlaiveDefinition;
import pepin.pepeforge.weapons.obsidianglaive.ObsidianGlaiveSettings;
import pepin.pepeforge.weapons.rapier.RapierItemUpdater;
import pepin.pepeforge.weapons.rapier.RapierTier;

/**
 * Lore renderers of items whose text names configured values. Mechanics that read the configuration live
 * use the live values; mechanics that keep settings until a reload use the same settings.
 */
public final class ConfiguredItemTexts {

    private ConfiguredItemTexts() {
    }

    public static Map<String, Consumer<ItemStack>> create(Supplier<ConfigurationSection> config,
            ItemTextRenderer renderer, ObsidianGlaiveSettings glaiveSettings,
            CrescentKhopeshSettings khopeshSettings, RapierItemUpdater rapierUpdater,
            CrimsonSwordManager crimsonManager, EmberfangItemUpdater emberfangUpdater) {
        Map<String, Consumer<ItemStack>> renderers = new HashMap<>();
        for (ScytheTier tier : ScytheTier.values()) {
            ItemTextDefinition definition = definition(tier.langPath(), tier.translationKeyBase(), tier);
            renderers.put(tier.itemId(), item -> renderer.apply(item, definition, ItemTextData.values(Map.of(
                    "replant", choice("replant", ConfigSpec.Scythe.REPLANT_ENABLED.read(config.get()))))));
        }
        for (GreatswordTier tier : GreatswordTier.values()) {
            ItemTextDefinition definition = new ItemTextDefinition(tier.langPath(), tier.translationKeyBase(),
                    tier.rarity(), tier.nameColor());
            renderers.put(tier.itemId(), item -> renderer.apply(item, definition, ItemTextData.values(Map.of(
                    "handedness", handedness(ConfigSpec.Greatsword.TWO_HANDED.read(config.get()))))));
        }
        ItemTextDefinition katana = new ItemTextDefinition(KatanaDefinition.LANG_PATH,
                KatanaDefinition.TRANSLATION_KEY_BASE, KatanaDefinition.RARITY, KatanaDefinition.NAME_COLOR);
        renderers.put(ItemIds.KATANA, item -> renderer.apply(item, katana, ItemTextData.values(Map.of(
                "handedness", handedness(ConfigSpec.Katana.TWO_HANDED.read(config.get()))))));

        ItemTextDefinition glaive = new ItemTextDefinition(ObsidianGlaiveDefinition.LANG_PATH,
                ObsidianGlaiveDefinition.TRANSLATION_KEY_BASE, ObsidianGlaiveDefinition.RARITY,
                ObsidianGlaiveDefinition.NAME_COLOR);
        boolean stab = glaiveSettings.stabEnabled();
        ItemTextData glaiveData = ItemTextData.values(Map.of(
                "combo", dynamic(stab ? "combo_thrust" : "combo_cut"),
                "thrust", choice("thrust", stab),
                "lift", choice("lift", stab && glaiveSettings.stabLiftEnabled()),
                "handedness", handedness(glaiveSettings.twoHanded())));
        renderers.put(ItemIds.OBSIDIAN_GLAIVE, item -> renderer.apply(item, glaive, glaiveData));

        ItemTextDefinition spear = new ItemTextDefinition(CrescentSpearDefinition.LANG_PATH,
                CrescentSpearDefinition.TRANSLATION_KEY_BASE, CrescentSpearDefinition.RARITY,
                CrescentSpearDefinition.NAME_COLOR);
        renderers.put(ItemIds.CRESCENT_SPEAR, item -> renderer.apply(item, spear, ItemTextData.values(Map.of(
                "slashes", TextValue.literal(String.valueOf(
                        ConfigSpec.CrescentSpear.ACTIVE_HIT_COUNT.readInt(config.get()) + 1)).colored("dark_aqua")))));

        ItemTextDefinition anchor = new ItemTextDefinition(AnchorDefinition.LANG_PATH,
                AnchorDefinition.TRANSLATION_KEY_BASE, AnchorDefinition.RARITY, AnchorDefinition.NAME_COLOR);
        renderers.put(ItemIds.ANCHOR, item -> {
            boolean snare = ConfigSpec.Anchor.SNARE_ENABLED.read(config.get());
            boolean hook = ConfigSpec.Anchor.HOOK_ENABLED.read(config.get());
            renderer.apply(item, anchor, ItemTextData.values(Map.of(
                    "snare_title", choice("snare_title", snare),
                    "snare_text", choice("snare_text", snare),
                    "hook_title", choice("hook_title", hook),
                    "hook_text_1", choice("hook_text_1", hook),
                    "hook_text_2", choice("hook_text_2", hook))));
        });

        renderers.put(ItemIds.CRESCENT_KHOPESH, item -> CrescentKhopeshItemCreator.applyText(
                renderer, khopeshSettings, item));
        for (RapierTier tier : RapierTier.values()) {
            renderers.put(tier.itemId(), rapierUpdater::refresh);
        }
        renderers.put(ItemIds.CRIMSON_SWORD, crimsonManager::updateText);
        renderers.put(ItemIds.EMBERFANG, emberfangUpdater::updateText);
        return renderers;
    }

    /** The "Two-Handed" or "One-Handed" lore line. */
    public static TextValue handedness(boolean twoHanded) {
        return dynamic(twoHanded ? "two_handed" : "one_handed");
    }

    private static TextValue choice(String key, boolean enabled) {
        return dynamic(key + (enabled ? "_on" : "_off"));
    }

    private static TextValue dynamic(String key) {
        return TextValue.translated("dynamic_text." + key, Map.of());
    }

    private static ItemTextDefinition definition(String langPath, String translationKeyBase, ScytheTier tier) {
        return new ItemTextDefinition(langPath, translationKeyBase, tier.rarity(), tier.nameColor());
    }
}
