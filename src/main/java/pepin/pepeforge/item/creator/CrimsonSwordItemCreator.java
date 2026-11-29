package pepin.pepeforge.item.creator;

import org.bukkit.attribute.Attribute;
import org.bukkit.inventory.ItemStack;
import pepin.pepeforge.item.factory.BaseItemBuilder;
import pepin.pepeforge.item.factory.ItemAttributeSpec;
import pepin.pepeforge.item.factory.ItemCreator;
import pepin.pepeforge.item.factory.ItemSpec;
import pepin.pepeforge.weapons.crimsonsword.CrimsonSwordDefinition;
import pepin.pepeforge.weapons.crimsonsword.CrimsonSwordManager;

import java.util.List;
import java.util.Objects;

public final class CrimsonSwordItemCreator implements ItemCreator {

    private final BaseItemBuilder builder;
    private final CrimsonSwordManager manager;
    private final ItemSpec spec = new ItemSpec(CrimsonSwordDefinition.ITEM_ID,
            CrimsonSwordDefinition.BASE_MATERIAL, CrimsonSwordDefinition.LANG_PATH,
            CrimsonSwordDefinition.TRANSLATION_KEY_BASE, CrimsonSwordDefinition.LORE_LINE_COUNT,
            CrimsonSwordDefinition.RARITY, CrimsonSwordDefinition.NAME_COLOR,
            CrimsonSwordDefinition.CUSTOM_MODEL_DATA, CrimsonSwordDefinition.MODEL_KEY,
            List.of(new ItemAttributeSpec(Attribute.ATTACK_DAMAGE, "attack_damage",
                            CrimsonSwordDefinition.ATTACK_DAMAGE),
                    new ItemAttributeSpec(Attribute.ATTACK_SPEED, "attack_speed",
                            CrimsonSwordDefinition.ATTACK_SPEED)));

    public CrimsonSwordItemCreator(BaseItemBuilder builder, CrimsonSwordManager manager) {
        this.builder = Objects.requireNonNull(builder);
        this.manager = Objects.requireNonNull(manager);
    }

    @Override
    public ItemSpec spec() {
        return spec;
    }

    @Override
    public ItemStack create() {
        ItemStack item = builder.create(spec);
        manager.initialize(item);
        return item;
    }
}
