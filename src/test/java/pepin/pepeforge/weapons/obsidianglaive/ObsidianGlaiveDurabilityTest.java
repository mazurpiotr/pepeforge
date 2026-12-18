package pepin.pepeforge.weapons.obsidianglaive;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockito.MockedStatic;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.ItemFactoryTestSupport;
import pepin.pepeforge.item.ItemIds;
import pepin.pepeforge.item.ItemRuntime;
import pepin.pepeforge.item.text.ItemTextRenderer;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.util.itemmeta.AttackAnimationCompat;
import pepin.pepeforge.util.itemmeta.AttackRangeCompat;
import pepin.pepeforge.util.scheduler.SchedulerCompat;
import pepin.pepeforge.util.ui.ActionBarHelper;
import pepin.pepeforge.weapons.obsidianglaive.compat.GlaiveCombatAdapter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ObsidianGlaiveDurabilityTest {
    @BeforeAll
    static void startServer() {
        MockBukkit.mock();
    }

    @AfterAll
    static void stopServer() {
        MockBukkit.unmock();
    }

    @Test
    void immediateComboPreservesTheServerCapturedStackAndWearOnEveryStage() {
        try (Fixture f = new Fixture(false)) {
            ItemStack original = f.held();
            ItemStack offHand = f.slots.get(40);
            f.listener.refreshEquipment(f.player, false);
            for (int hit = 1; hit <= 9; hit++) {
                f.hitAndWear();
                assertSame(original, f.held());
                assertEquals(hit, f.wear());
                assertEquals(hit % 3, f.state.getStage(f.held()));
                assertSame(offHand, f.slots.get(40));
            }
            verify(f.inventory, never()).setItemInMainHand(any());
            verify(f.inventory, never()).setItem(anyInt(), any());
            assertEquals(9, f.expiries.size());
        }
    }

    @Test
    void firstHitInitializesEquipmentAndRefreshesOldItemsWithoutReplacingTheStack() {
        for (boolean outdated : new boolean[]{false, true}) {
            try (Fixture f = new Fixture(outdated)) {
                ItemStack captured = f.held();
                f.hitAndWear();
                assertSame(captured, f.held());
                assertEquals(1, f.wear());
                assertEquals(1, f.state.getStage(f.held()));
                assertTrue(f.state.hasCurrentRevision(f.held()));
                verify(f.inventory, never()).setItemInMainHand(any());
                verify(f.inventory, never()).setItem(anyInt(), any());
            }
        }
    }

    @Test
    void timeoutInsideDamageDispatchKeepsWearAndImmediatelyRestartsWithACut() {
        try (Fixture f = new Fixture(false)) {
            f.hitAndWear();
            f.hitAndWear();
            ItemStack captured = f.held();
            f.tick.set(260L);
            f.hitAndWear();
            assertSame(captured, f.held());
            assertEquals(3, f.wear());
            assertEquals(1, f.state.getStage(f.held()));
            verify(f.inventory, never()).setItemInMainHand(any());
            verify(f.inventory, never()).setItem(anyInt(), any());
        }
    }

    @Test
    void nativeBreakageAfterEachComboStageCannotRestoreTheWeaponOrChangeTheOffHand() {
        for (int stage = 0; stage < 3; stage++) {
            try (Fixture f = new Fixture(false)) {
                for (int hit = 0; hit < stage; hit++) {
                    f.hitAndWear();
                }
                ItemStack offHand = f.slots.get(40);
                Damageable meta = (Damageable) f.held().getItemMeta();
                meta.setDamage(Material.DIAMOND_SWORD.getMaxDurability() - 1);
                f.held().setItemMeta(meta);
                f.hitAndWear();
                assertNull(f.held());
                f.listener.refreshEquipment(f.player, false);
                f.expiries.forEach(Runnable::run);
                f.listener.stop();
                assertNull(f.held());
                assertSame(offHand, f.slots.get(40));
                verify(f.inventory, never()).setItemInMainHand(any());
                verify(f.inventory, never()).setItem(anyInt(), any());
            }
        }
    }

    @Test
    void occupiedOffHandPreservesVanillaWearAndTheShieldWithoutAdvancingCombo() {
        try (Fixture f = new Fixture(false);
                MockedStatic<ActionBarHelper> actionBars = mockStatic(ActionBarHelper.class)) {
            ItemStack shield = new ItemStack(Material.SHIELD);
            f.slots.put(40, shield);
            ItemStack captured = f.held();
            f.hitAndWear();
            assertSame(captured, f.held());
            assertSame(shield, f.slots.get(40));
            assertEquals(1, f.wear());
            assertEquals(0, f.state.getStage(f.held()));
            verify(f.inventory, never()).setItemInMainHand(any());
            verify(f.inventory, never()).setItem(anyInt(), any());
        }
    }

    private static final class Fixture implements AutoCloseable {
        private final JavaPlugin plugin = mock(JavaPlugin.class);
        private final Player player = mock(Player.class);
        private final PlayerInventory inventory = mock(PlayerInventory.class);
        private final LivingEntity target = mock(LivingEntity.class);
        private final World world = mock(World.class);
        private final Map<Integer, ItemStack> slots = new HashMap<>();
        private final AtomicLong tick = new AtomicLong(100L);
        private final List<Runnable> expiries = new ArrayList<>();
        private final MockedStatic<AttackAnimationCompat> animation = mockStatic(AttackAnimationCompat.class);
        private final MockedStatic<AttackRangeCompat> range = mockStatic(AttackRangeCompat.class);
        private final MockedStatic<SchedulerCompat> scheduler = mockStatic(SchedulerCompat.class);
        private final ItemFactory factory;
        private final ObsidianGlaiveItemState state;
        private final ObsidianGlaiveListener listener;

        private Fixture(boolean outdated) {
            YamlConfiguration config = new YamlConfiguration();
            config.set("translations.use_client_side", false);
            PluginLang lang = mock(PluginLang.class);
            when(plugin.getName()).thenReturn("PepeForge");
            when(plugin.namespace()).thenReturn("pepeforge");
            when(plugin.getServer()).thenReturn(Bukkit.getServer());
            when(plugin.getConfig()).thenReturn(config);
            when(plugin.getLogger()).thenReturn(mock(Logger.class));
            when(lang.getItemNameForLang(anyString(), anyString())).thenAnswer(i -> i.getArgument(0));
            when(lang.getItemLoreForLang(anyString(), anyString())).thenAnswer(i -> new ArrayList<>(
                    List.of("---", "Attack", "Left-click", "One-Handed", "Rare", "---")));
            when(lang.getTextForLang(anyString(), anyString())).thenAnswer(i -> i.getArgument(0));
            animation.when(() -> AttackAnimationCompat.apply(any(), anyBoolean())).thenReturn(true);
            range.when(() -> AttackRangeCompat.apply(any(), anyDouble(), anyDouble(), anyDouble(), anyDouble(), anyDouble()))
                    .thenReturn(true);
            ObsidianGlaiveSettings settings = ObsidianGlaiveSettings.fromConfig(config);
            ObsidianGlaiveItemState originalState = new ObsidianGlaiveItemState(plugin, settings);
            ItemRuntime originalRuntime = ItemFactoryTestSupport.createRuntime(plugin, lang, null,
                    new ItemTextRenderer(plugin, lang), originalState);
            ItemFactory originalFactory = originalRuntime.factory();
            slots.put(0, originalFactory.create(ItemIds.OBSIDIAN_GLAIVE));
            slots.put(40, new ItemStack(Material.AIR));
            state = outdated ? new ObsidianGlaiveItemState(plugin, settings) : originalState;
            ItemRuntime runtime = outdated ? ItemFactoryTestSupport.createRuntime(plugin, lang, null,
                    new ItemTextRenderer(plugin, lang), state) : originalRuntime;
            factory = runtime.factory();

            when(player.getUniqueId()).thenReturn(UUID.randomUUID());
            when(player.getInventory()).thenReturn(inventory);
            when(player.getWorld()).thenReturn(world);
            when(player.isOnline()).thenReturn(true);
            when(player.getGameMode()).thenReturn(GameMode.SURVIVAL);
            when(player.getEyeLocation()).thenAnswer(i -> new Location(world, 0, 1.62, 0));
            when(inventory.getItemInMainHand()).thenAnswer(i -> held());
            when(inventory.getItemInOffHand()).thenAnswer(i -> slots.get(40));
            when(inventory.getItem(anyInt())).thenAnswer(i -> slots.get(i.<Integer>getArgument(0)));
            when(inventory.getSize()).thenReturn(41);
            // Inventory setters copy stacks, as CraftInventory does; the attack retains the old handle.
            doAnswer(i -> { slots.put(0, i.<ItemStack>getArgument(0).clone()); return null; })
                    .when(inventory).setItemInMainHand(any());
            doAnswer(i -> { slots.put(i.getArgument(0), i.<ItemStack>getArgument(1).clone()); return null; })
                    .when(inventory).setItem(anyInt(), any());
            when(target.isValid()).thenReturn(true);
            when(target.getWorld()).thenReturn(world);
            when(target.getVelocity()).thenAnswer(i -> new Vector());
            when(target.getLocation()).thenAnswer(i -> new Location(world, 0, 0, 2.8));
            when(target.getBoundingBox()).thenReturn(new BoundingBox(-0.3, 0, 2.5, 0.3, 1.8, 3.1));
            when(world.getGameTime()).thenAnswer(i -> tick.get());
            when(world.isChunkLoaded(anyInt(), anyInt())).thenReturn(true);
            when(world.getNearbyEntities(any(BoundingBox.class))).thenReturn(List.of());
            scheduler.when(() -> SchedulerCompat.isOwnedByCurrentRegion(any(Entity.class))).thenReturn(true);
            scheduler.when(() -> SchedulerCompat.isOwnedByCurrentRegion(any(World.class), anyInt(), anyInt(), anyInt(), anyInt()))
                    .thenReturn(true);
            scheduler.when(() -> SchedulerCompat.runLaterForPlayer(eq(player), eq(plugin), any(Runnable.class),
                    any(Runnable.class), eq(160L))).thenAnswer(i -> {
                        expiries.add(i.getArgument(2));
                        return (pepin.pepeforge.util.scheduler.ScheduledTaskCompat) () -> {};
                    });
            GlaiveCombatAdapter combat = mock(GlaiveCombatAdapter.class);
            when(combat.capture(player, target)).thenReturn(mock(GlaiveCombatAdapter.Attack.class));
            listener = new ObsidianGlaiveListener(plugin, runtime.identification(), runtime.availability(),
                    lang, settings, combat, state);
            listener.start();
        }

        private ItemStack held() {
            return slots.get(0);
        }

        private int wear() {
            return ((Damageable) held().getItemMeta()).getDamage();
        }

        private void hitAndWear() {
            ItemStack captured = held();
            EntityDamageByEntityEvent event = mock(EntityDamageByEntityEvent.class);
            AtomicBoolean cancelled = new AtomicBoolean();
            when(event.getDamager()).thenReturn(player);
            when(event.getEntity()).thenReturn(target);
            when(event.getCause()).thenReturn(DamageCause.ENTITY_ATTACK);
            when(event.getDamage()).thenReturn(7.0D);
            when(event.getFinalDamage()).thenReturn(7.0D);
            when(event.isCancelled()).thenAnswer(i -> cancelled.get());
            doAnswer(i -> { cancelled.set(i.getArgument(0)); return null; }).when(event).setCancelled(anyBoolean());
            listener.onDamage(event);
            listener.onSuccessfulDamage(event);
            assertFalse(event.isCancelled());
            Damageable meta = (Damageable) captured.getItemMeta();
            meta.setDamage(meta.getDamage() + 1);
            captured.setItemMeta(meta);
            if (meta.getDamage() >= Material.DIAMOND_SWORD.getMaxDurability()) {
                captured.setAmount(0);
                if (held() == captured) {
                    slots.remove(0);
                }
            }
        }

        @Override
        public void close() {
            listener.stop();
            scheduler.close();
            range.close();
            animation.close();
        }
    }
}
