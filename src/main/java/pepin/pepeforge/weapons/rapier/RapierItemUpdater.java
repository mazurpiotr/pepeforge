package pepin.pepeforge.weapons.rapier;

import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.item.ItemRarity;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.util.ColorUtil;
import pepin.pepeforge.util.itemmeta.AttackAnimationCompat;
import pepin.pepeforge.util.itemmeta.DataComponentCompat;
import pepin.pepeforge.util.itemmeta.ItemMetaCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

public final class RapierItemUpdater {
    private static final PersistentDataType<String, String> STRING_TYPE = Objects.requireNonNull(PersistentDataType.STRING);

    private final JavaPlugin plugin;
    private final PluginLang lang;
    private final RapierSettings settings;
    private final IceRapierSettings iceSettings;
    private final NamespacedKey itemIdKey;
    private final NamespacedKey wearKey;
    private final NamespacedKey modeKey;
    private final NamespacedKey revisionKey;
    private final String revision = UUID.randomUUID().toString();
    private final AtomicBoolean animationWarningLogged = new AtomicBoolean();

    public RapierItemUpdater(JavaPlugin plugin, PluginLang lang, RapierSettings settings, IceRapierSettings iceSettings) {
        this.plugin = Objects.requireNonNull(plugin);
        this.lang = Objects.requireNonNull(lang);
        this.settings = Objects.requireNonNull(settings);
        this.iceSettings = Objects.requireNonNull(iceSettings);
        this.itemIdKey = new NamespacedKey(plugin, "item_id");
        this.wearKey = new NamespacedKey(plugin, "ice_rapier_wear");
        this.modeKey = new NamespacedKey(plugin, "rapier_mode");
        this.revisionKey = new NamespacedKey(plugin, "rapier_revision");
    }

    public RapierTier getTier(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return RapierTier.fromItemId(item.getItemMeta().getPersistentDataContainer().get(itemIdKey, STRING_TYPE));
    }

    public RapierMode getMode(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return RapierMode.THRUST;
        return RapierMode.fromStoredValue(item.getItemMeta().getPersistentDataContainer().get(modeKey, STRING_TYPE));
    }

    public boolean refresh(ItemStack item) {
        RapierTier tier = getTier(item);
        if (tier == null) return false;
        ItemMeta meta = item.getItemMeta();
        boolean currentRevision = revision.equals(meta.getPersistentDataContainer().get(revisionKey, STRING_TYPE));
        boolean currentWear = tier != RapierTier.ICE || meta instanceof Damageable durability
                && durability.hasMaxDamage() && durability.getMaxDamage() == iceSettings.maxDurability()
                && durability.getDamage() == meta.getPersistentDataContainer().getOrDefault(wearKey, PersistentDataType.INTEGER, -1);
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

        String serverLanguage = plugin.getConfig().getString("translations.server_language", "en_us");
        List<String> lore = new ArrayList<>(
                trimLore(lang.getItemLoreForLang(tier.langPath(), serverLanguage), tier.loreLineCount()));
        int rarityIndex = findRarityLineIndex(lore);
        if (rarityIndex >= 0) lore.set(rarityIndex, tier.rarity().formatLegacy(lore.get(rarityIndex)));
        List<String> colors = buildLoreColors(lore, tier.rarity());
        lore.add(lang.getTextForLang("items." + tier.langPath() + ".mode_lore." + mode.modeKey(), serverLanguage));
        colors.add(null);
        ItemMetaCompat.setLore(meta, lore);
        item.setItemMeta(meta);
        if (plugin.getConfig().getBoolean("translations.use_client_side", true)
                && pepin.pepeforge.util.env.ServerEnv.hasDataComponentApi()) {
            List<String> keys = new ArrayList<>();
            for (int i = 1; i <= tier.loreLineCount(); i++) keys.add(tier.translationKeyBase() + ".lore." + i);
            keys.add(tier.translationKeyBase() + ".mode." + mode.modeKey());
            DataComponentCompat.applyTranslatableItemTextData(item, tier.translationKeyBase() + ".name",
                    tier.nameColor().colorName(), keys, colors);
        }
        if (!AttackAnimationCompat.apply(item, mode == RapierMode.THRUST) && animationWarningLogged.compareAndSet(false, true)) {
            plugin.getLogger().warning("This server has no supported attack animation API. Rapiers retain their combat modes but use the default client animation.");
        }
    }

    private void replaceAttribute(ItemMeta meta, RapierTier tier, Attribute attribute, String suffix, double amount) {
        NamespacedKey key = new NamespacedKey("pepeforge", tier.itemId() + "_" + suffix);
        var modifiers = meta.getAttributeModifiers(attribute);
        if (modifiers != null) for (AttributeModifier modifier : new ArrayList<>(modifiers)) {
            if (key.equals(modifier.getKey())) meta.removeAttributeModifier(attribute, modifier);
        }
        ItemMetaCompat.addMainHandAttribute(meta, attribute, tier.itemId() + "_" + suffix, amount);
    }

    private List<String> trimLore(List<String> lore, int maxLines) {
        return lore.size() <= maxLines ? lore : new ArrayList<>(lore.subList(0, maxLines));
    }

    private int findRarityLineIndex(List<String> lore) {
        if (lore.isEmpty()) return -1;
        int last = lore.size() - 1;
        return ColorUtil.stripLeadingColorCodes(lore.get(last)).matches("-+") ? last - 1 : last;
    }

    private List<String> buildLoreColors(List<String> lore, ItemRarity rarity) {
        int rarityIndex = findRarityLineIndex(lore);
        List<String> colors = new ArrayList<>(lore.size());
        for (int i = 0; i < lore.size(); i++) colors.add(i == rarityIndex ? rarity.colorName() : null);
        return colors;
    }
}
