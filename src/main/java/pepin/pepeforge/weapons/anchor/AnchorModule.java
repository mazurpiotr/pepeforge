package pepin.pepeforge.weapons.anchor;

import org.bukkit.entity.Player;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.module.ItemModule;

import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.util.cooldown.CooldownManager;

public final class AnchorModule implements ItemModule {

    private final PepeForgePlugin plugin;
    private final ItemFactory itemFactory;
    private final ItemIdentificationService identification;
    private final ItemAvailabilityService availability;
    private final CooldownManager cooldownManager;
    private final PluginLang lang;

    private AnchorRecipes recipes;
    private AnchorListener listener;
    private AnchorRecipeDiscovery recipeDiscovery;

    public AnchorModule(PepeForgePlugin plugin, ItemFactory itemFactory, ItemIdentificationService identification,
            ItemAvailabilityService availability, CooldownManager cooldownManager, PluginLang lang) {
        this.plugin = plugin;
        this.itemFactory = itemFactory;
        this.identification = identification;
        this.availability = availability;
        this.cooldownManager = cooldownManager;
        this.lang = lang;
    }

    @Override
    public void onEnable() {
        this.recipes = new AnchorRecipes(plugin, itemFactory, availability);
        this.recipes.registerAll();

        this.listener = new AnchorListener(plugin, identification, availability, cooldownManager, lang);
        plugin.getServer().getPluginManager().registerEvents(this.listener, plugin);

        this.recipeDiscovery = new AnchorRecipeDiscovery(availability);
    }

    @Override
    public void onDisable() {
        if (this.listener != null) {
            this.listener.cleanup();
        }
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
