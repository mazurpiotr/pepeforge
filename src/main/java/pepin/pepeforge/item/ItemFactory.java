package pepin.pepeforge.item;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NonNull;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.tools.chisel.ChiselDefinition;
import pepin.pepeforge.tools.scythe.ScytheTier;
import pepin.pepeforge.util.ColorUtil;
import pepin.pepeforge.util.itemmeta.ItemMetaCompat;
import pepin.pepeforge.util.itemmeta.DataComponentCompat;
import pepin.pepeforge.util.itemmeta.AttackAnimationCompat;
import pepin.pepeforge.util.itemmeta.AttackRangeCompat;
import pepin.pepeforge.weapons.obsidianglaive.ObsidianGlaiveDefinition;
import pepin.pepeforge.weapons.obsidianglaive.ObsidianGlaiveSettings;
import pepin.pepeforge.weapons.crescentbow.CrescentBowDefinition;
import pepin.pepeforge.weapons.crescentspear.CrescentSpearDefinition;
import pepin.pepeforge.weapons.crescentkhopesh.CrescentKhopeshDefinition;
import pepin.pepeforge.weapons.crimsonsword.CrimsonSwordDefinition;
import pepin.pepeforge.weapons.crimsonsword.CrimsonSwordManager;
import pepin.pepeforge.weapons.greatsword.GreatswordTier;
import pepin.pepeforge.weapons.rapier.RapierMode;
import pepin.pepeforge.weapons.rapier.RapierSettings;
import pepin.pepeforge.weapons.rapier.RapierTier;
import pepin.pepeforge.weapons.rapier.IceRapierSettings;
import pepin.pepeforge.weapons.katana.KatanaDefinition;
import pepin.pepeforge.weapons.solarshield.SolarShieldDefinition;
import pepin.pepeforge.weapons.windblade.WindBladeTier;
import pepin.pepeforge.weapons.anchor.AnchorDefinition;
import pepin.pepeforge.weapons.throwingknife.ThrowingKnifeDefinition;
import pepin.pepeforge.weapons.stormcleaver.StormcleaverDefinition;
import pepin.pepeforge.weapons.emberfang.EmberfangDefinition;
import pepin.pepeforge.weapons.emberfang.EmberfangTextManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

public final class ItemFactory {

    private static final List<String> CANONICAL_ITEM_IDS = List.of(
            ItemIds.CRESCENT_BOW,
            ItemIds.CRESCENT_SPEAR,
            ItemIds.CRESCENT_KHOPESH,
            ItemIds.OBSIDIAN_GLAIVE,
            ItemIds.CHISEL,
            ItemIds.KATANA,
            ItemIds.IRON_WIND_BLADE,
            ItemIds.DIAMOND_WIND_BLADE,
            ItemIds.NETHERITE_WIND_BLADE,
            ItemIds.IRON_GREATSWORD,
            ItemIds.DIAMOND_GREATSWORD,
            ItemIds.NETHERITE_GREATSWORD,
            ItemIds.IRON_RAPIER,
            ItemIds.DIAMOND_RAPIER,
            ItemIds.NETHERITE_RAPIER,
            ItemIds.ICE_RAPIER,
            ItemIds.IRON_SCYTHE,
            ItemIds.DIAMOND_SCYTHE,
            ItemIds.NETHERITE_SCYTHE,
            ItemIds.CRIMSON_SWORD,
            ItemIds.SOLAR_SHIELD,
            ItemIds.ANCHOR,
            ItemIds.THROWING_KNIFE,
            ItemIds.STORMCLEAVER,
            ItemIds.EMBERFANG);
    private static final @NonNull PersistentDataType<String, String> ITEM_ID_DATA_TYPE = Objects.requireNonNull(
            PersistentDataType.STRING);

    private final @NonNull NamespacedKey itemIdKey;
    private final JavaPlugin plugin;
    private final PluginLang lang;
    private final CrimsonSwordManager crimsonSwordManager;
    private final EmberfangTextManager emberfangTextManager;
    private final RapierSettings rapierSettings;
    private final IceRapierSettings iceRapierSettings;
    private final NamespacedKey iceRapierWearKey;
    private final NamespacedKey rapierModeKey;
    private final NamespacedKey rapierRevisionKey;
    private final String rapierRevision = UUID.randomUUID().toString();
    private final AtomicBoolean animationWarningLogged = new AtomicBoolean();
    private final AtomicBoolean glaiveRangeWarningLogged = new AtomicBoolean();
    private final ObsidianGlaiveSettings glaiveSettings;
    private final NamespacedKey glaiveIdentityKey;
    private final NamespacedKey glaiveStageKey;
    private final NamespacedKey glaiveRevisionKey;
    private final NamespacedKey glaiveSuspendedKey;
    private final String glaiveRevision = UUID.randomUUID().toString();

    public ItemFactory(JavaPlugin plugin, PluginLang lang, CrimsonSwordManager crimsonSwordManager) {
        this.itemIdKey = new NamespacedKey(plugin, "item_id");
        this.plugin = plugin;
        this.lang = lang;
        this.crimsonSwordManager = crimsonSwordManager;
        this.emberfangTextManager = new EmberfangTextManager(plugin, lang);
        this.rapierSettings = RapierSettings.fromConfig(plugin.getConfig());
        this.iceRapierSettings = IceRapierSettings.fromConfig(plugin.getConfig());
        this.iceRapierWearKey = new NamespacedKey(plugin, "ice_rapier_wear");
        this.rapierModeKey = new NamespacedKey(plugin, "rapier_mode");
        this.rapierRevisionKey = new NamespacedKey(plugin, "rapier_revision");
        this.glaiveSettings = ObsidianGlaiveSettings.fromConfig(plugin.getConfig());
        this.glaiveIdentityKey = new NamespacedKey(plugin, "obsidian_glaive_identity");
        this.glaiveStageKey = new NamespacedKey(plugin, "obsidian_glaive_stage");
        this.glaiveRevisionKey = new NamespacedKey(plugin, "obsidian_glaive_revision");
        this.glaiveSuspendedKey = new NamespacedKey(plugin, "obsidian_glaive_suspended");
    }

