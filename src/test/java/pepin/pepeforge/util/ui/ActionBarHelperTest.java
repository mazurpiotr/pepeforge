package pepin.pepeforge.util.ui;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class ActionBarHelperTest {

    @Test
    void usesNoOpSenderWhenAdventureAndBungeeChatAreAbsent() {
        ActionBarSender sender = ActionBarHelper.selectSender(false, className -> false);

        assertInstanceOf(NoOpActionBarSender.class, sender);
    }

    @Test
    void usesNoOpSenderWhenOnlyPlayerSpigotIsPresent() {
        Set<String> present = Set.of(ActionBarHelper.SPIGOT_PLAYER_CLASS);

        ActionBarSender sender = ActionBarHelper.selectSender(false, present::contains);

        assertInstanceOf(NoOpActionBarSender.class, sender);
    }

    @Test
    void usesSpigotSenderWhenBungeeChatIsPresent() {
        Set<String> present = Set.of(ActionBarHelper.SPIGOT_PLAYER_CLASS, ActionBarHelper.BUNGEE_COMPONENT_CLASS);

        ActionBarSender sender = ActionBarHelper.selectSender(false, present::contains);

        assertInstanceOf(SpigotActionBarSenderImpl.class, sender);
    }

    @Test
    void prefersAdventureSenderWhenSupported() {
        ActionBarSender sender = ActionBarHelper.selectSender(true, className -> false);

        assertInstanceOf(AdventureActionBarSenderImpl.class, sender);
    }
}
