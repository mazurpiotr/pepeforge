package pepin.pepeforge.util.env;

import java.net.URL;
import java.net.URLClassLoader;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.examination.Examinable;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdventureReflectTest {

    @Test
    void paperPlayerAcceptsTheServerComponent() {
        assertTrue(AdventureReflect.detect(Player.class, AdventureReflectTest.class.getClassLoader()));
    }

    @Test
    void playerWithoutAdventureMethodsIsNotSupported() {
        assertFalse(AdventureReflect.detect(SpigotPlayer.class, AdventureReflectTest.class.getClassLoader()));
    }

    @Test
    void missingAdventureIsNotSupported() throws Exception {
        try (URLClassLoader empty = new URLClassLoader(new URL[0], null)) {
            assertFalse(AdventureReflect.detect(Player.class, empty));
        }
    }

    @Test
    void adventureBundledByAnotherPluginIsNotSupported() throws Exception {
        try (URLClassLoader bundled = new URLClassLoader(new URL[] {
                location(Component.class), location(Key.class), location(Examinable.class)}, null)) {
            Class<?> copy = Class.forName(AdventureReflect.COMPONENT_CLASS, false, bundled);
            assertNotSame(Component.class, copy);

            assertFalse(AdventureReflect.detect(Player.class, bundled));
        }
    }

    private static URL location(Class<?> type) {
        return type.getProtectionDomain().getCodeSource().getLocation();
    }

    /** The shape of Spigot's player: no Adventure audience methods. */
    interface SpigotPlayer {
        void sendMessage(String message);
    }
}
