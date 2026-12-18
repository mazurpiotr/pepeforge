package pepin.pepeforge.tools.scythe;

import org.bukkit.entity.Player;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.module.ItemModule;

public class ScytheModule implements ItemModule {

    private final PepeForgePlugin plugin;
    private final ItemFactory itemFactory;
    private final ItemIdentificationService identification;
    private final ItemAvailabilityService availability;

    private ScytheRecipes recipes;
    private ScytheRecipeDiscovery recipeDiscovery;

    public ScytheModule(PepeForgePlugin plugin, ItemFactory itemFactory, ItemIdentificationService identification,
            ItemAvailabilityService availability) {
        this.plugin = plugin;
        this.itemFactory = itemFactory;
        this.identification = identification;
        this.availability = availability;
    }

    @Override
    public void onEnable() {
        this.recipes = new ScytheRecipes(plugin, itemFactory, availability);
        this.recipes.registerAll();

        plugin.getServer().getPluginManager().registerEvents(new ScytheListener(plugin, identification, availability), plugin);

        this.recipeDiscovery = new ScytheRecipeDiscovery(availability);
    }

    @Override
    public void onDisable() {
        if (this.recipes != null) {
            this.recipes.unregisterAll();
        }
    }

    @Override
    public void discoverRecipesFor(Player player) {
        if (this.recipeDiscovery != null) {
            this.recipeDiscovery.discoverFor(player);
        }
    }
}
