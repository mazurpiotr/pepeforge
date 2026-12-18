package pepin.pepeforge.item.service;

import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.item.ItemRegistry;

import java.util.List;
import java.util.Objects;

public final class ItemAvailabilityService {

    private final JavaPlugin plugin;
    private final ItemRegistry registry;

    public ItemAvailabilityService(JavaPlugin plugin, ItemRegistry registry) {
        this.plugin = Objects.requireNonNull(plugin);
        this.registry = Objects.requireNonNull(registry);
    }

    public boolean isEnabled(String itemId) {
        return registry.contains(itemId)
                && plugin.getConfig().getBoolean(configPath(itemId) + ".enabled", true);
    }

    public boolean isRecipeEnabled(String itemId) {
        if (!isEnabled(itemId)) {
            return false;
        }
        String path = configPath(itemId) + ".recipe_enabled";
        return !plugin.getConfig().contains(path) || plugin.getConfig().getBoolean(path);
    }

    /**
     * Whether a smithing upgrade may turn {@code baseItemId} into {@code resultItemId}: the base item is enabled
     * and the result's recipe is enabled. Recipe registration, recipe discovery and the smithing table use this
     * single rule.
     */
    public boolean isUpgradeAvailable(String baseItemId, String resultItemId) {
        return isEnabled(baseItemId) && isRecipeEnabled(resultItemId);
    }

    public List<String> enabledItemIds() {
        return registry.itemIds().stream().filter(this::isEnabled).toList();
    }

    private String configPath(String itemId) {
        return "items." + itemId;
    }
}
