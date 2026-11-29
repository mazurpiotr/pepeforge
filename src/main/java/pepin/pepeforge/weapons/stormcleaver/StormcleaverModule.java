package pepin.pepeforge.weapons.stormcleaver;

import org.bukkit.entity.Player;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.module.ItemModule;

public final class StormcleaverModule implements ItemModule {

    private final PepeForgePlugin plugin;
    private final ItemFactory itemFactory;
    private final ItemIdentificationService identification;
    private final ItemAvailabilityService availability;
    private final PluginLang lang;
    private StormcleaverRecipes recipes;
    private StormcleaverListener listener;
    private StormcleaverRecipeDiscovery recipeDiscovery;

    public StormcleaverModule(PepeForgePlugin plugin, ItemFactory itemFactory,
            ItemIdentificationService identification, ItemAvailabilityService availability, PluginLang lang) {
        this.plugin = plugin;
        this.itemFactory = itemFactory;
        this.identification = identification;
        this.availability = availability;
        this.lang = lang;
    }

    @Override
    public void onEnable() {
        recipes = new StormcleaverRecipes(plugin, itemFactory, availability);
        recipes.registerAll();

        listener = new StormcleaverListener(plugin, identification, availability, lang);
        plugin.getServer().getPluginManager().registerEvents(listener, plugin);
        listener.startStatusTask();

        recipeDiscovery = new StormcleaverRecipeDiscovery(availability);
    }

    @Override
    public void onDisable() {
        if (listener != null) {
            listener.stop();
            listener.cleanup();
        }
        if (recipes != null) {
            recipes.unregisterAll();
        }
    }

    @Override
    public void discoverRecipesFor(Player player) {
        if (recipeDiscovery != null) {
            recipeDiscovery.discoverFor(player);
        }
    }
}
