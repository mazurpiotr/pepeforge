package pepin.pepeforge.item.creator;

import org.bukkit.attribute.Attribute;
import org.bukkit.inventory.ItemStack;
import pepin.pepeforge.item.factory.BaseItemBuilder;
import pepin.pepeforge.item.factory.ItemAttributeSpec;
import pepin.pepeforge.item.factory.ItemCreator;
import pepin.pepeforge.item.factory.ItemSpec;
import pepin.pepeforge.weapons.emberfang.EmberfangDefinition;
import pepin.pepeforge.weapons.emberfang.EmberfangItemUpdater;

import java.util.List;
import java.util.Objects;

public final class EmberfangItemCreator implements ItemCreator {

    private final BaseItemBuilder builder;
    private final EmberfangItemUpdater updater;
    private final ItemSpec spec = new ItemSpec(EmberfangDefinition.ITEM_ID, EmberfangDefinition.BASE_MATERIAL,
            EmberfangDefinition.LANG_PATH, EmberfangDefinition.TRANSLATION_KEY_BASE,
            EmberfangDefinition.LORE_LINE_COUNT, EmberfangDefinition.RARITY, EmberfangDefinition.NAME_COLOR,
            EmberfangDefinition.CUSTOM_MODEL_DATA, EmberfangDefinition.MODEL_KEY,
            List.of(new ItemAttributeSpec(Attribute.ATTACK_DAMAGE, "attack_damage",
                            EmberfangDefinition.ATTACK_DAMAGE_ATTRIBUTE),
                    new ItemAttributeSpec(Attribute.ENTITY_INTERACTION_RANGE, "attack_range",
                            EmberfangDefinition.ATTACK_RANGE_BONUS)));

    public EmberfangItemCreator(BaseItemBuilder builder, EmberfangItemUpdater updater) {
        this.builder = Objects.requireNonNull(builder);
        this.updater = Objects.requireNonNull(updater);
    }

    @Override
    public ItemSpec spec() {
        return spec;
    }

    @Override
    public ItemStack create() {
        ItemStack item = builder.create(spec);
        updater.updateText(item);
        return item;
    }
}
