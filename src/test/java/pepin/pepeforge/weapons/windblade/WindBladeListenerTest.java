package pepin.pepeforge.weapons.windblade;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.Test;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.util.aura.AuraManager;
import pepin.pepeforge.util.cooldown.CooldownManager;
import pepin.pepeforge.util.scheduler.ScheduledTaskCompat;
import pepin.pepeforge.util.scheduler.SchedulerCompat;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class WindBladeListenerTest {

    @Test
    void holdingTasksQueuedBeforeStopDoNotTouchThePlayer() {
        JavaPlugin plugin = mock(JavaPlugin.class);
        Server server = mock(Server.class);
        when(plugin.getServer()).thenReturn(server);
        Player player = mock(Player.class);
        when(server.getOnlinePlayers()).thenAnswer(call -> List.of(player));
        WindBladeListener listener = new WindBladeListener(plugin, mock(ItemIdentificationService.class),
                mock(ItemAvailabilityService.class), mock(PluginLang.class), mock(CooldownManager.class),
                mock(AuraManager.class));

        List<Runnable> playerTasks = new ArrayList<>();
        List<Runnable> timers = new ArrayList<>();
        try (var scheduler = mockStatic(SchedulerCompat.class)) {
            scheduler.when(() -> SchedulerCompat.forEachOnlinePlayer(eq(plugin), any()))
                    .thenAnswer(call -> {
                        java.util.function.Consumer<Player> action = call.getArgument(1);
                        playerTasks.add(() -> action.accept(player));
                        return null;
                    });
            scheduler.when(() -> SchedulerCompat.runTimer(eq(plugin), any(Runnable.class), anyLong(), anyLong()))
                    .thenAnswer(call -> {
                        timers.add(call.getArgument(1));
                        return mock(ScheduledTaskCompat.class);
                    });

            listener.startHoldingTask();
            timers.get(0).run();
            playerTasks.remove(0).run();
            verify(player).isOnline();

            timers.get(0).run();
            listener.stop();
            clearInvocations(player);
            playerTasks.remove(0).run();
            verifyNoInteractions(player);
        }
    }
}
