package pepin.pepeforge.util.itemmeta.spigot;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemBreakEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpigotItemDurabilityAdapterTest {

    private final SpigotItemDurabilityAdapter adapter = new SpigotItemDurabilityAdapter();
    private final List<PlayerItemDamageEvent> damageEvents = new ArrayList<>();
    private final List<PlayerItemBreakEvent> breakEvents = new ArrayList<>();
    private boolean cancelDamage;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        Plugin plugin = MockBukkit.createMockPlugin();
        server.getPluginManager().registerEvents(new Listener() {
            @EventHandler
            public void onDamage(PlayerItemDamageEvent event) {
                damageEvents.add(event);
                event.setCancelled(cancelDamage);
            }

            @EventHandler
            public void onBreak(PlayerItemBreakEvent event) {
                breakEvents.add(event);
            }
        }, plugin);
        player = server.addPlayer();
        player.setGameMode(GameMode.SURVIVAL);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void wearIsAppliedThroughTheItemDamageEvent() {
        hold(Material.DIAMOND_HOE, 10);

        adapter.damage(player, EquipmentSlot.HAND, 3);

        assertEquals(1, damageEvents.size());
        assertEquals(3, damageEvents.getFirst().getDamage());
        assertEquals(13, damageOf(player.getInventory().getItemInMainHand()));
    }

    @Test
    void cancelledDamageEventLeavesTheItemUnchanged() {
        cancelDamage = true;
        hold(Material.DIAMOND_HOE, 10);

        adapter.damage(player, EquipmentSlot.HAND, 3);

        assertEquals(10, damageOf(player.getInventory().getItemInMainHand()));
    }

    @Test
    void creativeAndUnbreakableItemsDoNotWear() {
        hold(Material.DIAMOND_HOE, 10);
        player.setGameMode(GameMode.CREATIVE);
        adapter.damage(player, EquipmentSlot.HAND, 3);

        player.setGameMode(GameMode.SURVIVAL);
        ItemStack unbreakable = player.getInventory().getItemInMainHand();
        unbreakable.editMeta(meta -> meta.setUnbreakable(true));
        player.getInventory().setItemInMainHand(unbreakable);
        adapter.damage(player, EquipmentSlot.HAND, 3);

        assertTrue(damageEvents.isEmpty());
        assertEquals(10, damageOf(player.getInventory().getItemInMainHand()));
    }

    @Test
    void itemBreaksAtItsOwnMaximumDamage() {
        ItemStack bow = new ItemStack(Material.BOW);
        bow.editMeta(Damageable.class, meta -> {
            meta.setMaxDamage(20);
            meta.setDamage(18);
        });
        player.getInventory().setItemInOffHand(bow);

        adapter.damage(player, EquipmentSlot.OFF_HAND, 2);

        assertEquals(1, breakEvents.size());
        assertTrue(player.getInventory().getItemInOffHand().isEmpty());
    }

    @Test
    void unbreakingNeverIncreasesWear() {
        assertEquals(5, SpigotItemDurabilityAdapter.applyUnbreaking(5, 0));
        for (int attempt = 0; attempt < 50; attempt++) {
            int wear = SpigotItemDurabilityAdapter.applyUnbreaking(5, 3);
            assertTrue(wear >= 0 && wear <= 5);
        }
    }

    private void hold(Material material, int damage) {
        ItemStack item = new ItemStack(material);
        item.editMeta(Damageable.class, meta -> meta.setDamage(damage));
        player.getInventory().setItemInMainHand(item);
    }

    private static int damageOf(ItemStack item) {
        return ((Damageable) item.getItemMeta()).getDamage();
    }
}
