package pepin.pepeforge.weapons.crimsonsword;

import org.bukkit.entity.Player;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.module.ItemModule;
import pepin.pepeforge.util.aura.AuraManager;

public class CrimsonSwordModule implements ItemModule {

    private final PepeForgePlugin plugin;
    private final ItemIdentificationService identification;
    private final ItemAvailabilityService availability;
    private final CrimsonSwordManager crimsonSwordManager;
    private final AuraManager auraManager;

    private CrimsonSwordListener listener;

    public CrimsonSwordModule(PepeForgePlugin plugin, ItemIdentificationService identification,
            ItemAvailabilityService availability,
            CrimsonSwordManager crimsonSwordManager, AuraManager auraManager) {
        this.plugin = plugin;
        this.identification = identification;
        this.availability = availability;
        this.crimsonSwordManager = crimsonSwordManager;
        this.auraManager = auraManager;
    }

    @Override
    public void onEnable() {
        this.listener = new CrimsonSwordListener(identification, availability, crimsonSwordManager, auraManager);
        plugin.getServer().getPluginManager().registerEvents(this.listener, plugin);
    }

    @Override
    public void onDisable() {
        if (this.listener != null) {
            this.listener.stop();
        }
    }

    @Override
    public void discoverRecipesFor(Player player) {
        // Crimson sword has no specific recipes managed dynamically right now
    }
}
