package pepin.pepeforge.tools.chisel;

import org.bukkit.entity.Player;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.module.ItemModule;

public class ChiselModule implements ItemModule {

    private final PepeForgePlugin plugin;
    private final ItemFactory itemFactory;
    private final ItemIdentificationService identification;
    private final ItemAvailabilityService availability;
    private final ChiselSettings settings;

    private ChiselRecipes recipes;
    private ChiselRecipeDiscovery recipeDiscovery;

    public ChiselModule(PepeForgePlugin plugin, ItemFactory itemFactory, ItemIdentificationService identification,
            ItemAvailabilityService availability, ChiselSettings settings) {
        this.plugin = plugin;
        this.itemFactory = itemFactory;
        this.identification = identification;
        this.availability = availability;
        this.settings = settings;
    }

    @Override
    public void onEnable() {
        this.recipes = new ChiselRecipes(plugin, itemFactory, availability);
        this.recipes.registerAll();

        plugin.getServer().getPluginManager().registerEvents(new ChiselListener(identification, availability, settings), plugin);

        this.recipeDiscovery = new ChiselRecipeDiscovery(availability);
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
