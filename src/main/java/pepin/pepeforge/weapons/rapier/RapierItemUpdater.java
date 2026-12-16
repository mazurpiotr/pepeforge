package pepin.pepeforge.weapons.rapier;

import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.item.text.TextValue;
import pepin.pepeforge.item.text.ItemTextRenderer;
import pepin.pepeforge.item.text.ItemTextDefinition;
import pepin.pepeforge.item.text.ItemTextData;
import pepin.pepeforge.util.itemmeta.AttackAnimationCompat;
import pepin.pepeforge.util.itemmeta.ItemMetaCompat;
import pepin.pepeforge.util.persistence.PersistentDataCompat;

import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

public final class RapierItemUpdater {
    private static final PersistentDataType<String, String> STRING_TYPE = Objects.requireNonNull(PersistentDataType.STRING);

    private final JavaPlugin plugin;
    private final ItemTextRenderer textRenderer;
    private final RapierSettings settings;
    private final IceRapierSettings iceSettings;
    private final NamespacedKey itemIdKey;
    private final NamespacedKey wearKey;
    private final NamespacedKey modeKey;
    private final NamespacedKey revisionKey;
    /** Vanilla freeze meter value at which an entity is fully frozen and takes freezing damage. */
    static final int FULL_FREEZE_TICKS = 140;
    private final String revision = UUID.randomUUID().toString();
    private final AtomicBoolean animationWarningLogged = new AtomicBoolean();

    public RapierItemUpdater(JavaPlugin plugin, ItemTextRenderer textRenderer,
                             RapierSettings settings, IceRapierSettings iceSettings) {
        this.plugin = Objects.requireNonNull(plugin);
        this.textRenderer = Objects.requireNonNull(textRenderer);
        this.settings = Objects.requireNonNull(settings);
        this.iceSettings = Objects.requireNonNull(iceSettings);
        this.itemIdKey = new NamespacedKey(plugin, "item_id");
        this.wearKey = new NamespacedKey(plugin, "ice_rapier_wear");
        this.modeKey = new NamespacedKey(plugin, "rapier_mode");
        this.revisionKey = new NamespacedKey(plugin, "rapier_revision");
    }

    public RapierTier getTier(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return RapierTier.fromItemId(PersistentDataCompat.get(
                item.getItemMeta().getPersistentDataContainer(), itemIdKey, STRING_TYPE));
    }

    public RapierMode getMode(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return RapierMode.THRUST;
        return RapierMode.fromStoredValue(PersistentDataCompat.get(
                item.getItemMeta().getPersistentDataContainer(), modeKey, STRING_TYPE));
    }

    public boolean refresh(ItemStack item) {
        RapierTier tier = getTier(item);
        if (tier == null) return false;
        ItemMeta meta = item.getItemMeta();
        boolean currentRevision = revision.equals(PersistentDataCompat.get(
                meta.getPersistentDataContainer(), revisionKey, STRING_TYPE));
        boolean currentWear = tier != RapierTier.ICE || meta instanceof Damageable durability
                && durability.hasMaxDamage() && durability.getMaxDamage() == iceSettings.maxDurability()
                && durability.getDamage() == PersistentDataCompat.getOrDefault(
                        meta.getPersistentDataContainer(), wearKey, PersistentDataType.INTEGER, -1);
        if (currentRevision && currentWear) return false;
        updateMode(item, getMode(item));
        return true;
    }

