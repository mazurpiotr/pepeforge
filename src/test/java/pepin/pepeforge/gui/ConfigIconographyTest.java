package pepin.pepeforge.gui;

import java.util.List;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigIconographyTest {
    @BeforeAll
    static void startServer() {
        MockBukkit.mock();
    }

    @AfterAll
    static void stopServer() {
        MockBukkit.unmock();
    }

    @Test
    @SuppressWarnings("deprecation")
    void bannerButtonsHideTheirPatternTooltip() {
        List<ItemStack> buttons = List.of(
                ConfigIconography.createStateButton(true, "On"),
                ConfigIconography.createStateButton(false, "Off"),
                ConfigIconography.createBackButton("Back"),
                ConfigIconography.createNextButton("Next"));

        for (ItemStack button : buttons) {
            assertTrue(button.getItemMeta().hasItemFlag(ItemFlag.HIDE_ADDITIONAL_TOOLTIP), button.getType().name());
        }
    }
}
