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

    public List<String> enabledItemIds() {
        return registry.itemIds().stream().filter(this::isEnabled).toList();
    }

    private String configPath(String itemId) {
        return "items." + itemId;
    }
}
