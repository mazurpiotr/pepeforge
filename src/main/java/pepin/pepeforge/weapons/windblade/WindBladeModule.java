package pepin.pepeforge.weapons.windblade;

import org.bukkit.entity.Player;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.module.ItemModule;
import pepin.pepeforge.util.aura.AuraManager;
import pepin.pepeforge.util.cooldown.CooldownManager;

public class WindBladeModule implements ItemModule {

    private final PepeForgePlugin plugin;
    private final ItemFactory itemFactory;
    private final ItemIdentificationService identification;
    private final ItemAvailabilityService availability;
    private final PluginLang lang;
    private final CooldownManager cooldownManager;
    private final AuraManager auraManager;

    private WindBladeRecipes recipes;
    private WindBladeListener listener;
    private WindBladeRecipeDiscovery recipeDiscovery;

    public WindBladeModule(PepeForgePlugin plugin, ItemFactory itemFactory, ItemIdentificationService identification,
            ItemAvailabilityService availability, PluginLang lang, CooldownManager cooldownManager, AuraManager auraManager) {
        this.plugin = plugin;
        this.itemFactory = itemFactory;
        this.identification = identification;
        this.availability = availability;
        this.lang = lang;
        this.cooldownManager = cooldownManager;
        this.auraManager = auraManager;
    }

    @Override
    public void onEnable() {
        this.recipes = new WindBladeRecipes(plugin, itemFactory, availability);
        this.recipes.registerAll();

        this.listener = new WindBladeListener(plugin, identification, availability, lang, cooldownManager, auraManager);
        this.listener.startHoldingTask();
        plugin.getServer().getPluginManager().registerEvents(this.listener, plugin);

        this.recipeDiscovery = new WindBladeRecipeDiscovery(availability);
    }

    @Override
    public void onDisable() {
        if (this.listener != null) {
            this.listener.stop();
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
