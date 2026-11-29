package pepin.pepeforge.item.creator;

import org.bukkit.inventory.ItemStack;
import pepin.pepeforge.item.factory.BaseItemBuilder;
import pepin.pepeforge.item.factory.ItemCreator;
import pepin.pepeforge.item.factory.ItemSpec;
import pepin.pepeforge.weapons.rapier.RapierItemUpdater;
import pepin.pepeforge.weapons.rapier.RapierMode;
import pepin.pepeforge.weapons.rapier.RapierTier;

import java.util.List;
import java.util.Objects;

public final class RapierItemCreator implements ItemCreator {

    private final BaseItemBuilder builder;
    private final RapierItemUpdater updater;
    private final ItemSpec spec;

    public RapierItemCreator(BaseItemBuilder builder, RapierItemUpdater updater, RapierTier tier) {
        this.builder = Objects.requireNonNull(builder);
        this.updater = Objects.requireNonNull(updater);
        Objects.requireNonNull(tier);
        this.spec = new ItemSpec(tier.itemId(), tier.baseMaterial(), tier.langPath(), tier.translationKeyBase(),
                tier.loreLineCount(), tier.rarity(), tier.nameColor(), tier.customModelData(), tier.modelKey(), List.of());
    }

    @Override
    public ItemSpec spec() {
        return spec;
    }

    @Override
    public ItemStack create() {
        ItemStack item = builder.create(spec);
        updater.updateMode(item, RapierMode.THRUST);
        return item;
    }
}