    public void updateMode(ItemStack item, RapierMode mode) {
        RapierTier tier = getTier(item);
        if (tier == null) return;
        Objects.requireNonNull(mode, "Rapier mode");
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(modeKey, STRING_TYPE, mode.name());
        meta.getPersistentDataContainer().set(revisionKey, STRING_TYPE, revision);
        ItemMetaCompat.setItemModel(meta, tier.modelKey());
        double attackDamage = settings.attackDamage(tier);
        if (tier == RapierTier.ICE) {
            if (!(meta instanceof Damageable durability)) throw new IllegalStateException("Ice Rapier requires damageable item metadata");
            int maximum = iceSettings.maxDurability();
            if (durability.hasMaxDamage() && durability.getMaxDamage() != maximum) {
                int oldMaximum = Math.max(1, durability.getMaxDamage());
                int scaledWear = (int) Math.round((double) durability.getDamage() * maximum / oldMaximum);
                durability.setDamage(Math.max(0, Math.min(maximum - 1, scaledWear)));
            }
            durability.setMaxDamage(maximum);
            attackDamage = iceSettings.attackDamage(durability.getDamage(), maximum);
            meta.getPersistentDataContainer().set(wearKey, PersistentDataType.INTEGER, durability.getDamage());
        }
        replaceAttribute(meta, tier, Attribute.ATTACK_DAMAGE, "attack_damage", attackDamage - 1.0D);
        replaceAttribute(meta, tier, Attribute.ATTACK_SPEED, "attack_speed", settings.attackSpeed() - 4.0D);
        replaceAttribute(meta, tier, Attribute.ENTITY_INTERACTION_RANGE, "attack_range", mode.attackRangeBonus());

        item.setItemMeta(meta);
        applyText(item, tier, mode);
        if (!AttackAnimationCompat.apply(item, mode == RapierMode.THRUST) && animationWarningLogged.compareAndSet(false, true)) {
            plugin.getLogger().warning("This server has no supported attack animation API. Rapiers retain their combat modes but use the default client animation.");
        }
    }

    private void replaceAttribute(ItemMeta meta, RapierTier tier, Attribute attribute, String suffix, double amount) {
        NamespacedKey key = new NamespacedKey("pepeforge", tier.itemId() + "_" + suffix);
        ItemMetaCompat.removeAttributeModifier(meta, attribute, key);
        ItemMetaCompat.addMainHandAttribute(meta, attribute, tier.itemId() + "_" + suffix, amount);
    }

    /** Renders the lore: the active mode with its effect, then the Ice Rapier freezing and wear lines. */
    private void applyText(ItemStack item, RapierTier tier, RapierMode mode) {
        ItemTextDefinition definition = new ItemTextDefinition(tier.langPath(), tier.translationKeyBase(),
                tier.rarity(), tier.nameColor());
        List<TextValue> modeLines = new ArrayList<>(List.of(
                dynamic(mode.modeKey() + "_1"), dynamic(mode.modeKey() + "_2")));
        if (mode == RapierMode.THRUST && settings.frontalBonusEnabled()) {
            TextValue percent = TextValue.literal(textRenderer.formatNumber(settings.frontalBonusPercent()))
                    .colored("dark_aqua");
            modeLines.add(TextValue.translated("dynamic_text.frontal_1", Map.of("percent", percent)));
            modeLines.add(dynamic("frontal_2"));
        }
        Map<String, TextValue> values = Map.of("mode_title", dynamic("mode_title_" + mode.modeKey()));
        ItemTextData data = ItemTextData.values(values).withBlock("mode", modeLines);
        if (tier == RapierTier.ICE) {
            data = ItemTextData.values(Map.of(
                    "mode_title", values.get("mode_title"),
                    "max_damage", TextValue.literal(textRenderer.formatNumber(iceSettings.maxDamage())).colored("dark_aqua"),
                    "min_damage", TextValue.literal(textRenderer.formatNumber(iceSettings.minDamage())).colored("dark_aqua")))
                    .withBlock("mode", modeLines)
                    // Below the vanilla full-freeze threshold, the freeze meter only slows its target.
                    .withBlock("freeze", iceSettings.freezeTicks() >= FULL_FREEZE_TICKS
                            ? List.of(dynamic("freeze_1"), dynamic("freeze_2"))
                            : List.of(dynamic("freeze_slow")));
        }
        textRenderer.apply(item, definition, data);
    }

    private static TextValue dynamic(String key) {
        return TextValue.translated("dynamic_text." + key, Map.of());
    }
}
