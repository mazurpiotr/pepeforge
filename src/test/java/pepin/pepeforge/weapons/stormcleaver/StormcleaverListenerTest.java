package pepin.pepeforge.weapons.stormcleaver;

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
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.util.charge.ChargeManager;

class StormcleaverListenerTest {
    private static JavaPlugin plugin;
    private Player player;
    private StormcleaverListener listener;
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
        when(identification.matches(any(), eq(StormcleaverDefinition.ITEM_ID))).thenReturn(true);
        when(availability.isEnabled(StormcleaverDefinition.ITEM_ID)).thenReturn(true);
        PluginLang lang = mock(PluginLang.class);
        when(lang.text(anyString())).thenReturn("{bar}");
        listener = new StormcleaverListener(plugin, identification, availability, lang);
        charges = new ChargeManager(new NamespacedKey(plugin, StormcleaverDefinition.CHARGES_KEY_STRING));
    }

    @Test
    void armorStandHitsDoNotGrantCharges() {
        listener.onDamage(hit(mock(ArmorStand.class)));
        assertEquals(0, charges.getCharges(player));
    }

    @Test
    void mobHitsGrantCharges() {
        listener.onDamage(hit(mock(Zombie.class)));
        assertEquals(1, charges.getCharges(player));
        listener.stop();
    }

    private EntityDamageByEntityEvent hit(Entity target) {
        return new EntityDamageByEntityEvent(player, target, DamageCause.ENTITY_ATTACK,
                mock(DamageSource.class), 4.0D);
    }
}