    public ItemStack createObsidianGlaive() {
        ItemStack item = createItem(new ItemSpec(ObsidianGlaiveDefinition.ITEM_ID,
                ObsidianGlaiveDefinition.BASE_MATERIAL, ObsidianGlaiveDefinition.LANG_PATH,
                ObsidianGlaiveDefinition.TRANSLATION_KEY_BASE, ObsidianGlaiveDefinition.LORE_LINE_COUNT,
                ObsidianGlaiveDefinition.RARITY, ObsidianGlaiveDefinition.NAME_COLOR,
                ObsidianGlaiveDefinition.CUSTOM_MODEL_DATA, ObsidianGlaiveDefinition.MODEL_KEY, List.of()));
        prepareObsidianGlaive(item, 0);
        return item;
    }

    public boolean isObsidianGlaive(ItemStack item) {
        return ItemIds.OBSIDIAN_GLAIVE.equals(getItemId(item)) && isItemEnabled(ItemIds.OBSIDIAN_GLAIVE);
    }

    public String getObsidianGlaiveIdentity(ItemStack item) {
        return item != null && item.hasItemMeta() ? item.getItemMeta().getPersistentDataContainer()
                .get(glaiveIdentityKey, PersistentDataType.STRING) : null;
    }

    public int getObsidianGlaiveStage(ItemStack item) {
        return item != null && item.hasItemMeta() ? item.getItemMeta().getPersistentDataContainer()
                .getOrDefault(glaiveStageKey, PersistentDataType.INTEGER, 0) : 0;
    }

    public boolean hasCurrentGlaiveRevision(ItemStack item) {
        return item != null && item.hasItemMeta() && glaiveRevision.equals(item.getItemMeta()
                .getPersistentDataContainer().get(glaiveRevisionKey, PersistentDataType.STRING));
    }

    public boolean refreshObsidianGlaive(ItemStack item) {
        if (!ItemIds.OBSIDIAN_GLAIVE.equals(getItemId(item)) || hasCurrentGlaiveRevision(item)) {
            return false;
        }
        prepareObsidianGlaive(item, 0);
        return true;
    }

    public void beginObsidianGlaiveCombo(ItemStack item) {
        if (!ItemIds.OBSIDIAN_GLAIVE.equals(getItemId(item))) {
            return;
        }
        prepareObsidianGlaive(item, 0);
        // Crafting copies recipe metadata, so each equipment session needs a fresh token.
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(glaiveIdentityKey, PersistentDataType.STRING, UUID.randomUUID().toString());
        item.setItemMeta(meta);
    }

    public void prepareObsidianGlaive(ItemStack item, int stage) {
        if (!ItemIds.OBSIDIAN_GLAIVE.equals(getItemId(item))) {
            return;
        }
        int nextStage = glaiveSettings.stabEnabled() ? Math.max(0, Math.min(2, stage)) : 0;
        ItemMeta meta = item.getItemMeta();
        boolean suspended = meta.getPersistentDataContainer().has(glaiveSuspendedKey, PersistentDataType.BYTE);
        boolean current = glaiveRevision.equals(meta.getPersistentDataContainer()
                .get(glaiveRevisionKey, PersistentDataType.STRING))
                && meta.getPersistentDataContainer().has(glaiveIdentityKey, PersistentDataType.STRING);
        if (current) {
            int previousStage = meta.getPersistentDataContainer()
                    .getOrDefault(glaiveStageKey, PersistentDataType.INTEGER, 0);
            if (previousStage == nextStage && !suspended) {
                return;
            }
            meta.getPersistentDataContainer().remove(glaiveSuspendedKey);
            meta.getPersistentDataContainer().set(glaiveStageKey, PersistentDataType.INTEGER, nextStage);
            item.setItemMeta(meta);
            if (suspended || (previousStage == 2) != (nextStage == 2)) {
                applyGlaiveCombatState(item, nextStage == 2);
            }
            return;
        }
        if (!meta.getPersistentDataContainer().has(glaiveIdentityKey, PersistentDataType.STRING)) {
            meta.getPersistentDataContainer().set(glaiveIdentityKey, PersistentDataType.STRING, UUID.randomUUID().toString());
        }
        meta.getPersistentDataContainer().set(glaiveStageKey, PersistentDataType.INTEGER, nextStage);
        meta.getPersistentDataContainer().set(glaiveRevisionKey, PersistentDataType.STRING, glaiveRevision);
        meta.getPersistentDataContainer().remove(glaiveSuspendedKey);
        ItemMetaCompat.setItemModel(meta, ObsidianGlaiveDefinition.MODEL_KEY);
        replaceGlaiveAttribute(meta, Attribute.ATTACK_DAMAGE, "attack_damage", glaiveSettings.damage() - 1.0D);
        replaceGlaiveAttribute(meta, Attribute.ATTACK_SPEED, "attack_speed", ObsidianGlaiveDefinition.ATTACK_SPEED - 4.0D);
        item.setItemMeta(meta);
        applyGlaiveCombatState(item, nextStage == 2);
    }

    public void suspendObsidianGlaive(ItemStack item) {
        if (!ItemIds.OBSIDIAN_GLAIVE.equals(getItemId(item))) {
            return;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta.getPersistentDataContainer().has(glaiveSuspendedKey, PersistentDataType.BYTE)) {
            return;
        }
        boolean wasThrust = getObsidianGlaiveStage(item) == 2;
        meta.getPersistentDataContainer().set(glaiveStageKey, PersistentDataType.INTEGER, 0);
        meta.getPersistentDataContainer().set(glaiveSuspendedKey, PersistentDataType.BYTE, (byte) 1);
        replaceGlaiveAttribute(meta, Attribute.ENTITY_INTERACTION_RANGE, "attack_range", 0.0D);
        item.setItemMeta(meta);
        if (wasThrust) {
            applyGlaiveAnimation(item, false);
        }
        AttackRangeCompat.reset(item);
    }

    private void applyGlaiveAnimation(ItemStack item, boolean stab) {
        if (!AttackAnimationCompat.apply(item, stab) && animationWarningLogged.compareAndSet(false, true)) {
            plugin.getLogger().warning("This server has no supported attack animation API. "
                    + "Obsidian Glaive retains its combat behavior but uses the default client animation.");
        }
    }

