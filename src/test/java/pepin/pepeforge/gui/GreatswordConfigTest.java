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
import pepin.pepeforge.config.setting.ConfigSpec;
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
        assertFalse(listener.handleClick(click(23, false), 23));
        assertFalse(config.contains(ConfigSpec.Greatsword.MOMENTUM_IDLE_TICKS.path()));

        assertTrue(listener.handleClick(click(22, true), 22));
        assertEquals("CONTINUOUS", config.getString(ConfigSpec.Greatsword.MOMENTUM_MODE.path()));

        assertTrue(listener.handleClick(click(23, false), 23));
        assertEquals(25, config.getInt(ConfigSpec.Greatsword.MOMENTUM_IDLE_TICKS.path()));
        config.set(ConfigSpec.Greatsword.MOMENTUM_IDLE_TICKS.path(), 60);
        assertTrue(listener.handleClick(click(23, false), 23));
        assertEquals(60, config.getInt(ConfigSpec.Greatsword.MOMENTUM_IDLE_TICKS.path()));
        config.set(ConfigSpec.Greatsword.MOMENTUM_IDLE_TICKS.path(), 15);
        assertTrue(listener.handleClick(click(23, true), 23));
        assertEquals(15, config.getInt(ConfigSpec.Greatsword.MOMENTUM_IDLE_TICKS.path()));

        assertTrue(listener.handleClick(click(22, true), 22));
        assertEquals("WINDOW", config.getString(ConfigSpec.Greatsword.MOMENTUM_MODE.path()));
        verify(plugin, times(5)).saveConfig();
    }

    @Test
    void resetRestoresMomentumDefaults() {
        config.set(ConfigSpec.Greatsword.MOMENTUM_MODE.path(), "CONTINUOUS");
        config.set(ConfigSpec.Greatsword.MOMENTUM_IDLE_TICKS.path(), 45);
        config.set(ConfigSpec.Greatsword.MOMENTUM_CUE_ENABLED.path(), false);

        assertTrue(listener.handleClick(click(18, true), 18));

        assertTrue(config.getBoolean(ConfigSpec.Greatsword.MOMENTUM_CUE_ENABLED.path()));

        assertEquals("WINDOW", config.getString(ConfigSpec.Greatsword.MOMENTUM_MODE.path()));
        assertEquals(20, config.getInt(ConfigSpec.Greatsword.MOMENTUM_IDLE_TICKS.path()));
    }

    @Test
    void cueToggleSwitchesTheSound() {
        assertTrue(listener.handleClick(click(24, true), 24));
        assertFalse(config.getBoolean(ConfigSpec.Greatsword.MOMENTUM_CUE_ENABLED.path()));
        assertTrue(listener.handleClick(click(24, false), 24));
        assertTrue(config.getBoolean(ConfigSpec.Greatsword.MOMENTUM_CUE_ENABLED.path()));
        verify(plugin, times(2)).saveConfig();

        Inventory inventory = mock(Inventory.class);
        new GreatswordConfig(plugin, new ConfigText(TestLanguages.answerText(mock(PluginLang.class), "en_us"))).build(inventory, 0);
        verify(inventory).setItem(eq(24), any(ItemStack.class));
    }

    @Test
    void idleLimitButtonIsShownOnlyInContinuousMode() {
        Inventory inventory = mock(Inventory.class);
        new GreatswordConfig(plugin, new ConfigText(TestLanguages.answerText(mock(PluginLang.class), "en_us"))).build(inventory, 0);
        verify(inventory).setItem(23, null);
        verify(inventory, never()).setItem(eq(23), notNull());

        config.set(ConfigSpec.Greatsword.MOMENTUM_MODE.path(), "CONTINUOUS");
        clearInvocations(inventory);
        new GreatswordConfig(plugin, new ConfigText(TestLanguages.answerText(mock(PluginLang.class), "en_us"))).build(inventory, 0);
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
