package pepin.pepeforge.weapons.emberfang;

import org.bukkit.ChatColor;
import org.bukkit.Server;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.plugin.PluginManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockito.ArgumentCaptor;
import pepin.pepeforge.config.setting.ConfigSpec;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.item.ItemFactoryTestSupport;
import pepin.pepeforge.item.ItemIds;
import pepin.pepeforge.item.ItemRuntime;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.util.scheduler.ScheduledTaskCompat;
import pepin.pepeforge.util.scheduler.SchedulerCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class EmberfangListenerTest {
    @BeforeAll
    static void startServer() {
        MockBukkit.mock();
    }

    @AfterAll
    static void stopServer() {
        MockBukkit.unmock();
    }

    @Test
    void moduleDamageAndCreatedItemLoreShareTheSnapshotUntilRebuilt() {
        PepeForgePlugin plugin = mock(PepeForgePlugin.class);
        when(plugin.getName()).thenReturn("PepeForge");
        when(plugin.namespace()).thenReturn("pepeforge");
        Server server = mock(Server.class);
        PluginManager pluginManager = mock(PluginManager.class);
        when(plugin.getServer()).thenReturn(server);
        when(server.getPluginManager()).thenReturn(pluginManager);
        when(server.getOnlinePlayers()).thenReturn(List.of());

        YamlConfiguration config = new YamlConfiguration();
        config.set("translations.use_client_side", false);
        config.set("items.emberfang.recipe_enabled", false);
        when(plugin.getConfig()).thenReturn(config);
        PluginLang lang = mock(PluginLang.class);
        when(lang.getItemNameForLang("emberfang", "en_us")).thenReturn("Emberfang");
        when(lang.getItemLoreForLang("emberfang", "en_us"))
                .thenAnswer(call -> new ArrayList<>(List.of("{ember}")));
        when(lang.getTextForLang("items.emberfang.dynamic_text.ember", "en_us"))
                .thenReturn("Fire damage: {fire_damage}");

        Player player = mock(Player.class);
        when(player.getInventory()).thenReturn(mock(PlayerInventory.class));

        try (var scheduler = mockStatic(SchedulerCompat.class)) {
            scheduler.when(() -> SchedulerCompat.runTimer(eq(plugin), any(), anyLong(), anyLong()))
                    .thenAnswer(call -> mock(ScheduledTaskCompat.class));

            EmberfangSettings originalSettings = EmberfangSettings.fromConfig(config);
            ItemRuntime original = ItemFactoryTestSupport.createRuntime(plugin, lang, null);
            config.set(ConfigSpec.Emberfang.FIRE_DAMAGE.path(), 2.5);
            assertModuleDamageAndLore(plugin, original, originalSettings, player, "4", 9.0);

            ItemRuntime rebuilt = ItemFactoryTestSupport.createRuntime(plugin, lang, null);
            assertModuleDamageAndLore(plugin, rebuilt, EmberfangSettings.fromConfig(config), player, "2.5", 7.5);
        }
    }

    @Test
    void tasksQueuedBeforeStopNeitherBurnNorRefreshThePlayer() {
        PepeForgePlugin plugin = mock(PepeForgePlugin.class);
        Server server = mock(Server.class);
        when(plugin.getServer()).thenReturn(server);
        Player player = mock(Player.class);
        UUID playerId = UUID.randomUUID();
        when(player.getUniqueId()).thenReturn(playerId);
        when(server.getOnlinePlayers()).thenAnswer(call -> List.of(player));
        when(server.getPlayer(playerId)).thenReturn(player);
        PlayerInventory inventory = mock(PlayerInventory.class);
        when(player.getInventory()).thenReturn(inventory);
        when(inventory.getStorageContents()).thenReturn(new ItemStack[0]);
        when(inventory.getItemInMainHand()).thenReturn(mock(ItemStack.class));
        ItemIdentificationService identification = mock(ItemIdentificationService.class);
        ItemAvailabilityService availability = mock(ItemAvailabilityService.class);
        when(identification.matches(any(), eq(EmberfangDefinition.ITEM_ID))).thenReturn(true);
        when(availability.isEnabled(EmberfangDefinition.ITEM_ID)).thenReturn(true);
        EmberfangItemUpdater updater = mock(EmberfangItemUpdater.class);

        List<Runnable> playerTasks = new ArrayList<>();
        List<Runnable> delayedTasks = new ArrayList<>();
        List<Runnable> timers = new ArrayList<>();
        try (var scheduler = mockStatic(SchedulerCompat.class)) {
            scheduler.when(() -> SchedulerCompat.runForPlayer(eq(player), eq(plugin), any(Runnable.class)))
                    .thenAnswer(call -> playerTasks.add(call.getArgument(2)));
            scheduler.when(() -> SchedulerCompat.runLater(eq(plugin), any(Runnable.class), anyLong()))
                    .thenAnswer(call -> delayedTasks.add(call.getArgument(1)));
            scheduler.when(() -> SchedulerCompat.runTimer(eq(plugin), any(Runnable.class), anyLong(), anyLong()))
                    .thenAnswer(call -> {
                        timers.add(call.getArgument(1));
                        return mock(ScheduledTaskCompat.class);
                    });
            EmberfangListener listener = new EmberfangListener(plugin, identification, availability, updater,
                    EmberfangSettings.fromConfig(new YamlConfiguration()), mock(PluginLang.class));

            listener.start();
            playerTasks.remove(0).run();
            timers.get(0).run();
            playerTasks.remove(0).run();
            verify(player).damage(anyDouble(), any(org.bukkit.damage.DamageSource.class));

            timers.get(0).run();
            listener.onHeldSlotChange(new PlayerItemHeldEvent(player, 0, 1));
            listener.stop();
            clearInvocations(player, inventory);
            playerTasks.remove(0).run();
            delayedTasks.remove(0).run();

            assertEquals(List.of(), playerTasks);
            verify(player, never()).damage(anyDouble(), any(org.bukkit.damage.DamageSource.class));
            verifyNoInteractions(inventory);
        }
    }

    private void assertModuleDamageAndLore(PepeForgePlugin plugin, ItemRuntime runtime,
            EmberfangSettings settings, Player player, String expectedLoreDamage, double expectedHitDamage) {
        PluginManager pluginManager = plugin.getServer().getPluginManager();
        clearInvocations(pluginManager);
        EmberfangModule module = new EmberfangModule(plugin, runtime.factory(), settings,
                runtime.identification(), runtime.availability(), runtime.emberfangUpdater());
        try {
            module.onEnable();
            ArgumentCaptor<EmberfangListener> listener = ArgumentCaptor.forClass(EmberfangListener.class);
            verify(pluginManager).registerEvents(listener.capture(), eq(plugin));

            ItemStack item = runtime.factory().create(ItemIds.EMBERFANG);
            assertEquals(List.of("Fire damage: " + expectedLoreDamage),
                    item.getItemMeta().getLore().stream().map(ChatColor::stripColor).toList());
            when(player.getInventory().getItemInMainHand()).thenReturn(item);
            EntityDamageByEntityEvent event = hit(player, mock(LivingEntity.class));
            listener.getValue().addFireDamage(event);

            verify(event).setDamage(expectedHitDamage);
        } finally {
            module.onDisable();
        }
    }

    private EntityDamageByEntityEvent hit(Player player, LivingEntity target) {
        EntityDamageByEntityEvent event = mock(EntityDamageByEntityEvent.class);
        when(event.getDamager()).thenReturn(player);
        when(event.getEntity()).thenReturn(target);
        when(event.getDamage()).thenReturn(5.0);
        return event;
    }
}
