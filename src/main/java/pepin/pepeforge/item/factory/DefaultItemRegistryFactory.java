package pepin.pepeforge.item.factory;

import org.bukkit.attribute.Attribute;
import pepin.pepeforge.item.ItemRegistry;
import pepin.pepeforge.item.creator.CrescentKhopeshItemCreator;
import pepin.pepeforge.item.creator.CrimsonSwordItemCreator;
import pepin.pepeforge.item.creator.EmberfangItemCreator;
import pepin.pepeforge.item.creator.ObsidianGlaiveItemCreator;
import pepin.pepeforge.item.creator.RapierItemCreator;
import pepin.pepeforge.item.creator.SolarShieldItemCreator;
import pepin.pepeforge.item.creator.StandardItemCreator;
import pepin.pepeforge.item.text.ItemTextRenderer;
import pepin.pepeforge.tools.chisel.ChiselDefinition;
import pepin.pepeforge.tools.scythe.ScytheTier;
import pepin.pepeforge.weapons.anchor.AnchorDefinition;
import pepin.pepeforge.weapons.crescentbow.CrescentBowDefinition;
import pepin.pepeforge.weapons.crescentkhopesh.CrescentKhopeshSettings;
import pepin.pepeforge.weapons.crescentspear.CrescentSpearDefinition;
import pepin.pepeforge.weapons.crimsonsword.CrimsonSwordManager;
import pepin.pepeforge.weapons.emberfang.EmberfangItemUpdater;
import pepin.pepeforge.weapons.greatsword.GreatswordDefinition;
import pepin.pepeforge.weapons.greatsword.GreatswordTier;
import pepin.pepeforge.weapons.katana.KatanaDefinition;
import pepin.pepeforge.weapons.obsidianglaive.ObsidianGlaiveItemState;
import pepin.pepeforge.weapons.rapier.RapierItemUpdater;
import pepin.pepeforge.weapons.rapier.RapierTier;
import pepin.pepeforge.weapons.solarshield.SolarShieldVisualUpdater;
import pepin.pepeforge.weapons.stormcleaver.StormcleaverDefinition;
import pepin.pepeforge.weapons.throwingknife.ThrowingKnifeDefinition;
import pepin.pepeforge.weapons.windblade.WindBladeTier;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class DefaultItemRegistryFactory {

    private DefaultItemRegistryFactory() {
    }

    public static ItemRegistry create(BaseItemBuilder builder, ItemTextRenderer textRenderer,
                                      ObsidianGlaiveItemState glaiveItemState,
                                      RapierItemUpdater rapierUpdater,
                                      CrescentKhopeshSettings khopeshSettings,
                                      CrimsonSwordManager crimsonSwordManager,
                                      SolarShieldVisualUpdater solarShieldUpdater,
                                      EmberfangItemUpdater emberfangUpdater) {
        Objects.requireNonNull(builder);
        List<ItemCreator> creators = new ArrayList<>();
        creators.add(standard(builder, new ItemSpec(CrescentBowDefinition.ITEM_ID,
                CrescentBowDefinition.BASE_MATERIAL, CrescentBowDefinition.LANG_PATH,
                CrescentBowDefinition.TRANSLATION_KEY_BASE, CrescentBowDefinition.LORE_LINE_COUNT,
                CrescentBowDefinition.RARITY, CrescentBowDefinition.NAME_COLOR,
                CrescentBowDefinition.CUSTOM_MODEL_DATA, CrescentBowDefinition.MODEL_KEY, List.of())));
        creators.add(standard(builder, new ItemSpec(CrescentSpearDefinition.ITEM_ID,
                CrescentSpearDefinition.BASE_MATERIAL, CrescentSpearDefinition.LANG_PATH,
                CrescentSpearDefinition.TRANSLATION_KEY_BASE, CrescentSpearDefinition.LORE_LINE_COUNT,
                CrescentSpearDefinition.RARITY, CrescentSpearDefinition.NAME_COLOR,
                CrescentSpearDefinition.CUSTOM_MODEL_DATA, CrescentSpearDefinition.MODEL_KEY, List.of())));
        creators.add(new CrescentKhopeshItemCreator(builder, textRenderer, khopeshSettings));
        creators.add(new ObsidianGlaiveItemCreator(builder, glaiveItemState));
        creators.add(standard(builder, new ItemSpec(ChiselDefinition.ITEM_ID, ChiselDefinition.BASE_MATERIAL,
                ChiselDefinition.LANG_PATH, ChiselDefinition.TRANSLATION_KEY_BASE,
                ChiselDefinition.LORE_LINE_COUNT, ChiselDefinition.RARITY, ChiselDefinition.NAME_COLOR,
                ChiselDefinition.CUSTOM_MODEL_DATA, ChiselDefinition.MODEL_KEY, List.of())));
        creators.add(standard(builder, new ItemSpec(KatanaDefinition.ITEM_ID, KatanaDefinition.BASE_MATERIAL,
                KatanaDefinition.LANG_PATH, KatanaDefinition.TRANSLATION_KEY_BASE,
                KatanaDefinition.LORE_LINE_COUNT, KatanaDefinition.RARITY, KatanaDefinition.NAME_COLOR,
                KatanaDefinition.CUSTOM_MODEL_DATA, KatanaDefinition.MODEL_KEY,
                List.of(new ItemAttributeSpec(Attribute.ATTACK_DAMAGE, "attack_damage",
                                KatanaDefinition.ATTACK_DAMAGE),
                        new ItemAttributeSpec(Attribute.ATTACK_SPEED, "attack_speed",
                                KatanaDefinition.ATTACK_SPEED),
                        new ItemAttributeSpec(Attribute.ENTITY_INTERACTION_RANGE, "attack_range",
                                KatanaDefinition.ATTACK_RANGE_BONUS)))));
        for (WindBladeTier tier : WindBladeTier.values()) {
            creators.add(standard(builder, new ItemSpec(tier.itemId(), tier.baseMaterial(), tier.langPath(),
                    tier.translationKeyBase(), tier.loreLineCount(), tier.rarity(), tier.nameColor(),
                    tier.customModelData(), tier.modelKey(),
                    List.of(new ItemAttributeSpec(Attribute.ATTACK_DAMAGE, "attack_damage", tier.attackDamage()),
                            new ItemAttributeSpec(Attribute.ATTACK_SPEED, "attack_speed", tier.attackSpeed())))));
        }
        for (GreatswordTier tier : GreatswordTier.values()) {
            creators.add(standard(builder, new ItemSpec(tier.itemId(), tier.baseMaterial(), tier.langPath(),
                    tier.translationKeyBase(), tier.loreLineCount(), tier.rarity(), tier.nameColor(),
                    tier.customModelData(), tier.modelKey(),
                    List.of(new ItemAttributeSpec(Attribute.ATTACK_DAMAGE, "attack_damage", tier.attackDamage()),
                            new ItemAttributeSpec(Attribute.ATTACK_SPEED, "attack_speed", GreatswordDefinition.ATTACK_SPEED_MODIFIER)))));
        }
        for (RapierTier tier : RapierTier.values()) {
            creators.add(new RapierItemCreator(builder, rapierUpdater, tier));
        }
        for (ScytheTier tier : ScytheTier.values()) {
            creators.add(standard(builder, new ItemSpec(tier.itemId(), tier.baseMaterial(), tier.langPath(),
                    tier.translationKeyBase(), tier.loreLineCount(), tier.rarity(), tier.nameColor(),
                    tier.customModelData(), tier.modelKey(), List.of())));
        }
        creators.add(new CrimsonSwordItemCreator(builder, crimsonSwordManager));
        creators.add(new SolarShieldItemCreator(builder, solarShieldUpdater));
        creators.add(standard(builder, new ItemSpec(AnchorDefinition.ITEM_ID, AnchorDefinition.BASE_MATERIAL,
                AnchorDefinition.LANG_PATH, AnchorDefinition.TRANSLATION_KEY_BASE, AnchorDefinition.LORE_LINE_COUNT,
                AnchorDefinition.RARITY, AnchorDefinition.NAME_COLOR, 0, AnchorDefinition.MODEL_KEY,
                List.of(new ItemAttributeSpec(Attribute.ATTACK_DAMAGE, "attack_damage",
                                AnchorDefinition.ATTACK_DAMAGE),
                        new ItemAttributeSpec(Attribute.ATTACK_SPEED, "attack_speed",
                                AnchorDefinition.ATTACK_SPEED)))));
        creators.add(standard(builder, new ItemSpec(ThrowingKnifeDefinition.ITEM_ID,
                ThrowingKnifeDefinition.BASE_MATERIAL, ThrowingKnifeDefinition.LANG_PATH,
                ThrowingKnifeDefinition.TRANSLATION_KEY_BASE, ThrowingKnifeDefinition.LORE_LINE_COUNT,
                ThrowingKnifeDefinition.RARITY, ThrowingKnifeDefinition.NAME_COLOR,
                ThrowingKnifeDefinition.CUSTOM_MODEL_DATA, ThrowingKnifeDefinition.MODEL_KEY, List.of(), 16)));
        creators.add(standard(builder, new ItemSpec(StormcleaverDefinition.ITEM_ID,
                StormcleaverDefinition.BASE_MATERIAL, StormcleaverDefinition.LANG_PATH,
                StormcleaverDefinition.TRANSLATION_KEY_BASE, StormcleaverDefinition.LORE_LINE_COUNT,
                StormcleaverDefinition.RARITY, StormcleaverDefinition.NAME_COLOR,
                StormcleaverDefinition.CUSTOM_MODEL_DATA, StormcleaverDefinition.MODEL_KEY,
                List.of(new ItemAttributeSpec(Attribute.ATTACK_DAMAGE, "attack_damage",
                                StormcleaverDefinition.ATTACK_DAMAGE),
                        new ItemAttributeSpec(Attribute.ATTACK_SPEED, "attack_speed",
                                StormcleaverDefinition.ATTACK_SPEED)))));
        creators.add(new EmberfangItemCreator(builder, emberfangUpdater));
        return new ItemRegistry(creators);
    }

    private static ItemCreator standard(BaseItemBuilder builder, ItemSpec spec) {
        return new StandardItemCreator(builder, spec);
    }
}
