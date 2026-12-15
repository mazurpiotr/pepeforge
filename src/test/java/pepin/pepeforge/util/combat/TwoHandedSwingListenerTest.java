package pepin.pepeforge.util.combat;

import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerAnimationType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pepin.pepeforge.item.ItemIds;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TwoHandedSwingListenerTest {

    private final ItemIdentificationService identification = mock(ItemIdentificationService.class);
    private final ItemAvailabilityService availability = mock(ItemAvailabilityService.class);
    private final Player player = mock(Player.class);
    private final PlayerInventory inventory = mock(PlayerInventory.class);
    private final ItemStack weapon = mock(ItemStack.class);
    private final YamlConfiguration config = new YamlConfiguration();
    private final TwoHandedSwingListener listener = new TwoHandedSwingListener(identification, availability, () -> config);

    @BeforeEach
    void setUp() {
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(player.getInventory()).thenReturn(inventory);
        when(inventory.getItemInMainHand()).thenReturn(weapon);
        when(inventory.getItemInOffHand()).thenReturn(null);
        when(availability.isEnabled(any())).thenReturn(true);
    }

    @Test
    void twoHandedWeaponSwingsTheEmptyOffHandOncePerMainHandSwing() {
        when(identification.getItemId(weapon)).thenReturn(ItemIds.KATANA);
        swing(PlayerAnimationType.ARM_SWING);
        swing(PlayerAnimationType.OFF_ARM_SWING);
        verify(player, times(1)).swingOffHand();
    }

    @Test
    void emberfangSwingsBothHandsOnlyWhenItsRuleIsOn() {
        when(identification.getItemId(weapon)).thenReturn(ItemIds.EMBERFANG);
        swing(PlayerAnimationType.ARM_SWING);
        verify(player, never()).swingOffHand();
        config.set("mechanics.emberfang.two_handed", true);
        swing(PlayerAnimationType.ARM_SWING);
        verify(player, times(1)).swingOffHand();
    }

    @Test
    void ruleOffOrOccupiedOffHandOrOrdinaryWeaponKeepsTheVanillaSwing() {
        when(identification.getItemId(weapon)).thenReturn(ItemIds.OBSIDIAN_GLAIVE);
        config.set("mechanics.obsidian_glaive.two_handed", false);
        swing(PlayerAnimationType.ARM_SWING);

        config.set("mechanics.obsidian_glaive.two_handed", true);
        ItemStack torch = mock(ItemStack.class);
        when(torch.getType()).thenReturn(Material.TORCH);
        when(inventory.getItemInOffHand()).thenReturn(torch);
        swing(PlayerAnimationType.ARM_SWING);

        when(inventory.getItemInOffHand()).thenReturn(null);
        when(identification.getItemId(weapon)).thenReturn(ItemIds.CRIMSON_SWORD);
        swing(PlayerAnimationType.ARM_SWING);
        verify(player, never()).swingOffHand();
    }

    @Test
    void reenteringSwingFromTheOffHandCallDoesNotRecurse() {
        when(identification.getItemId(weapon)).thenReturn(ItemIds.KATANA);
        doAnswer(call -> {
            swing(PlayerAnimationType.ARM_SWING);
            return null;
        }).when(player).swingOffHand();
        swing(PlayerAnimationType.ARM_SWING);
        verify(player, times(1)).swingOffHand();
    }

    private void swing(PlayerAnimationType type) {
        listener.onSwing(new PlayerAnimationEvent(player, type));
    }
}