    private void applyGlaiveCombatState(ItemStack item, boolean stab) {
        applyGlaiveAnimation(item, stab);
        boolean rangeApplied = AttackRangeCompat.apply(item,
                stab ? ObsidianGlaiveDefinition.STAB_MIN_RANGE : 0.0D,
                stab ? ObsidianGlaiveDefinition.STAB_RANGE : ObsidianGlaiveDefinition.WHACK_RANGE,
                stab ? ObsidianGlaiveDefinition.STAB_MIN_RANGE : 0.0D,
                stab ? ObsidianGlaiveDefinition.STAB_CREATIVE_RANGE : ObsidianGlaiveDefinition.WHACK_RANGE,
                stab ? 0.125D : 0.3D);
        ItemMeta meta = item.getItemMeta();
        double fallbackRange = rangeApplied ? 0.0D
                : (stab ? ObsidianGlaiveDefinition.STAB_RANGE : ObsidianGlaiveDefinition.WHACK_RANGE) - 3.0D;
        if (replaceGlaiveAttribute(meta, Attribute.ENTITY_INTERACTION_RANGE, "attack_range", fallbackRange)) {
            item.setItemMeta(meta);
        }
        if (!rangeApplied) {
            if (glaiveRangeWarningLogged.compareAndSet(false, true)) {
                plugin.getLogger().warning("This server has no supported attack range component API. "
                        + "Obsidian Glaive uses an interaction-range modifier with server-side distance validation.");
            }
        }
    }

    private boolean replaceGlaiveAttribute(ItemMeta meta, Attribute attribute, String suffix, double amount) {
        NamespacedKey key = new NamespacedKey("pepeforge", ItemIds.OBSIDIAN_GLAIVE + "_" + suffix);
        var modifiers = meta.getAttributeModifiers(attribute);
        boolean changed = false;
        if (modifiers != null) {
            for (AttributeModifier modifier : new ArrayList<>(modifiers)) {
                if (key.equals(modifier.getKey())) {
                    meta.removeAttributeModifier(attribute, modifier);
                    changed = true;
                }
            }
        }
        if (amount != 0.0D) {
            ItemMetaCompat.addMainHandAttribute(meta, attribute, ItemIds.OBSIDIAN_GLAIVE + "_" + suffix, amount);
            changed = true;
        }
        return changed;
    }

    public @NonNull ItemStack createRapier(RapierTier tier) {
        ItemStack item = createItem(new ItemSpec(
                tier.itemId(), tier.baseMaterial(), tier.langPath(), tier.translationKeyBase(),
                tier.loreLineCount(), tier.rarity(), tier.nameColor(), tier.customModelData(), tier.modelKey(),
                List.of()));
        updateRapierMode(item, RapierMode.THRUST);
        return item;
    }

    public RapierTier getRapierTier(ItemStack item) {
        String itemId = getItemId(item);
        return itemId != null && isItemEnabled(itemId) ? RapierTier.fromItemId(itemId) : null;
    }

