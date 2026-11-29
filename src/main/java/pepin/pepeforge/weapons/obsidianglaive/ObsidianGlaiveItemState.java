package pepin.pepeforge.weapons.obsidianglaive;

import java.util.ArrayList;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.item.ItemIds;
import pepin.pepeforge.util.itemmeta.AttackAnimationCompat;
import pepin.pepeforge.util.itemmeta.AttackRangeCompat;
import pepin.pepeforge.util.itemmeta.ItemMetaCompat;

public final class ObsidianGlaiveItemState {
    private final JavaPlugin plugin;
    private final ObsidianGlaiveSettings settings;
    private final NamespacedKey itemIdKey;
    private final NamespacedKey glaiveIdentityKey;
    private final NamespacedKey glaiveStageKey;
    private final NamespacedKey glaiveRevisionKey;
    private final NamespacedKey glaiveSuspendedKey;
    private final String glaiveRevision = UUID.randomUUID().toString();
    private final AtomicBoolean animationWarningLogged = new AtomicBoolean();
    private final AtomicBoolean glaiveRangeWarningLogged = new AtomicBoolean();

    public ObsidianGlaiveItemState(JavaPlugin plugin, ObsidianGlaiveSettings settings) {
        this.plugin = Objects.requireNonNull(plugin);
        this.settings = Objects.requireNonNull(settings);
        this.itemIdKey = new NamespacedKey(plugin, "item_id");
        this.glaiveIdentityKey = new NamespacedKey(plugin, "obsidian_glaive_identity");
        this.glaiveStageKey = new NamespacedKey(plugin, "obsidian_glaive_stage");
        this.glaiveRevisionKey = new NamespacedKey(plugin, "obsidian_glaive_revision");
        this.glaiveSuspendedKey = new NamespacedKey(plugin, "obsidian_glaive_suspended");
    }

    public String getIdentity(ItemStack item) {
        return item != null && item.hasItemMeta() ? item.getItemMeta().getPersistentDataContainer()
                .get(glaiveIdentityKey, PersistentDataType.STRING) : null;
    }

    public int getStage(ItemStack item) {
        return item != null && item.hasItemMeta() ? item.getItemMeta().getPersistentDataContainer()
                .getOrDefault(glaiveStageKey, PersistentDataType.INTEGER, 0) : 0;
    }

    public boolean hasCurrentRevision(ItemStack item) {
        return item != null && item.hasItemMeta() && glaiveRevision.equals(item.getItemMeta()
                .getPersistentDataContainer().get(glaiveRevisionKey, PersistentDataType.STRING));
    }

    public boolean refresh(ItemStack item) {
        if (!isGlaive(item) || hasCurrentRevision(item)) {
            return false;
        }
        prepare(item, 0);
        return true;
    }

    public void beginCombo(ItemStack item) {
        if (!isGlaive(item)) {
            return;
        }
        prepare(item, 0);
        // Crafting copies recipe metadata, so each equipment session needs a fresh token.
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(glaiveIdentityKey, PersistentDataType.STRING, UUID.randomUUID().toString());
        item.setItemMeta(meta);
    }

    public void prepare(ItemStack item, int stage) {
        if (!isGlaive(item)) {
            return;
        }
        int nextStage = settings.stabEnabled() ? Math.max(0, Math.min(2, stage)) : 0;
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
                applyCombatState(item, nextStage == 2);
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
        replaceAttribute(meta, Attribute.ATTACK_DAMAGE, "attack_damage", settings.damage() - 1.0D);
        replaceAttribute(meta, Attribute.ATTACK_SPEED, "attack_speed", ObsidianGlaiveDefinition.ATTACK_SPEED - 4.0D);
        item.setItemMeta(meta);
        applyCombatState(item, nextStage == 2);
    }

    public void suspend(ItemStack item) {
        if (!isGlaive(item)) {
            return;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta.getPersistentDataContainer().has(glaiveSuspendedKey, PersistentDataType.BYTE)) {
            return;
        }
        boolean wasThrust = getStage(item) == 2;
        meta.getPersistentDataContainer().set(glaiveStageKey, PersistentDataType.INTEGER, 0);
        meta.getPersistentDataContainer().set(glaiveSuspendedKey, PersistentDataType.BYTE, (byte) 1);
        replaceAttribute(meta, Attribute.ENTITY_INTERACTION_RANGE, "attack_range", 0.0D);
        item.setItemMeta(meta);
        if (wasThrust) {
            applyAnimation(item, false);
        }
        AttackRangeCompat.reset(item);
    }

    private void applyAnimation(ItemStack item, boolean stab) {
        if (!AttackAnimationCompat.apply(item, stab) && animationWarningLogged.compareAndSet(false, true)) {
            plugin.getLogger().warning("This server has no supported attack animation API. "
                    + "Obsidian Glaive retains its combat behavior but uses the default client animation.");
        }
    }

    private void applyCombatState(ItemStack item, boolean stab) {
        applyAnimation(item, stab);
        boolean rangeApplied = AttackRangeCompat.apply(item,
                stab ? ObsidianGlaiveDefinition.STAB_MIN_RANGE : 0.0D,
                stab ? ObsidianGlaiveDefinition.STAB_RANGE : ObsidianGlaiveDefinition.WHACK_RANGE,
                stab ? ObsidianGlaiveDefinition.STAB_MIN_RANGE : 0.0D,
                stab ? ObsidianGlaiveDefinition.STAB_CREATIVE_RANGE : ObsidianGlaiveDefinition.WHACK_RANGE,
                stab ? 0.125D : 0.3D);
        ItemMeta meta = item.getItemMeta();
        double fallbackRange = rangeApplied ? 0.0D
                : (stab ? ObsidianGlaiveDefinition.STAB_RANGE : ObsidianGlaiveDefinition.WHACK_RANGE) - 3.0D;
        if (replaceAttribute(meta, Attribute.ENTITY_INTERACTION_RANGE, "attack_range", fallbackRange)) {
            item.setItemMeta(meta);
        }
        if (!rangeApplied) {
            if (glaiveRangeWarningLogged.compareAndSet(false, true)) {
                plugin.getLogger().warning("This server has no supported attack range component API. "
                        + "Obsidian Glaive uses an interaction-range modifier with server-side distance validation.");
            }
        }
    }

    private boolean replaceAttribute(ItemMeta meta, Attribute attribute, String suffix, double amount) {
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

    private boolean isGlaive(ItemStack item) {
        return item != null && item.hasItemMeta() && ItemIds.OBSIDIAN_GLAIVE.equals(item.getItemMeta()
                .getPersistentDataContainer().get(itemIdKey, PersistentDataType.STRING));
    }
}
