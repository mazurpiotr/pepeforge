package pepin.pepeforge.weapons.crimsonsword;

import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import pepin.pepeforge.item.text.ItemTextData;
import pepin.pepeforge.item.text.ItemTextRenderer;
import pepin.pepeforge.item.text.TextValue;
import pepin.pepeforge.util.persistence.PersistentDataCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class CrimsonSwordManager {

    private final ItemTextRenderer renderer;
    private final NamespacedKey xpKey;
    private final NamespacedKey levelKey;

    public CrimsonSwordManager(JavaPlugin plugin, ItemTextRenderer renderer) {
        this.renderer = renderer;
        this.xpKey = new NamespacedKey(plugin, CrimsonSwordDefinition.XP_KEY);
        this.levelKey = new NamespacedKey(plugin, CrimsonSwordDefinition.LEVEL_KEY);
    }

    public void initialize(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return;
        }

        PersistentDataContainer data = meta.getPersistentDataContainer();
        data.set(levelKey, PersistentDataType.INTEGER, CrimsonSwordDefinition.MIN_LEVEL);
        data.set(xpKey, PersistentDataType.DOUBLE, 0.0D);
        item.setItemMeta(meta);
        updateText(item);
    }

    public int getLevel(ItemStack item) {
        ItemMeta meta = getMeta(item);
        if (meta == null) {
            return 0;
        }
        return PersistentDataCompat.getOrDefault(
                meta.getPersistentDataContainer(), levelKey, PersistentDataType.INTEGER, 0);
    }

    public void setLevel(ItemStack item, int level) {
        ItemMeta meta = getMeta(item);
        if (meta == null) {
            return;
        }
        PersistentDataContainer data = meta.getPersistentDataContainer();
        int clampedLevel = Math.max(CrimsonSwordDefinition.MIN_LEVEL,
                Math.min(level, CrimsonSwordDefinition.MAX_LEVEL));
        data.set(levelKey, PersistentDataType.INTEGER, clampedLevel);
        data.set(xpKey, PersistentDataType.DOUBLE, 0.0D);
        item.setItemMeta(meta);
        updateText(item);
    }

    public boolean addXp(Player player, ItemStack item, double amount) {
        if (amount <= 0.0D) {
            return false;
        }

        ItemMeta meta = getMeta(item);
        if (meta == null) {
            return false;
        }

        PersistentDataContainer data = meta.getPersistentDataContainer();
        int level = PersistentDataCompat.getOrDefault(data, levelKey, PersistentDataType.INTEGER, 0);
        if (level <= 0 || level >= CrimsonSwordDefinition.MAX_LEVEL) {
            return false;
        }

        double xp = PersistentDataCompat.getOrDefault(data, xpKey, PersistentDataType.DOUBLE, 0.0D) + amount;
        boolean leveledUp = false;
        while (level < CrimsonSwordDefinition.MAX_LEVEL) {
            double requiredXp = requiredXpForLevel(level);
            if (xp < requiredXp) {
                break;
            }
            xp -= requiredXp;
            level++;
            leveledUp = true;
        }

        if (level >= CrimsonSwordDefinition.MAX_LEVEL) {
            xp = 0.0D;
        }

        data.set(levelKey, PersistentDataType.INTEGER, level);
        data.set(xpKey, PersistentDataType.DOUBLE, xp);
        item.setItemMeta(meta);
        updateText(item);

        if (leveledUp) {
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.7f, 1.55f);
        }
        return leveledUp;
    }

    public double requiredXpForLevel(int level) {
        int clampedLevel = Math.max(CrimsonSwordDefinition.MIN_LEVEL,
                Math.min(level, CrimsonSwordDefinition.MAX_LEVEL));
        return Math.floor(CrimsonSwordDefinition.BASE_XP
                * Math.pow(CrimsonSwordDefinition.XP_CURVE_MULTIPLIER, clampedLevel - 1));
    }

    public void updateText(ItemStack item) {
        ItemMeta meta = getMeta(item);
        if (meta == null) {
            return;
        }

        int level = PersistentDataCompat.getOrDefault(
                meta.getPersistentDataContainer(), levelKey, PersistentDataType.INTEGER, CrimsonSwordDefinition.MIN_LEVEL);
        double xp = PersistentDataCompat.getOrDefault(
                meta.getPersistentDataContainer(), xpKey, PersistentDataType.DOUBLE, 0.0D);
        double requiredXp = level >= CrimsonSwordDefinition.MAX_LEVEL ? 0.0D : requiredXpForLevel(level);

        renderer.apply(item, CrimsonSwordDefinition.TEXT, textData(level, xp, requiredXp));
    }

    private ItemTextData textData(int level, double xp, double requiredXp) {
        List<TextValue> features = new ArrayList<>();
        features.add(TextValue.translated("features.edge", Map.of(
                "percent", TextValue.literal(String.valueOf(damageBonusPercent(level))).colored("red"))).colored("red"));
        double lifesteal = lifesteal(level);
        if (lifesteal <= 0.0D) {
            features.add(TextValue.translated("features.lifesteal_locked", Map.of()).colored("dark_gray"));
        } else {
            int nextLevel = nextLifestealUnlockLevel(level);
            double nextPercent = nextLifestealPercent(nextLevel);
            String feature = nextLevel > level && nextPercent > lifesteal ? "lifesteal_next" : "lifesteal";
            features.add(TextValue.translated("features." + feature, Map.of(
                    "percent", TextValue.literal(formatPercent(lifesteal * 100)).colored("red"),
                    "next_level", TextValue.literal(String.valueOf(nextLevel)).colored("red"),
                    "next_percent", TextValue.literal(formatPercent(nextPercent * 100)).colored("red"))).colored("red"));
        }
        if (level < 10) {
            features.add(TextValue.translated("features.aura_locked", Map.of()).colored("dark_gray"));
        } else {
            int nextLevel = nextAuraUnlockLevel(level);
            features.add(TextValue.translated("features." + (nextLevel > level ? "aura_next" : "aura"), Map.of(
                    "seconds", TextValue.literal(String.valueOf(auraDurationTicks(level) / 20)).colored("dark_red"),
                    "drain", TextValue.literal(formatPercent(auraDrainAmount(level))).colored("dark_red"),
                    "radius", TextValue.literal(formatPercent(CrimsonSwordDefinition.AURA_RADIUS)).colored("dark_red"),
                    "next_level", TextValue.literal(String.valueOf(nextLevel)).colored("dark_red"),
                    "next_seconds", TextValue.literal(String.valueOf(auraDurationTicks(nextLevel) / 20)).colored("dark_red"),
                    "next_drain", TextValue.literal(formatPercent(auraDrainAmount(nextLevel))).colored("dark_red")))
                    .colored("dark_red"));
        }
        TextValue maxXp = level >= CrimsonSwordDefinition.MAX_LEVEL
                ? TextValue.translated("dynamic_text.max_xp", Map.of()).colored("gold")
                : TextValue.literal(formatXp(requiredXp)).colored("gray");
        return ItemTextData.values(Map.of(
                "level", TextValue.literal(String.valueOf(level)).colored("red"),
                "xp", TextValue.literal(formatXp(xp)).colored("gray"),
                "max_xp", maxXp))
                .withBlock("features", features)
                .withNameSuffix(TextValue.translated("dynamic_text.level_suffix", Map.of(
                        "level", TextValue.literal(String.valueOf(level)).colored("gray"))).colored("gray"));
    }

    public int damageBonusPercent(int level) {
        return (int) (Math.min(level, CrimsonSwordDefinition.MAX_LEVEL)
                * CrimsonSwordDefinition.DAMAGE_BONUS_PER_LEVEL
                * 100);
    }

    public double lifesteal(int level) {
        if (level >= 25) {
            return CrimsonSwordDefinition.LEVEL_25_LIFESTEAL;
        }
        if (level >= 15) {
            return CrimsonSwordDefinition.LEVEL_15_LIFESTEAL;
        }
        if (level >= 5) {
            return CrimsonSwordDefinition.LEVEL_5_LIFESTEAL;
        }
        return 0.0D;
    }

    public int nextLifestealUnlockLevel(int level) {
        if (level < 5) {
            return 5;
        }
        if (level < 15) {
            return 15;
        }
        return 25;
    }

    public double nextLifestealPercent(int level) {
        if (level >= 25) {
            return CrimsonSwordDefinition.LEVEL_25_LIFESTEAL;
        }
        if (level >= 15) {
            return CrimsonSwordDefinition.LEVEL_15_LIFESTEAL;
        }
        return CrimsonSwordDefinition.LEVEL_5_LIFESTEAL;
    }

    public int auraDurationTicks(int level) {
        if (level >= 30) {
            return CrimsonSwordDefinition.LEVEL_30_AURA_TICKS;
        }
        if (level >= 20) {
            return CrimsonSwordDefinition.LEVEL_20_AURA_TICKS;
        }
        return CrimsonSwordDefinition.LEVEL_10_AURA_TICKS;
    }

    public double auraDrainAmount(int level) {
        if (level >= 30) {
            return CrimsonSwordDefinition.LEVEL_30_AURA_DRAIN;
        }
        if (level >= 20) {
            return CrimsonSwordDefinition.LEVEL_20_AURA_DRAIN;
        }
        return CrimsonSwordDefinition.LEVEL_10_AURA_DRAIN;
    }

    public int nextAuraUnlockLevel(int level) {
        if (level < 20) {
            return 20;
        }
        return 30;
    }

    public String formatPercent(double value) {
        if (value == Math.floor(value)) {
            return String.valueOf((int) value);
        }
        return String.valueOf(value);
    }

    public String formatXp(double value) {
        return String.format(Locale.US, "%.0f", value);
    }

    public void heal(Player player, double amount) {
        if (amount <= 0.0D || player.isDead()) {
            return;
        }

        org.bukkit.attribute.AttributeInstance maxHealthAttribute = player
                .getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH);
        double maxHealth = maxHealthAttribute == null ? 20.0D : maxHealthAttribute.getValue();
        player.setHealth(Math.min(maxHealth, player.getHealth() + amount));
    }

    private ItemMeta getMeta(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }
        return item.getItemMeta();
    }
}
