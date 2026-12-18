package pepin.pepeforge.item.creator;

import org.bukkit.inventory.ItemStack;
import pepin.pepeforge.item.factory.BaseItemBuilder;
import pepin.pepeforge.item.factory.ItemCreator;
import pepin.pepeforge.item.factory.ItemSpec;
import pepin.pepeforge.weapons.solarshield.SolarShieldDefinition;
import pepin.pepeforge.weapons.solarshield.SolarShieldVisualUpdater;

import java.util.List;
import java.util.Objects;

public final class SolarShieldItemCreator implements ItemCreator {

    private final BaseItemBuilder builder;
    private final SolarShieldVisualUpdater updater;
    private final ItemSpec spec = new ItemSpec(SolarShieldDefinition.ITEM_ID,
            SolarShieldDefinition.BASE_MATERIAL, SolarShieldDefinition.LANG_PATH,
            SolarShieldDefinition.TRANSLATION_KEY_BASE, SolarShieldDefinition.LORE_LINE_COUNT,
            SolarShieldDefinition.RARITY, SolarShieldDefinition.NAME_COLOR,
            SolarShieldDefinition.CUSTOM_MODEL_DATA_0, SolarShieldDefinition.MODEL_KEY_0, List.of());

    public SolarShieldItemCreator(BaseItemBuilder builder, SolarShieldVisualUpdater updater) {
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
        updater.updateVisuals(item, 0);
        return item;
    }
}