    public RapierMode getRapierMode(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return RapierMode.THRUST;
        }
        String value = item.getItemMeta().getPersistentDataContainer().get(rapierModeKey, ITEM_ID_DATA_TYPE);
        return RapierMode.fromStoredValue(value);
    }

    public boolean refreshRapier(ItemStack item) {
        RapierTier tier = getRapierTier(item);
        if (tier == null) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        boolean currentRevision = rapierRevision.equals(meta.getPersistentDataContainer()
                .get(rapierRevisionKey, ITEM_ID_DATA_TYPE));
        boolean currentWear = tier != RapierTier.ICE || meta instanceof Damageable durability
                && durability.hasMaxDamage() && durability.getMaxDamage() == iceRapierSettings.maxDurability()
                && durability.getDamage() == meta.getPersistentDataContainer()
                        .getOrDefault(iceRapierWearKey, PersistentDataType.INTEGER, -1);
        if (currentRevision && currentWear) {
            return false;
        }
        updateRapierMode(item, getRapierMode(item));
        return true;
    }

    public void updateRapierMode(ItemStack item, RapierMode mode) {
        RapierTier tier = RapierTier.fromItemId(getItemId(item));
        if (tier == null) {
            return;
        }
        Objects.requireNonNull(mode, "Rapier mode");
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(rapierModeKey, ITEM_ID_DATA_TYPE, mode.name());
        meta.getPersistentDataContainer().set(rapierRevisionKey, ITEM_ID_DATA_TYPE, rapierRevision);
        ItemMetaCompat.setItemModel(meta, tier.modelKey());
        double attackDamage = rapierSettings.attackDamage(tier);
        if (tier == RapierTier.ICE) {
            if (!(meta instanceof Damageable durability)) {
                throw new IllegalStateException("Ice Rapier requires damageable item metadata");
            }
            int maximum = iceRapierSettings.maxDurability();
            if (durability.hasMaxDamage() && durability.getMaxDamage() != maximum) {
                int oldMaximum = Math.max(1, durability.getMaxDamage());
                int scaledWear = (int) Math.round((double) durability.getDamage() * maximum / oldMaximum);
                durability.setDamage(Math.max(0, Math.min(maximum - 1, scaledWear)));
            }
            durability.setMaxDamage(maximum);
            attackDamage = iceRapierSettings.attackDamage(durability.getDamage(), maximum);
            meta.getPersistentDataContainer().set(iceRapierWearKey, PersistentDataType.INTEGER, durability.getDamage());
        }
        replaceRapierAttribute(meta, tier, Attribute.ATTACK_DAMAGE, "attack_damage",
                attackDamage - 1.0D);
        replaceRapierAttribute(meta, tier, Attribute.ATTACK_SPEED, "attack_speed",
                rapierSettings.attackSpeed() - 4.0D);
        replaceRapierAttribute(meta, tier, Attribute.ENTITY_INTERACTION_RANGE, "attack_range",
                mode.attackRangeBonus());

        String serverLanguage = plugin.getConfig().getString("translations.server_language", "en_us");
        List<String> lore = applyRarityColor(new ArrayList<>(
                trimLore(lang.getItemLoreForLang(tier.langPath(), serverLanguage), tier.loreLineCount())),
                tier.rarity());
        List<String> colors = buildLoreColors(lore, tier.rarity());
        lore.add(lang.getTextForLang("items." + tier.langPath() + ".mode_lore." + mode.modeKey(), serverLanguage));
        colors.add(null);
        ItemMetaCompat.setLore(meta, lore);
        item.setItemMeta(meta);

        if (useClientSideTranslations()) {
            List<String> keys = buildLoreKeys(tier.translationKeyBase(), tier.loreLineCount());
            keys.add(tier.translationKeyBase() + ".mode." + mode.modeKey());
            DataComponentCompat.applyTranslatableItemTextData(item, tier.translationKeyBase() + ".name",
                    tier.nameColor().colorName(), keys, colors);
        }
        if (!AttackAnimationCompat.apply(item, mode == RapierMode.THRUST)
                && animationWarningLogged.compareAndSet(false, true)) {
            plugin.getLogger().warning("This server has no supported attack animation API. "
                    + "Rapiers retain their combat modes but use the default client animation.");
        }
    }

    private void replaceRapierAttribute(ItemMeta meta, RapierTier tier, Attribute attribute,
                                       String suffix, double amount) {
        NamespacedKey key = new NamespacedKey("pepeforge", tier.itemId() + "_" + suffix);
        var modifiers = meta.getAttributeModifiers(attribute);
        if (modifiers != null) {
            for (AttributeModifier modifier : new ArrayList<>(modifiers)) {
                if (key.equals(modifier.getKey())) {
                    meta.removeAttributeModifier(attribute, modifier);
                }
            }
        }
        ItemMetaCompat.addMainHandAttribute(meta, attribute, tier.itemId() + "_" + suffix, amount);
    }

    public @NonNull ItemStack createWindBlade(WindBladeTier tier) {
        return createItem(new ItemSpec(
                tier.itemId(),
                tier.baseMaterial(),
                tier.langPath(),
                tier.translationKeyBase(),
                tier.loreLineCount(),
                tier.rarity(),
                tier.nameColor(),
                tier.customModelData(),
                tier.modelKey(),
                List.<@NonNull ItemAttributeSpec>of(
                        new ItemAttributeSpec(Attribute.ATTACK_DAMAGE, "attack_damage", tier.attackDamage()),
                        new ItemAttributeSpec(Attribute.ATTACK_SPEED, "attack_speed", tier.attackSpeed()))));
    }

    public @NonNull ItemStack createGreatsword(GreatswordTier tier) {
        return createItem(new ItemSpec(
                tier.itemId(),
                tier.baseMaterial(),
                tier.langPath(),
                tier.translationKeyBase(),
                tier.loreLineCount(),
                tier.rarity(),
                tier.nameColor(),
                tier.customModelData(),
                tier.modelKey(),
                List.<@NonNull ItemAttributeSpec>of(
                        new ItemAttributeSpec(Attribute.ATTACK_DAMAGE, "attack_damage", tier.attackDamage()),
                        new ItemAttributeSpec(Attribute.ATTACK_SPEED, "attack_speed", tier.attackSpeed()))));
    }

    public ItemStack createCrescentBow() {
        return createItem(new ItemSpec(
                CrescentBowDefinition.ITEM_ID,
                CrescentBowDefinition.BASE_MATERIAL,
                CrescentBowDefinition.LANG_PATH,
                CrescentBowDefinition.TRANSLATION_KEY_BASE,
                CrescentBowDefinition.LORE_LINE_COUNT,
                CrescentBowDefinition.RARITY,
                CrescentBowDefinition.NAME_COLOR,
                CrescentBowDefinition.CUSTOM_MODEL_DATA,
                CrescentBowDefinition.MODEL_KEY,
                List.of()));
    }

    public ItemStack createCrescentSpear() {
        return createItem(new ItemSpec(
                CrescentSpearDefinition.ITEM_ID,
                CrescentSpearDefinition.BASE_MATERIAL,
                CrescentSpearDefinition.LANG_PATH,
                CrescentSpearDefinition.TRANSLATION_KEY_BASE,
                CrescentSpearDefinition.LORE_LINE_COUNT,
                CrescentSpearDefinition.RARITY,
                CrescentSpearDefinition.NAME_COLOR,
                CrescentSpearDefinition.CUSTOM_MODEL_DATA,
                CrescentSpearDefinition.MODEL_KEY,
                List.of()));
    }

    public ItemStack createCrescentKhopesh() {
        return createItem(new ItemSpec(
                CrescentKhopeshDefinition.ITEM_ID,
                CrescentKhopeshDefinition.BASE_MATERIAL,
                CrescentKhopeshDefinition.LANG_PATH,
                CrescentKhopeshDefinition.TRANSLATION_KEY_BASE,
                CrescentKhopeshDefinition.LORE_LINE_COUNT,
                CrescentKhopeshDefinition.RARITY,
                CrescentKhopeshDefinition.NAME_COLOR,
                CrescentKhopeshDefinition.CUSTOM_MODEL_DATA,
                CrescentKhopeshDefinition.MODEL_KEY,
                List.<@NonNull ItemAttributeSpec>of(
                        new ItemAttributeSpec(Attribute.ATTACK_DAMAGE, "attack_damage",
                                CrescentKhopeshDefinition.BASE_ATTACK_DAMAGE - 1.0D),
                        new ItemAttributeSpec(Attribute.ATTACK_SPEED, "attack_speed", -2.4D))));
    }

    public ItemStack createChisel() {
        return createItem(new ItemSpec(
                ChiselDefinition.ITEM_ID,
                ChiselDefinition.BASE_MATERIAL,
                ChiselDefinition.LANG_PATH,
                ChiselDefinition.TRANSLATION_KEY_BASE,
                ChiselDefinition.LORE_LINE_COUNT,
                ChiselDefinition.RARITY,
                ChiselDefinition.NAME_COLOR,
                ChiselDefinition.CUSTOM_MODEL_DATA,
                ChiselDefinition.MODEL_KEY,
                List.of()));
    }

    public ItemStack createKatana() {
        return createItem(new ItemSpec(
                KatanaDefinition.ITEM_ID,
                KatanaDefinition.BASE_MATERIAL,
                KatanaDefinition.LANG_PATH,
                KatanaDefinition.TRANSLATION_KEY_BASE,
                KatanaDefinition.LORE_LINE_COUNT,
                KatanaDefinition.RARITY,
                KatanaDefinition.NAME_COLOR,
                KatanaDefinition.CUSTOM_MODEL_DATA,
                KatanaDefinition.MODEL_KEY,
                List.<@NonNull ItemAttributeSpec>of(
                        new ItemAttributeSpec(Attribute.ATTACK_DAMAGE, "attack_damage", KatanaDefinition.ATTACK_DAMAGE),
                        new ItemAttributeSpec(Attribute.ATTACK_SPEED, "attack_speed", KatanaDefinition.ATTACK_SPEED),
                        new ItemAttributeSpec(Attribute.ENTITY_INTERACTION_RANGE, "attack_range",
                                KatanaDefinition.ATTACK_RANGE_BONUS))));
    }

    public @NonNull ItemStack createScythe(ScytheTier tier) {
        return createItem(new ItemSpec(
                tier.itemId(),
                tier.baseMaterial(),
                tier.langPath(),
                tier.translationKeyBase(),
                tier.loreLineCount(),
                tier.rarity(),
                tier.nameColor(),
                tier.customModelData(),
                tier.modelKey(),
                List.of()));
    }

    public ItemStack createCrimsonSword() {
        ItemStack item = new ItemStack(CrimsonSwordDefinition.BASE_MATERIAL);
        ItemMeta meta = item.getItemMeta();
        String serverLang = plugin.getConfig().getString("translations.server_language", "en_us");
        String fallbackName = CrimsonSwordDefinition.NAME_COLOR.formatLegacy(
                lang.getItemNameForLang(CrimsonSwordDefinition.LANG_PATH, serverLang));

        ItemMetaCompat.setItemName(meta, fallbackName);
        if (!useClientSideTranslations()) {
            ItemMetaCompat.setDisplayName(meta, fallbackName);
        }
        ItemMetaCompat.setCustomModelData(meta, CrimsonSwordDefinition.CUSTOM_MODEL_DATA);
        ItemMetaCompat.setItemModel(meta, CrimsonSwordDefinition.MODEL_KEY);
        ItemMetaCompat.addMainHandAttribute(
                meta,
                Attribute.ATTACK_DAMAGE,
                CrimsonSwordDefinition.ITEM_ID + "_attack_damage",
                CrimsonSwordDefinition.ATTACK_DAMAGE);
        ItemMetaCompat.addMainHandAttribute(
                meta,
                Attribute.ATTACK_SPEED,
                CrimsonSwordDefinition.ITEM_ID + "_attack_speed",
                CrimsonSwordDefinition.ATTACK_SPEED);
        meta.getPersistentDataContainer().set(itemIdKey, ITEM_ID_DATA_TYPE, CrimsonSwordDefinition.ITEM_ID);
        item.setItemMeta(meta);
        crimsonSwordManager.initialize(item);
        return item;
    }

    public ItemStack createSolarShield() {
        ItemStack item = createItem(new ItemSpec(
                SolarShieldDefinition.ITEM_ID,
                SolarShieldDefinition.BASE_MATERIAL,
                SolarShieldDefinition.LANG_PATH,
                SolarShieldDefinition.TRANSLATION_KEY_BASE,
                SolarShieldDefinition.LORE_LINE_COUNT,
                SolarShieldDefinition.RARITY,
                SolarShieldDefinition.NAME_COLOR,
                SolarShieldDefinition.CUSTOM_MODEL_DATA_0,
                SolarShieldDefinition.MODEL_KEY_0,
                List.of()));
        ItemMeta meta = item.getItemMeta();
        NamespacedKey chargesKey = new NamespacedKey(plugin, SolarShieldDefinition.CHARGES_KEY_STRING);
        meta.getPersistentDataContainer().set(chargesKey, PersistentDataType.INTEGER, 0);
        item.setItemMeta(meta);
        return item;
    }

    public ItemStack createAnchor() {
        return createItem(new ItemSpec(
                AnchorDefinition.ITEM_ID,
                AnchorDefinition.BASE_MATERIAL,
                AnchorDefinition.LANG_PATH,
                AnchorDefinition.TRANSLATION_KEY_BASE,
                AnchorDefinition.LORE_LINE_COUNT,
                AnchorDefinition.RARITY,
                AnchorDefinition.NAME_COLOR,
                0,
                AnchorDefinition.MODEL_KEY,
                List.<@NonNull ItemAttributeSpec>of(
                        new ItemAttributeSpec(Attribute.ATTACK_DAMAGE, "attack_damage", AnchorDefinition.ATTACK_DAMAGE),
                        new ItemAttributeSpec(Attribute.ATTACK_SPEED, "attack_speed", AnchorDefinition.ATTACK_SPEED))));
    }

    public ItemStack createThrowingKnife() {
        return createItem(new ItemSpec(
                ThrowingKnifeDefinition.ITEM_ID,
                ThrowingKnifeDefinition.BASE_MATERIAL,
                ThrowingKnifeDefinition.LANG_PATH,
                ThrowingKnifeDefinition.TRANSLATION_KEY_BASE,
                ThrowingKnifeDefinition.LORE_LINE_COUNT,
                ThrowingKnifeDefinition.RARITY,
                ThrowingKnifeDefinition.NAME_COLOR,
                ThrowingKnifeDefinition.CUSTOM_MODEL_DATA,
                ThrowingKnifeDefinition.MODEL_KEY,
                List.of()));
    }

    public boolean isThrowingKnife(ItemStack item) {
        return ItemIds.THROWING_KNIFE.equals(getItemId(item)) && isItemEnabled(ItemIds.THROWING_KNIFE);
    }

    public ItemStack createStormcleaver() {
        return createItem(new ItemSpec(
                StormcleaverDefinition.ITEM_ID,
                StormcleaverDefinition.BASE_MATERIAL,
                StormcleaverDefinition.LANG_PATH,
                StormcleaverDefinition.TRANSLATION_KEY_BASE,
                StormcleaverDefinition.LORE_LINE_COUNT,
                StormcleaverDefinition.RARITY,
                StormcleaverDefinition.NAME_COLOR,
                StormcleaverDefinition.CUSTOM_MODEL_DATA,
                StormcleaverDefinition.MODEL_KEY,
                List.<@NonNull ItemAttributeSpec>of(
                        new ItemAttributeSpec(Attribute.ATTACK_DAMAGE, "attack_damage", StormcleaverDefinition.ATTACK_DAMAGE),
                        new ItemAttributeSpec(Attribute.ATTACK_SPEED, "attack_speed", StormcleaverDefinition.ATTACK_SPEED))));
    }

    public ItemStack createEmberfang() {
        ItemStack item = createItem(new ItemSpec(
                EmberfangDefinition.ITEM_ID,
                EmberfangDefinition.BASE_MATERIAL,
                EmberfangDefinition.LANG_PATH,
                EmberfangDefinition.TRANSLATION_KEY_BASE,
                EmberfangDefinition.LORE_LINE_COUNT,
                EmberfangDefinition.RARITY,
                EmberfangDefinition.NAME_COLOR,
                EmberfangDefinition.CUSTOM_MODEL_DATA,
                EmberfangDefinition.MODEL_KEY,
                List.<@NonNull ItemAttributeSpec>of(new ItemAttributeSpec(
                        Attribute.ATTACK_DAMAGE,
                        "attack_damage",
                        EmberfangDefinition.ATTACK_DAMAGE_ATTRIBUTE))));
        emberfangTextManager.updateText(item);
        updateEmberfangAttackDamage(item);
        return item;
    }

    public boolean updateEmberfangText(ItemStack item) {
        if (!ItemIds.EMBERFANG.equals(getItemId(item))) {
            return false;
        }
        emberfangTextManager.updateText(item);
        updateEmberfangAttackDamage(item);
        return true;
    }

    private void updateEmberfangAttackDamage(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return;
        }

        var existingModifiers = meta.getAttributeModifiers(Attribute.ATTACK_DAMAGE);
        if (existingModifiers != null) {
            for (AttributeModifier modifier : new ArrayList<>(existingModifiers)) {
                if (EmberfangDefinition.ATTACK_DAMAGE_MODIFIER_KEY.equals(modifier.getKey())) {
                    meta.removeAttributeModifier(Attribute.ATTACK_DAMAGE, modifier);
                }
            }
        }
        ItemMetaCompat.addMainHandAttribute(
                meta,
                Attribute.ATTACK_DAMAGE,
                EmberfangDefinition.ITEM_ID + "_attack_damage",
                EmberfangDefinition.ATTACK_DAMAGE_ATTRIBUTE);
        item.setItemMeta(meta);
    }

    public double getEmberfangFireDamage() {
        return emberfangTextManager.getConfiguredFireDamage();
    }

    public void updateSolarShieldVisuals(ItemStack item, int charges) {
        if (item == null || !isSolarShield(item) || !item.hasItemMeta()) {
            return;
        }
        int clamped = Math.max(0, Math.min(SolarShieldDefinition.MAX_CHARGES, charges));
        ItemMeta meta = item.getItemMeta();
        NamespacedKey chargesKey = new NamespacedKey(plugin, SolarShieldDefinition.CHARGES_KEY_STRING);
        meta.getPersistentDataContainer().set(chargesKey, PersistentDataType.INTEGER, clamped);

        int customModelData = switch (clamped) {
            case 1 -> SolarShieldDefinition.CUSTOM_MODEL_DATA_1;
            case 2 -> SolarShieldDefinition.CUSTOM_MODEL_DATA_2;
            case 3 -> SolarShieldDefinition.CUSTOM_MODEL_DATA_3;
            default -> SolarShieldDefinition.CUSTOM_MODEL_DATA_0;
        };

        NamespacedKey modelKey = switch (clamped) {
            case 1 -> SolarShieldDefinition.MODEL_KEY_1;
            case 2 -> SolarShieldDefinition.MODEL_KEY_2;
            case 3 -> SolarShieldDefinition.MODEL_KEY_3;
            default -> SolarShieldDefinition.MODEL_KEY_0;
        };

        ItemMetaCompat.setCustomModelData(meta, customModelData);
        ItemMetaCompat.setItemModel(meta, modelKey);
        item.setItemMeta(meta);
    }

    private @NonNull ItemStack createItem(ItemSpec spec) {
        ItemStack item = new ItemStack(spec.baseMaterial());
        ItemMeta meta = item.getItemMeta();
        boolean clientSideTranslations = useClientSideTranslations();

        String serverLang = plugin.getConfig().getString("translations.server_language", "en_us");
        String fallbackName = spec.nameColor().formatLegacy(lang.getItemNameForLang(spec.langPath(), serverLang));
        List<String> fallbackLore = applyRarityColor(
                trimLore(lang.getItemLoreForLang(spec.langPath(), serverLang), spec.loreLineCount()),
                spec.rarity());

        ItemMetaCompat.setItemName(meta, fallbackName);
        if (!clientSideTranslations) {
            ItemMetaCompat.setDisplayName(meta, fallbackName);
        }
        ItemMetaCompat.setLore(meta, fallbackLore);
        if (spec.customModelData() > 0) {
            ItemMetaCompat.setCustomModelData(meta, spec.customModelData());
        }
        if (spec.modelKey() != null) {
            ItemMetaCompat.setItemModel(meta, spec.modelKey());
        }
        for (ItemAttributeSpec attribute : spec.attributes()) {
            ItemMetaCompat.addMainHandAttribute(
                    meta,
                    attribute.attribute(),
                    spec.itemId() + "_" + attribute.idSuffix(),
                    attribute.value());
        }

        meta.getPersistentDataContainer().set(itemIdKey, ITEM_ID_DATA_TYPE, spec.itemId());
        item.setItemMeta(meta);

        if (pepin.pepeforge.util.env.ServerEnv.hasDataComponentApi()) {
            if (spec.itemId().equals(ItemIds.THROWING_KNIFE)) {
                DataComponentCompat.applyMaxStackSize(item, 16);
            }
        }

        if (clientSideTranslations) {
            DataComponentCompat.applyTranslatableItemTextData(
                    item,
                    spec.translationKeyBase() + ".name",
                    spec.nameColor().colorName(),
                    buildLoreKeys(spec.translationKeyBase(), spec.loreLineCount()),
                    buildLoreColors(fallbackLore, spec.rarity()));
        }
        return item;
    }

    private boolean useClientSideTranslations() {
        return plugin.getConfig().getBoolean("translations.use_client_side", true)
                && pepin.pepeforge.util.env.ServerEnv.hasDataComponentApi();
    }

    public ItemStack createByName(String name) {
        String itemId = resolveRequestedItemId(name);
        if (itemId == null) {
            return null;
        }
        return switch (itemId) {
            case ItemIds.CRESCENT_BOW -> createCrescentBow();
            case ItemIds.CRESCENT_SPEAR -> createCrescentSpear();
            case ItemIds.CRESCENT_KHOPESH -> createCrescentKhopesh();
            case ItemIds.OBSIDIAN_GLAIVE -> createObsidianGlaive();
            case ItemIds.CHISEL -> createChisel();
            case ItemIds.KATANA -> createKatana();
            case ItemIds.IRON_WIND_BLADE -> createWindBlade(WindBladeTier.IRON);
            case ItemIds.DIAMOND_WIND_BLADE -> createWindBlade(WindBladeTier.DIAMOND);
            case ItemIds.NETHERITE_WIND_BLADE -> createWindBlade(WindBladeTier.NETHERITE);
            case ItemIds.IRON_GREATSWORD -> createGreatsword(GreatswordTier.IRON);
            case ItemIds.DIAMOND_GREATSWORD -> createGreatsword(GreatswordTier.DIAMOND);
            case ItemIds.NETHERITE_GREATSWORD -> createGreatsword(GreatswordTier.NETHERITE);
            case ItemIds.IRON_RAPIER -> createRapier(RapierTier.IRON);
            case ItemIds.DIAMOND_RAPIER -> createRapier(RapierTier.DIAMOND);
            case ItemIds.NETHERITE_RAPIER -> createRapier(RapierTier.NETHERITE);
            case ItemIds.ICE_RAPIER -> createRapier(RapierTier.ICE);
            case ItemIds.IRON_SCYTHE -> createScythe(ScytheTier.IRON);
            case ItemIds.DIAMOND_SCYTHE -> createScythe(ScytheTier.DIAMOND);
            case ItemIds.NETHERITE_SCYTHE -> createScythe(ScytheTier.NETHERITE);
            case ItemIds.CRIMSON_SWORD -> createCrimsonSword();
            case ItemIds.SOLAR_SHIELD -> createSolarShield();
            case ItemIds.ANCHOR -> createAnchor();
            case ItemIds.THROWING_KNIFE -> createThrowingKnife();
            case ItemIds.STORMCLEAVER -> createStormcleaver();
            case ItemIds.EMBERFANG -> createEmberfang();
            default -> null;
        };
    }

    public boolean isKnownItemName(String name) {
        return resolveRequestedItemId(name) != null;
    }

    public boolean isItemEnabledByName(String name) {
        String itemId = resolveRequestedItemId(name);
        return itemId != null && isItemEnabled(itemId);
    }

    public boolean isItemEnabled(String itemId) {
        if (itemId == null) {
            return false;
        }
        String configPath = getItemConfigPath(itemId);
        if (configPath == null) {
            return false;
        }
        return plugin.getConfig().getBoolean(configPath + ".enabled", true);
    }

    public boolean isRecipeEnabled(String itemId) {
        String configPath = getItemConfigPath(itemId);
        if (configPath == null) {
            return false;
        }
        boolean itemEnabled = plugin.getConfig().getBoolean(configPath + ".enabled", true);
        boolean recipeEnabled = plugin.getConfig().contains(configPath + ".recipe_enabled")
                ? plugin.getConfig().getBoolean(configPath + ".recipe_enabled")
                : true;
        return itemEnabled && recipeEnabled;
    }

    public WindBladeTier getWindBladeTier(ItemStack item) {
        String itemId = getItemId(item);
        if (itemId == null || !isItemEnabled(itemId)) {
            return null;
        }
        return WindBladeTier.fromItemId(itemId);
    }

    public GreatswordTier getGreatswordTier(ItemStack item) {
        String itemId = getItemId(item);
        if (itemId == null || !isItemEnabled(itemId)) {
            return null;
        }
        return GreatswordTier.fromItemId(itemId);
    }

    public boolean isCrescentBow(ItemStack item) {
        return ItemIds.CRESCENT_BOW.equals(getItemId(item)) && isItemEnabled(ItemIds.CRESCENT_BOW);
    }

    public boolean isCrescentSpear(ItemStack item) {
        return ItemIds.CRESCENT_SPEAR.equals(getItemId(item)) && isItemEnabled(ItemIds.CRESCENT_SPEAR);
    }

    public boolean isCrescentKhopesh(ItemStack item) {
        return ItemIds.CRESCENT_KHOPESH.equals(getItemId(item)) && isItemEnabled(ItemIds.CRESCENT_KHOPESH);
    }

    public boolean isChisel(ItemStack item) {
        return ItemIds.CHISEL.equals(getItemId(item)) && isItemEnabled(ItemIds.CHISEL);
    }

    public boolean isKatana(ItemStack item) {
        return ItemIds.KATANA.equals(getItemId(item)) && isItemEnabled(ItemIds.KATANA);
    }

    public boolean isCrimsonSword(ItemStack item) {
        return ItemIds.CRIMSON_SWORD.equals(getItemId(item)) && isItemEnabled(ItemIds.CRIMSON_SWORD);
    }

    public boolean isSolarShield(ItemStack item) {
        return ItemIds.SOLAR_SHIELD.equals(getItemId(item)) && isItemEnabled(ItemIds.SOLAR_SHIELD);
    }

    public boolean isAnchor(ItemStack item) {
        return ItemIds.ANCHOR.equals(getItemId(item)) && isItemEnabled(ItemIds.ANCHOR);
    }

    public boolean isStormcleaver(ItemStack item) {
        return ItemIds.STORMCLEAVER.equals(getItemId(item)) && isItemEnabled(ItemIds.STORMCLEAVER);
    }

    public boolean isEmberfang(ItemStack item) {
        return ItemIds.EMBERFANG.equals(getItemId(item)) && isItemEnabled(ItemIds.EMBERFANG);
    }

    public void setKatanaParryVisual(ItemStack item, boolean active) {
        setKatanaVisual(item, active ? KatanaDefinition.VisualState.PARRY_A : KatanaDefinition.VisualState.NORMAL);
    }

    public void setKatanaVisual(ItemStack item, KatanaDefinition.VisualState state) {
        if (item == null || !isKatana(item) || !item.hasItemMeta()) {
            return;
        }
        ItemMeta meta = item.getItemMeta();
        int targetData;
        NamespacedKey modelKey;
        switch (state) {
            case PARRY_A -> {
                targetData = KatanaDefinition.PARRY_MODEL_A_DATA;
                modelKey = KatanaDefinition.PARRY_MODEL_A_KEY;
            }
            case PARRY_B -> {
                targetData = KatanaDefinition.PARRY_MODEL_B_DATA;
                modelKey = KatanaDefinition.PARRY_MODEL_B_KEY;
            }
            case NORMAL -> {
                targetData = KatanaDefinition.CUSTOM_MODEL_DATA;
                modelKey = KatanaDefinition.MODEL_KEY;
            }
            default -> throw new IllegalStateException("Unhandled Katana visual state: " + state);
        }
        ItemMetaCompat.setCustomModelData(meta, targetData);
        ItemMetaCompat.setItemModel(meta, modelKey);
        item.setItemMeta(meta);
    }

    public boolean hasKatanaParryVisual(ItemStack item) {
        return item != null
                && isKatana(item)
                && item.hasItemMeta()
                && (ItemMetaCompat.hasCustomModelData(item.getItemMeta(), KatanaDefinition.PARRY_MODEL_A_DATA)
                        || ItemMetaCompat.hasCustomModelData(item.getItemMeta(), KatanaDefinition.PARRY_MODEL_B_DATA));
    }

    public boolean hasWindBlade(Inventory inventory, WindBladeTier wantedTier) {
        for (ItemStack item : inventory.getContents()) {
            if (getWindBladeTier(item) == wantedTier) {
                return true;
            }
        }
        return false;
    }

    public boolean hasGreatsword(Inventory inventory, GreatswordTier wantedTier) {
        for (ItemStack item : inventory.getContents()) {
            if (getGreatswordTier(item) == wantedTier) {
                return true;
            }
        }
        return false;
    }

    public boolean hasScythe(Inventory inventory, ScytheTier wantedTier) {
        for (ItemStack item : inventory.getContents()) {
            if (getScytheTier(item) == wantedTier) {
                return true;
            }
        }
        return false;
    }

    public ScytheTier getScytheTier(ItemStack item) {
        String itemId = getItemId(item);
        if (itemId == null || !isItemEnabled(itemId)) {
            return null;
        }
        return ScytheTier.fromItemId(itemId);
    }

    public String getItemId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }
        return item.getItemMeta().getPersistentDataContainer().get(itemIdKey, ITEM_ID_DATA_TYPE);
    }

    public String getBestName(ItemStack item) {
        String itemId = getItemId(item);
        String fallbackName = getFallbackNameForItemId(itemId);
        if (fallbackName != null) {
            return fallbackName;
        }

        if (item == null) {
            return "-";
        }
        return item.getType().name();
    }

    public List<String> knownGiveNames() {
        List<String> names = new ArrayList<>();
        for (String itemId : CANONICAL_ITEM_IDS) {
            if (isItemEnabled(itemId)) {
                names.add(itemId);
            }
        }
        return names;
    }

    public List<String> getAllCanonicalIds() {
        return CANONICAL_ITEM_IDS;
    }

    public List<ItemStack> createAllCustomItems() {
        List<ItemStack> items = new ArrayList<>();
        for (String itemId : CANONICAL_ITEM_IDS) {
            if (!isItemEnabled(itemId)) {
                continue;
            }
            ItemStack item = createByName(itemId);
            if (item != null) {
                items.add(item);
            }
        }
        return items;
    }

    private String getFallbackNameForItemId(String itemId) {
        if (itemId == null) {
            return null;
        }
        RapierTier rapierTier = RapierTier.fromItemId(itemId);
        if (rapierTier != null) {
            return lang.itemFallbackName(rapierTier.langPath());
        }
        for (WindBladeTier tier : WindBladeTier.values()) {
            if (tier.itemId().equals(itemId)) {
                return lang.itemFallbackName(tier.langPath());
            }
        }
        for (ScytheTier tier : ScytheTier.values()) {
            if (tier.itemId().equals(itemId)) {
                return lang.itemFallbackName(tier.langPath());
            }
        }
        for (GreatswordTier tier : GreatswordTier.values()) {
            if (tier.itemId().equals(itemId)) {
                return lang.itemFallbackName(tier.langPath());
            }
        }
        return switch (itemId) {
            case ItemIds.CRESCENT_BOW -> lang.itemFallbackName(CrescentBowDefinition.LANG_PATH);
            case ItemIds.CRESCENT_SPEAR -> lang.itemFallbackName(CrescentSpearDefinition.LANG_PATH);
            case ItemIds.CRESCENT_KHOPESH -> lang.itemFallbackName(CrescentKhopeshDefinition.LANG_PATH);
            case ItemIds.OBSIDIAN_GLAIVE -> lang.itemFallbackName(ObsidianGlaiveDefinition.LANG_PATH);
            case ItemIds.CHISEL -> lang.itemFallbackName(ChiselDefinition.LANG_PATH);
            case ItemIds.KATANA -> lang.itemFallbackName(KatanaDefinition.LANG_PATH);
            case ItemIds.CRIMSON_SWORD -> lang.itemFallbackName(CrimsonSwordDefinition.LANG_PATH);
            case ItemIds.SOLAR_SHIELD -> lang.itemFallbackName(SolarShieldDefinition.LANG_PATH);
            case ItemIds.ANCHOR -> lang.itemFallbackName(AnchorDefinition.LANG_PATH);
            case ItemIds.THROWING_KNIFE -> lang.itemFallbackName(ThrowingKnifeDefinition.LANG_PATH);
            case ItemIds.STORMCLEAVER -> lang.itemFallbackName(StormcleaverDefinition.LANG_PATH);
            case ItemIds.EMBERFANG -> lang.itemFallbackName(EmberfangDefinition.LANG_PATH);
            default -> null;
        };
    }

    private String resolveRequestedItemId(String name) {
        if (name == null) {
            return null;
        }
        String lowerName = name.toLowerCase(Locale.ROOT);
        return CANONICAL_ITEM_IDS.contains(lowerName) ? lowerName : null;
    }

    private String getItemConfigPath(String itemId) {
        if (itemId == null) {
            return null;
        }
        return "items." + itemId;
    }

    private List<String> buildLoreKeys(String baseKey, int count) {
        List<String> keys = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            keys.add(baseKey + ".lore." + i);
        }
        return keys;
    }

    private List<String> trimLore(List<String> lore, int maxLines) {
        if (lore.size() <= maxLines) {
            return lore;
        }
        return new ArrayList<>(lore.subList(0, maxLines));
    }

    private List<String> applyRarityColor(List<String> lore, ItemRarity rarity) {
        int rarityLineIndex = findRarityLineIndex(lore);
        if (rarityLineIndex >= 0 && rarityLineIndex < lore.size()) {
            lore.set(rarityLineIndex, rarity.formatLegacy(lore.get(rarityLineIndex)));
        }
        return lore;
    }

    private int findRarityLineIndex(List<String> lore) {
        if (lore.isEmpty()) {
            return -1;
        }

        int lastLineIndex = lore.size() - 1;
        return ColorUtil.stripLeadingColorCodes(lore.get(lastLineIndex)).matches("-+")
                ? lastLineIndex - 1
                : lastLineIndex;
    }

    private List<String> buildLoreColors(List<String> lore, ItemRarity rarity) {
        List<String> colors = new ArrayList<>(lore.size());
        int rarityLineIndex = findRarityLineIndex(lore);
        for (int i = 0; i < lore.size(); i++) {
            colors.add(i == rarityLineIndex ? rarity.colorName() : null);
        }
        return colors;
    }

    private record ItemSpec(
            String itemId,
            Material baseMaterial,
            String langPath,
            String translationKeyBase,
            int loreLineCount,
            ItemRarity rarity,
            ItemNameColor nameColor,
            int customModelData,
            NamespacedKey modelKey,
            List<@NonNull ItemAttributeSpec> attributes) {
    }

    private record ItemAttributeSpec(
            Attribute attribute,
            String idSuffix,
            double value) {
    }
}
