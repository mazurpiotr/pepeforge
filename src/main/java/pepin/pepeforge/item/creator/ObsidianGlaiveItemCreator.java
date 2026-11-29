package pepin.pepeforge.item.creator;

import org.bukkit.inventory.ItemStack;
import pepin.pepeforge.item.factory.BaseItemBuilder;
import pepin.pepeforge.item.factory.ItemCreator;
import pepin.pepeforge.item.factory.ItemSpec;
import pepin.pepeforge.weapons.obsidianglaive.ObsidianGlaiveDefinition;
import pepin.pepeforge.weapons.obsidianglaive.ObsidianGlaiveItemState;

import java.util.List;
import java.util.Objects;

public final class ObsidianGlaiveItemCreator implements ItemCreator {

    private final BaseItemBuilder builder;
    private final ObsidianGlaiveItemState itemState;
    private final ItemSpec spec = new ItemSpec(ObsidianGlaiveDefinition.ITEM_ID,
            ObsidianGlaiveDefinition.BASE_MATERIAL, ObsidianGlaiveDefinition.LANG_PATH,
            ObsidianGlaiveDefinition.TRANSLATION_KEY_BASE, ObsidianGlaiveDefinition.LORE_LINE_COUNT,
            ObsidianGlaiveDefinition.RARITY, ObsidianGlaiveDefinition.NAME_COLOR,
            ObsidianGlaiveDefinition.CUSTOM_MODEL_DATA, ObsidianGlaiveDefinition.MODEL_KEY, List.of());

    public ObsidianGlaiveItemCreator(BaseItemBuilder builder, ObsidianGlaiveItemState itemState) {
        this.builder = Objects.requireNonNull(builder);
        this.itemState = Objects.requireNonNull(itemState);
    }

    @Override
    public ItemSpec spec() {
        return spec;
    }

    @Override
    public ItemStack create() {
        ItemStack item = builder.create(spec);
        itemState.prepare(item, 0);
        return item;
    }
}
