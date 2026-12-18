package pepin.pepeforge.weapons.solarshield;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityCombustByEntityEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageModifier;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.util.combat.DamageFlow;
import pepin.pepeforge.util.ui.BossBarManager;

import java.util.UUID;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SolarShieldListenerTest {

    private static JavaPlugin plugin;

    private final ItemIdentificationService identification = mock(ItemIdentificationService.class);
    private final ItemAvailabilityService availability = mock(ItemAvailabilityService.class);
    private final SolarShieldVisualUpdater visualUpdater = mock(SolarShieldVisualUpdater.class);
    private final World world = mock(World.class);
    private final ItemStack shield = new ItemStack(Material.SHIELD);
    private final PlayerInventory inventory = mock(PlayerInventory.class);
    private final Player player = mock(Player.class);
    private final Zombie attacker = mock(Zombie.class);
    private SolarShieldListener listener;

    @BeforeAll
    static void setUpServer() {
        MockBukkit.mock();
        plugin = MockBukkit.createMockPlugin();
    }

    @AfterAll
    static void tearDownServer() {
        MockBukkit.unmock();
    }

    @BeforeEach
    void setUpCombatants() {
        listener = new SolarShieldListener(plugin, identification, availability, visualUpdater,
                mock(PluginLang.class), mock(BossBarManager.class));

        when(identification.matches(shield, SolarShieldDefinition.ITEM_ID)).thenReturn(true);
        when(availability.isEnabled(SolarShieldDefinition.ITEM_ID)).thenReturn(true);
        when(visualUpdater.getCharges(shield)).thenReturn(2);

        when(inventory.getItemInOffHand()).thenReturn(shield);
        when(inventory.getItemInMainHand()).thenReturn(new ItemStack(Material.AIR));
        when(player.getInventory()).thenReturn(inventory);
        when(player.isBlocking()).thenReturn(true);
        when(player.isOnline()).thenReturn(true);
        when(player.isValid()).thenReturn(true);
        when(player.getHealth()).thenReturn(20.0D);
        when(player.getWorld()).thenReturn(world);
        when(player.getLocation()).thenReturn(new Location(world, 0.0D, 64.0D, 0.0D));

        when(attacker.isValid()).thenReturn(true);
        when(attacker.getWorld()).thenReturn(world);
        when(attacker.getUniqueId()).thenReturn(UUID.randomUUID());
    }

    @AfterEach
    void tearDownListener() {
        listener.stop();
        HandlerList.unregisterAll(plugin);
    }

    @Test
    void offHandSwapDoesNotUseTheHotbarButtonAsAnInventoryIndex() {
        Inventory topInventory = mock(Inventory.class);
        Inventory bottomInventory = mock(Inventory.class);
        InventoryView view = mock(InventoryView.class);
        PlayerInventory playerInventory = mock(PlayerInventory.class);
        Player clicker = mock(Player.class);
        InventoryClickEvent event = mock(InventoryClickEvent.class);

        when(topInventory.getType()).thenReturn(InventoryType.CHEST);
        when(event.getClickedInventory()).thenReturn(topInventory);
        when(event.getView()).thenReturn(view);
        when(view.getTopInventory()).thenReturn(topInventory);
        when(view.getBottomInventory()).thenReturn(bottomInventory);
        when(event.getWhoClicked()).thenReturn(clicker);
        when(event.getAction()).thenReturn(InventoryAction.HOTBAR_SWAP);
        when(event.getClick()).thenReturn(ClickType.SWAP_OFFHAND);
        when(event.getHotbarButton()).thenReturn(-1);
        when(clicker.getInventory()).thenReturn(playerInventory);

        assertDoesNotThrow(() -> listener.onInventoryClick(event));

        verify(playerInventory).getItemInOffHand();
        verify(bottomInventory, never()).getItem(-1);
        verify(event, never()).getHotbarButton();
    }

    @Test
    void blockedHitIgnitesAndSlowsTheAttackerAndSpendsACharge() {
        listener.startStatusTask();

        listener.onDamage(hit(-5.0D));

        verify(visualUpdater).updateVisuals(shield, 1);
        verify(attacker).setFireTicks(80);
        verify(attacker).setTarget(null);
        verify(attacker).addPotionEffect(any(PotionEffect.class));
    }

    @Test
    void raisedMainHandSolarShieldRetaliatesAndSpendsItsOwnCharge() {
        listener.startStatusTask();
        ItemStack offHandShield = distinctShield();
        when(identification.matches(offHandShield, SolarShieldDefinition.ITEM_ID)).thenReturn(true);
        when(visualUpdater.getCharges(offHandShield)).thenReturn(3);
        when(inventory.getItemInOffHand()).thenReturn(offHandShield);
        when(inventory.getItemInMainHand()).thenReturn(shield);

        listener.onDamage(hit(-5.0D));

        verify(visualUpdater).updateVisuals(shield, 1);
        verify(visualUpdater, never()).updateVisuals(eq(offHandShield), anyInt());
        verify(inventory).setItemInMainHand(shield);
        verify(attacker).setFireTicks(80);
    }

    @Test
    void offHandSolarShieldDoesNotRetaliateWhileAPlainMainHandShieldIsRaised() {
        listener.startStatusTask();
        when(inventory.getItemInMainHand()).thenReturn(distinctShield());

        listener.onDamage(hit(-5.0D));

        assertNoRetaliation();
    }

    @Test
    void hitThatTheShieldDidNotStopDoesNotRetaliate() {
        listener.startStatusTask();

        listener.onDamage(hit(0.0D));

        assertNoRetaliation();
    }

    @Test
    void hitWithoutABlockingModifierDoesNotRetaliate() {
        listener.startStatusTask();
        EntityDamageByEntityEvent event = hit(-5.0D);
        when(event.isApplicable(DamageModifier.BLOCKING)).thenReturn(false);

        listener.onDamage(event);

        assertNoRetaliation();
    }

    @Test
    void secondaryDamageDoesNotRetaliate() {
        listener.startStatusTask();
        DamageFlow flow = new DamageFlow();
        EntityDamageByEntityEvent event = hit(-5.0D);
        boolean[] observed = {false};
        doAnswer(call -> {
            flow.capture(event);
            observed[0] = DamageFlow.isSecondaryDamage(event);
            listener.onDamage(event);
            return null;
        }).when(player).damage(4.0D, attacker);

        DamageFlow.damage(player, 4.0D, attacker);

        assertTrue(observed[0]);
        assertNoRetaliation();
    }

    @Test
    void cancelledCombustEventPreventsTheWholeRetaliation() {
        listener.startStatusTask();
        onCombust(event -> event.setCancelled(true));

        listener.onDamage(hit(-5.0D));

        assertNoRetaliation();
    }

    @Test
    void combustDurationChangedByAnotherPluginIsHonoured() {
        listener.startStatusTask();
        onCombust(event -> event.setDuration(2.0F));

        listener.onDamage(hit(-5.0D));

        verify(attacker).setFireTicks(40);
    }

    @Test
    void retaliationDoesNotShortenALongerBurn() {
        listener.startStatusTask();
        when(attacker.getFireTicks()).thenReturn(200);

        listener.onDamage(hit(-5.0D));

        verify(attacker).setFireTicks(200);
    }

    @Test
    void emptyShieldDoesNotAskForIgnition() {
        listener.startStatusTask();
        when(visualUpdater.getCharges(shield)).thenReturn(0);
        boolean[] dispatched = {false};
        onCombust(event -> dispatched[0] = true);

        listener.onDamage(hit(-5.0D));

        assertFalse(dispatched[0]);
        assertNoRetaliation();
    }

    /** A shield that does not equal {@link #shield}, so mocks keyed on that stack do not match it. */
    private static ItemStack distinctShield() {
        ItemStack other = new ItemStack(Material.SHIELD);
        other.editMeta(Damageable.class, meta -> meta.setDamage(1));
        return other;
    }

    private EntityDamageByEntityEvent hit(double blockingDamage) {
        EntityDamageByEntityEvent event = mock(EntityDamageByEntityEvent.class);
        when(event.getEntity()).thenReturn(player);
        when(event.getDamager()).thenReturn(attacker);
        when(event.isApplicable(DamageModifier.BLOCKING)).thenReturn(true);
        when(event.getDamage(DamageModifier.BLOCKING)).thenReturn(blockingDamage);
        return event;
    }

    private void onCombust(Consumer<EntityCombustByEntityEvent> action) {
        plugin.getServer().getPluginManager().registerEvents(new Listener() {
            @EventHandler
            public void onCombust(EntityCombustByEntityEvent event) {
                action.accept(event);
            }
        }, plugin);
    }

    private void assertNoRetaliation() {
        verify(visualUpdater, never()).updateVisuals(eq(shield), anyInt());
        verify(attacker, never()).setFireTicks(anyInt());
        verify(attacker, never()).setTarget(any());
        verify(attacker, never()).addPotionEffect(any(PotionEffect.class));
    }
}
