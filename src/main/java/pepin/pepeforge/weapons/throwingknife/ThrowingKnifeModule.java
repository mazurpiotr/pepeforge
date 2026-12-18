package pepin.pepeforge.weapons.throwingknife;

import org.bukkit.entity.Player;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.module.ItemModule;
import pepin.pepeforge.util.cooldown.CooldownManager;

public final class ThrowingKnifeModule implements ItemModule {

    private final PepeForgePlugin plugin;
    private final ItemFactory itemFactory;
    private final ItemIdentificationService identification;
    private final ItemAvailabilityService availability;
    private final CooldownManager cooldownManager;

    private ThrowingKnifeRecipes recipes;
    private ThrowingKnifeRecipeDiscovery recipeDiscovery;
    private ThrowingKnifeListener listener;

    public ThrowingKnifeModule(PepeForgePlugin plugin, ItemFactory itemFactory,
            ItemIdentificationService identification, ItemAvailabilityService availability,
            CooldownManager cooldownManager) {
        this.plugin = plugin;
        this.itemFactory = itemFactory;
        this.identification = identification;
        this.availability = availability;
        this.cooldownManager = cooldownManager;
    }

    @Override
    public void onEnable() {
        this.recipes = new ThrowingKnifeRecipes(plugin, itemFactory, availability);
        this.recipes.registerAll();

        this.listener = new ThrowingKnifeListener(plugin, itemFactory, identification, availability, cooldownManager);
        plugin.getServer().getPluginManager().registerEvents(this.listener, plugin);

        this.recipeDiscovery = new ThrowingKnifeRecipeDiscovery(availability);
    }

    @Override
    public void onDisable() {
        if (this.recipes != null) {
            this.recipes.unregisterAll();
        }
        if (this.listener != null) {
            this.listener.cleanup();
        }
    }

    @Override
    public void discoverRecipesFor(Player player) {
        if (this.recipeDiscovery != null) {
            this.recipeDiscovery.discoverFor(player);
        }
    }
}
