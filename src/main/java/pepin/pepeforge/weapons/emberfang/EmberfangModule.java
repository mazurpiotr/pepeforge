package pepin.pepeforge.weapons.emberfang;

import org.bukkit.entity.Player;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.module.ItemModule;

public final class EmberfangModule implements ItemModule {

    private final PepeForgePlugin plugin;
    private final EmberfangSettings settings;
    private final ItemFactory itemFactory;
    private final ItemIdentificationService identification;
    private final ItemAvailabilityService availability;
    private final EmberfangItemUpdater itemUpdater;
    private EmberfangListener listener;
    private EmberfangRecipes recipes;
    private EmberfangRecipeDiscovery recipeDiscovery;

    public EmberfangModule(PepeForgePlugin plugin, ItemFactory itemFactory, EmberfangSettings settings,
            ItemIdentificationService identification, ItemAvailabilityService availability,
            EmberfangItemUpdater itemUpdater) {
        this.plugin = plugin;
        this.settings = settings;
        this.itemFactory = itemFactory;
        this.identification = identification;
        this.availability = availability;
        this.itemUpdater = itemUpdater;
    }

    @Override
    public void onEnable() {
        recipes = new EmberfangRecipes(plugin, itemFactory, availability);
        recipes.registerAll();

        listener = new EmberfangListener(plugin, identification, availability, itemUpdater, settings,
                plugin.getPluginLang());
        plugin.getServer().getPluginManager().registerEvents(listener, plugin);
        listener.start();

        recipeDiscovery = new EmberfangRecipeDiscovery(availability);
    }

    @Override
    public void onDisable() {
        if (listener != null) {
            listener.stop();
            listener = null;
        }
        if (recipes != null) {
            recipes.unregisterAll();
            recipes = null;
        }
        recipeDiscovery = null;
    }

    @Override
    public void discoverRecipesFor(Player player) {
        if (recipeDiscovery != null) {
            recipeDiscovery.discoverFor(player);
        }
    }
}
