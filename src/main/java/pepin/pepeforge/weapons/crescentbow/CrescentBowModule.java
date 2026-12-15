package pepin.pepeforge.weapons.crescentbow;

import org.bukkit.entity.Player;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.module.ItemModule;

public class CrescentBowModule implements ItemModule {

    private final PepeForgePlugin plugin;
    private final ItemFactory itemFactory;
    private final ItemIdentificationService identification;
    private final ItemAvailabilityService availability;

    private CrescentBowRecipes recipes;
    private CrescentBowRecipeDiscovery recipeDiscovery;

    public CrescentBowModule(PepeForgePlugin plugin, ItemFactory itemFactory, ItemIdentificationService identification,
            ItemAvailabilityService availability) {
        this.plugin = plugin;
        this.itemFactory = itemFactory;
        this.identification = identification;
        this.availability = availability;
    }

    @Override
    public void onEnable() {
        this.recipes = new CrescentBowRecipes(plugin, itemFactory, availability);
        this.recipes.registerAll();

        plugin.getServer().getPluginManager().registerEvents(new CrescentBowListener(plugin, identification, availability), plugin);

        this.recipeDiscovery = new CrescentBowRecipeDiscovery(availability);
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
