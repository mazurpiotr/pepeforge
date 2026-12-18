package pepin.pepeforge.weapons.rapier;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.module.ItemModule;
import pepin.pepeforge.weapons.rapier.compat.RapierAttackCharge;

public final class RapierModule implements ItemModule {
    private final PepeForgePlugin plugin;
    private final ItemFactory itemFactory;
    private final PluginLang lang;
    private final RapierSettings settings;
    private final IceRapierSettings iceSettings;
    private final ItemIdentificationService identification;
    private final ItemAvailabilityService availability;
    private final RapierItemUpdater updater;
    private RapierRecipes recipes;
    private RapierListener listener;
    private RapierRecipeDiscovery recipeDiscovery;
    private RapierAttackCharge attackCharge;
    private IceRapierListener iceListener;

    public RapierModule(PepeForgePlugin plugin, ItemFactory itemFactory, PluginLang lang,
            RapierSettings settings, IceRapierSettings iceSettings, ItemIdentificationService identification,
            ItemAvailabilityService availability, RapierItemUpdater updater) {
        this.plugin = plugin;
        this.itemFactory = itemFactory;
        this.lang = lang;
        this.settings = settings;
        this.iceSettings = iceSettings;
        this.identification = identification;
        this.availability = availability;
        this.updater = updater;
    }

    @Override
    public void onEnable() {
        recipes = new RapierRecipes(plugin, itemFactory, availability);
        recipes.registerAll();
        attackCharge = settings.frontalBonusEnabled() ? RapierAttackCharge.create() : RapierAttackCharge.bukkit();
        plugin.getServer().getPluginManager().registerEvents(attackCharge, plugin);
        listener = new RapierListener(identification, availability, updater, lang, settings, attackCharge);
        listener.start();
        plugin.getServer().getPluginManager().registerEvents(listener, plugin);
        iceListener = new IceRapierListener(identification, availability, updater, iceSettings);
        iceListener.start();
        plugin.getServer().getPluginManager().registerEvents(iceListener, plugin);
        recipeDiscovery = new RapierRecipeDiscovery(availability);
    }

    @Override
    public void onDisable() {
        if (iceListener != null) {
            iceListener.stop();
            HandlerList.unregisterAll(iceListener);
        }
        if (listener != null) {
            listener.stop();
            HandlerList.unregisterAll(listener);
        }
        if (recipes != null) {
            recipes.unregisterAll();
        }
        if (attackCharge != null) {
            attackCharge.stop();
            HandlerList.unregisterAll(attackCharge);
        }
        recipeDiscovery = null;
    }

    @Override
    public void discoverRecipesFor(Player player) {
        if (recipeDiscovery != null) {
            PlayerInventory inventory = player.getInventory();
            for (int slot = 0; slot < inventory.getSize(); slot++) {
                ItemStack item = inventory.getItem(slot);
                String itemId = identification.getItemId(item);
                if (itemId != null && availability.isEnabled(itemId) && updater.refresh(item)) {
                    inventory.setItem(slot, item);
                }
            }
            recipeDiscovery.discoverFor(player);
        }
    }
}
