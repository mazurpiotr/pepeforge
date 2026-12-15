package pepin.pepeforge.util.combat;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerAnimationType;
import pepin.pepeforge.config.setting.BooleanSetting;
import pepin.pepeforge.config.setting.ConfigSpec;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.weapons.emberfang.EmberfangDefinition;
import pepin.pepeforge.weapons.greatsword.GreatswordTier;
import pepin.pepeforge.weapons.katana.KatanaDefinition;
import pepin.pepeforge.weapons.obsidianglaive.ObsidianGlaiveDefinition;

/**
 * Swings the empty off hand together with the main hand of a two-handed weapon, so observers see a
 * two-handed blow. It is purely visual: the server neither resets the attack cooldown nor fires a
 * new animation event for a server-side swing, and the guard below covers platforms that might.
 */
public final class TwoHandedSwingListener implements Listener {

    private final ItemIdentificationService identification;
    private final ItemAvailabilityService availability;
    private final Supplier<ConfigurationSection> config;
    private final Set<UUID> swinging = ConcurrentHashMap.newKeySet();

    public TwoHandedSwingListener(ItemIdentificationService identification, ItemAvailabilityService availability,
                                  Supplier<ConfigurationSection> config) {
        this.identification = identification;
        this.availability = availability;
        this.config = config;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSwing(PlayerAnimationEvent event) {
        if (event.getAnimationType() != PlayerAnimationType.ARM_SWING) {
            return;
        }
        Player player = event.getPlayer();
        if (!CombatUtils.hasEmptyOffHand(player)) {
            return;
        }
        String itemId = identification.getItemId(player.getInventory().getItemInMainHand());
        BooleanSetting rule = twoHandedRule(itemId);
        if (rule == null || !availability.isEnabled(itemId) || !rule.read(config.get())) {
            return;
        }
        UUID playerId = player.getUniqueId();
        if (!swinging.add(playerId)) {
            return;
        }
        try {
            player.swingOffHand();
        } finally {
            swinging.remove(playerId);
        }
    }

    static BooleanSetting twoHandedRule(String itemId) {
        if (itemId == null) {
            return null;
        }
        if (GreatswordTier.fromItemId(itemId) != null) {
            return ConfigSpec.Greatsword.TWO_HANDED;
        }
        return switch (itemId) {
            case KatanaDefinition.ITEM_ID -> ConfigSpec.Katana.TWO_HANDED;
            case ObsidianGlaiveDefinition.ITEM_ID -> ConfigSpec.ObsidianGlaive.TWO_HANDED;
            case EmberfangDefinition.ITEM_ID -> ConfigSpec.Emberfang.TWO_HANDED;
            default -> null;
        };
    }
}
