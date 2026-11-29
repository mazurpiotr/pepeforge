package pepin.pepeforge.weapons.obsidianglaive;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.module.ItemModule;
import pepin.pepeforge.util.combat.TwoHandedEquipmentObserver;
import pepin.pepeforge.weapons.obsidianglaive.compat.GlaiveCombatAdapter;

public final class ObsidianGlaiveModule implements ItemModule {
    private final PepeForgePlugin plugin;
    private final ObsidianGlaiveSettings settings;
    private final ItemFactory factory;
    private final ItemIdentificationService identification;
    private final ItemAvailabilityService availability;
    private final ObsidianGlaiveItemState itemState;
    private final TwoHandedEquipmentObserver equipmentObserver;
    private ObsidianGlaiveRecipes recipes;
    private ObsidianGlaiveListener listener;
    private GlaiveCombatAdapter combat;

    public ObsidianGlaiveModule(PepeForgePlugin plugin, ItemFactory factory,
            ItemIdentificationService identification, ItemAvailabilityService availability,
            TwoHandedEquipmentObserver equipmentObserver, ObsidianGlaiveSettings settings,
            ObsidianGlaiveItemState itemState) {
        this.plugin = plugin;
        this.settings = settings;
        this.factory = factory;
        this.identification = identification;
        this.availability = availability;
        this.itemState = itemState;
        this.equipmentObserver = equipmentObserver;
    }

    @Override
    public void onEnable() {
        recipes = new ObsidianGlaiveRecipes(plugin, factory, availability);
        recipes.registerAll();
        combat = GlaiveCombatAdapter.create(plugin, identification, availability);
        plugin.getServer().getPluginManager().registerEvents(combat, plugin);
        listener = new ObsidianGlaiveListener(plugin, identification, availability, plugin.getPluginLang(),
                settings, combat, itemState);
        listener.start();
        plugin.getServer().getPluginManager().registerEvents(listener, plugin);
        equipmentObserver.register(listener);
    }

    @Override
    public void onDisable() {
        if (listener != null) {
            equipmentObserver.unregister(listener);
            listener.stop();
            HandlerList.unregisterAll(listener);
        }
        if (combat != null) {
            combat.stop();
            HandlerList.unregisterAll(combat);
        }
        if (recipes != null) {
            recipes.unregisterAll();
        }
    }

    @Override
    public void discoverRecipesFor(Player player) {
        if (recipes == null) {
            return;
        }
        PlayerInventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack item = inventory.getItem(slot);
            itemState.refresh(item);
        }
        listener.refreshEquipment(player, false);
        recipes.discoverFor(player);
    }
}
