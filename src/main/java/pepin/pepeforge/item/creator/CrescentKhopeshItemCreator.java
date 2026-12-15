package pepin.pepeforge.item.creator;

import org.bukkit.attribute.Attribute;
import org.bukkit.inventory.ItemStack;
import pepin.pepeforge.item.factory.BaseItemBuilder;
import pepin.pepeforge.item.factory.ItemAttributeSpec;
import pepin.pepeforge.item.factory.ItemCreator;
import pepin.pepeforge.item.factory.ItemSpec;
import pepin.pepeforge.item.text.ItemTextData;
import pepin.pepeforge.item.text.ItemTextRenderer;
import pepin.pepeforge.item.text.TextValue;
import pepin.pepeforge.weapons.crescentkhopesh.CrescentKhopeshDefinition;
import pepin.pepeforge.weapons.crescentkhopesh.CrescentKhopeshSettings;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public final class CrescentKhopeshItemCreator implements ItemCreator {

    private final BaseItemBuilder builder;
    private final ItemTextRenderer renderer;
    private final CrescentKhopeshSettings settings;
    private final ItemSpec spec = new ItemSpec(CrescentKhopeshDefinition.ITEM_ID,
            CrescentKhopeshDefinition.BASE_MATERIAL, CrescentKhopeshDefinition.LANG_PATH,
            CrescentKhopeshDefinition.TRANSLATION_KEY_BASE, CrescentKhopeshDefinition.LORE_LINE_COUNT,
            CrescentKhopeshDefinition.RARITY, CrescentKhopeshDefinition.NAME_COLOR,
            CrescentKhopeshDefinition.CUSTOM_MODEL_DATA, CrescentKhopeshDefinition.MODEL_KEY,
            List.of(new ItemAttributeSpec(Attribute.ATTACK_DAMAGE, "attack_damage",
                            CrescentKhopeshDefinition.BASE_ATTACK_DAMAGE - 1.0D),
                    new ItemAttributeSpec(Attribute.ATTACK_SPEED, "attack_speed", -2.4D)));

    public CrescentKhopeshItemCreator(BaseItemBuilder builder, ItemTextRenderer renderer,
                                      CrescentKhopeshSettings settings) {
        this.builder = Objects.requireNonNull(builder);
        this.renderer = Objects.requireNonNull(renderer);
        this.settings = Objects.requireNonNull(settings);
    }

    @Override
    public ItemSpec spec() {
        return spec;
    }

    @Override
    public ItemStack create() {
        ItemStack item = builder.create(spec);
        applyText(renderer, settings, item);
        return item;
    }

    /** Renders the lore that names the configured Moonstrike settings. */
    public static void applyText(ItemTextRenderer renderer, CrescentKhopeshSettings settings, ItemStack item) {
        renderer.apply(item, CrescentKhopeshDefinition.TEXT, ItemTextData.values(Map.of(
                "hits", TextValue.literal(String.valueOf(settings.hitsRequired())).colored("dark_aqua"),
                "mode", TextValue.translated("dynamic_text.mode_"
                        + settings.mode().name().toLowerCase(Locale.ROOT), Map.of()).colored("dark_aqua"),
                "shield_limit", TextValue.literal(renderer.formatNumber(settings.shieldLimit()))
                        .colored("dark_aqua"))));
    }
}
