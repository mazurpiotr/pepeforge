package pepin.pepeforge.item.creator;

import org.bukkit.inventory.ItemStack;
import pepin.pepeforge.item.factory.BaseItemBuilder;
import pepin.pepeforge.item.factory.ItemCreator;
import pepin.pepeforge.item.factory.ItemSpec;

import java.util.Objects;

public final class StandardItemCreator implements ItemCreator {

    private final BaseItemBuilder builder;
    private final ItemSpec spec;

    public StandardItemCreator(BaseItemBuilder builder, ItemSpec spec) {
        this.builder = Objects.requireNonNull(builder);
        this.spec = Objects.requireNonNull(spec);
    }

    @Override
    public ItemSpec spec() {
        return spec;
    }

    @Override
    public ItemStack create() {
        return builder.create(spec);
    }
}
