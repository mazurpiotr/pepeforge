package pepin.pepeforge.weapons.crescentspear;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.bukkit.NamespacedKey;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.world.WorldMock;
import pepin.pepeforge.config.setting.ConfigSpec;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.util.charge.ChargeManager;

class CrescentSpearListenerTest {
    private static JavaPlugin plugin;
    private Player player;
    private CrescentSpearListener listener;
    private ChargeManager charges;

    @BeforeAll
    static void startServer() {
        MockBukkit.mock();
        plugin = MockBukkit.createMockPlugin();
    }

    @AfterAll
    static void stopServer() {
        MockBukkit.unmock();
    }

    @BeforeEach
    void setUp() {
        player = MockBukkit.getMock().addPlayer();
        ItemIdentificationService identification = mock(ItemIdentificationService.class);
        ItemAvailabilityService availability = mock(ItemAvailabilityService.class);
        when(identification.matches(any(), eq(CrescentSpearDefinition.ITEM_ID))).thenReturn(true);
        when(availability.isEnabled(CrescentSpearDefinition.ITEM_ID)).thenReturn(true);
        PluginLang lang = mock(PluginLang.class);
        when(lang.text(anyString())).thenReturn("{bar}");
        listener = new CrescentSpearListener(plugin, identification, availability, lang);
        charges = new ChargeManager(new NamespacedKey(plugin, CrescentSpearDefinition.CHARGES_KEY_STRING));
        listener.startStatusTask();
    }

    @AfterEach
    void tearDown() {
        listener.stop();
    }

    @Test
    void armorStandHitsDoNotGrantCharges() {
        listener.onSuccessfulDamage(hit(mock(ArmorStand.class)));
        assertEquals(0, charges.getCharges(player));
    }

    @Test
    void mobHitsGrantCharges() {
        listener.onSuccessfulDamage(hit(mock(Zombie.class)));
        assertEquals(1, charges.getCharges(player));
    }

    @Test
    void worldChangeForgetsActiveSkillWindowFromTheOtherWorldsClock() {
        WorldMock previous = (WorldMock) player.getWorld();
        previous.setGameTime(10_000L);
        charges.setCharges(player, (int) ConfigSpec.CrescentSpear.CHARGES_REQUIRED.defaultValue());
        listener.onSuccessfulDamage(hit(mock(Zombie.class)));
        assertEquals(0, charges.getCharges(player));

        WorldMock younger = MockBukkit.getMock().addSimpleWorld("younger_" + player.getUniqueId());
        younger.setGameTime(100L);
        player.teleport(younger.getSpawnLocation());
        listener.onWorldChange(new PlayerChangedWorldEvent(player, previous));
        listener.onSuccessfulDamage(hit(mock(Zombie.class)));

        assertEquals(1, charges.getCharges(player));
    }

    private EntityDamageByEntityEvent hit(Entity target) {
        return new EntityDamageByEntityEvent(player, target, DamageCause.ENTITY_ATTACK,
                mock(DamageSource.class), 4.0D);
    }
}
