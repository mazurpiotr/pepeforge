package pepin.pepeforge.gui;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.lang.TestLanguages;
import pepin.pepeforge.gui.itemconfig.greatsword.GreatswordConfig;
import pepin.pepeforge.gui.itemconfig.greatsword.GreatswordConfigListener;
import pepin.pepeforge.weapons.greatsword.GreatswordDefinition;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class GreatswordConfigTest {

    private PepeForgePlugin plugin;
    private YamlConfiguration config;
    private GreatswordConfigListener listener;

    @BeforeAll
    static void startServer() {
        MockBukkit.mock();
    }

    @AfterAll
    static void stopServer() {
        MockBukkit.unmock();
    }

    @BeforeEach
    void setup() {
        plugin = mock(PepeForgePlugin.class);
        config = new YamlConfiguration();
        when(plugin.getConfig()).thenReturn(config);
        listener = new GreatswordConfigListener(plugin);
    }

    @Test
    void modeTogglesAndIdleLimitIsOnlyEditableInContinuousMode() {
        assertFalse(listener.handleClick(click(23, false)));
        assertFalse(config.contains(GreatswordDefinition.MOMENTUM_IDLE_TICKS_PATH));

        assertTrue(listener.handleClick(click(22, true)));
        assertEquals("CONTINUOUS", config.getString(GreatswordDefinition.MOMENTUM_MODE_PATH));

        assertTrue(listener.handleClick(click(23, false)));
        assertEquals(25, config.getInt(GreatswordDefinition.MOMENTUM_IDLE_TICKS_PATH));
        config.set(GreatswordDefinition.MOMENTUM_IDLE_TICKS_PATH, 60);
        assertTrue(listener.handleClick(click(23, false)));
        assertEquals(60, config.getInt(GreatswordDefinition.MOMENTUM_IDLE_TICKS_PATH));
        config.set(GreatswordDefinition.MOMENTUM_IDLE_TICKS_PATH, 10);
        assertTrue(listener.handleClick(click(23, true)));
        assertEquals(10, config.getInt(GreatswordDefinition.MOMENTUM_IDLE_TICKS_PATH));

        assertTrue(listener.handleClick(click(22, true)));
        assertEquals("WINDOW", config.getString(GreatswordDefinition.MOMENTUM_MODE_PATH));
        verify(plugin, times(5)).saveConfig();
    }

    @Test
    void resetRestoresMomentumDefaults() {
        config.set(GreatswordDefinition.MOMENTUM_MODE_PATH, "CONTINUOUS");
        config.set(GreatswordDefinition.MOMENTUM_IDLE_TICKS_PATH, 45);
        config.set(GreatswordDefinition.MOMENTUM_CUE_ENABLED_PATH, false);

        assertTrue(listener.handleClick(click(18, true)));

        assertTrue(config.getBoolean(GreatswordDefinition.MOMENTUM_CUE_ENABLED_PATH));

        assertEquals("WINDOW", config.getString(GreatswordDefinition.MOMENTUM_MODE_PATH));
        assertEquals(20, config.getInt(GreatswordDefinition.MOMENTUM_IDLE_TICKS_PATH));
    }

    @Test
    void cueToggleSwitchesTheSound() {
        assertTrue(listener.handleClick(click(24, true)));
        assertFalse(config.getBoolean(GreatswordDefinition.MOMENTUM_CUE_ENABLED_PATH));
        assertTrue(listener.handleClick(click(24, false)));
        assertTrue(config.getBoolean(GreatswordDefinition.MOMENTUM_CUE_ENABLED_PATH));
        verify(plugin, times(2)).saveConfig();

        Inventory inventory = mock(Inventory.class);
        new GreatswordConfig(plugin, new ConfigText(TestLanguages.answerText(mock(PluginLang.class), "en_us"))).build(inventory);
        verify(inventory).setItem(eq(24), any(ItemStack.class));
    }

    @Test
    void idleLimitButtonIsShownOnlyInContinuousMode() {
        Inventory inventory = mock(Inventory.class);
        new GreatswordConfig(plugin, new ConfigText(TestLanguages.answerText(mock(PluginLang.class), "en_us"))).build(inventory);
        verify(inventory).setItem(23, null);
        verify(inventory, never()).setItem(eq(23), notNull());

        config.set(GreatswordDefinition.MOMENTUM_MODE_PATH, "CONTINUOUS");
        clearInvocations(inventory);
        new GreatswordConfig(plugin, new ConfigText(TestLanguages.answerText(mock(PluginLang.class), "en_us"))).build(inventory);
        verify(inventory).setItem(eq(23), any(ItemStack.class));
        verify(inventory).setItem(eq(22), any(ItemStack.class));
    }

    private static InventoryClickEvent click(int slot, boolean leftClick) {
        InventoryClickEvent event = mock(InventoryClickEvent.class);
        when(event.getSlot()).thenReturn(slot);
        when(event.isLeftClick()).thenReturn(leftClick);
        return event;
    }
}
