package pepin.pepeforge.util.env;

import java.lang.reflect.Method;
import org.bukkit.entity.Player;

/**
 * Detects whether the server API exposes Adventure natively.
 *
 * <p>Plugin class loaders on Spigot can resolve classes bundled by other plugins, so the presence of an Adventure
 * class proves nothing. The server supports Adventure only when its {@link Player} accepts the same
 * {@code Component} class this plugin resolves.
 */
public final class AdventureReflect {

    static final String COMPONENT_CLASS = "net.kyori.adventure.text.Component";

    private static final boolean ADVENTURE_SUPPORTED =
            detect(Player.class, AdventureReflect.class.getClassLoader());

    private AdventureReflect() {
    }

    public static boolean isSupported() {
        return ADVENTURE_SUPPORTED;
    }

    static boolean detect(Class<?> playerType, ClassLoader loader) {
        // The API is inspected first, so servers without Adventure never look the class up through the plugin
        // class loader, which on Spigot would borrow another plugin's copy and log a warning about it.
        for (Method method : playerType.getMethods()) {
            Class<?>[] parameters = method.getParameterTypes();
            if (method.getName().equals("sendActionBar") && parameters.length == 1
                    && parameters[0].getName().equals(COMPONENT_CLASS)) {
                return resolvesTo(parameters[0], loader);
            }
        }
        return false;
    }

    private static boolean resolvesTo(Class<?> serverComponent, ClassLoader loader) {
        try {
            return Class.forName(COMPONENT_CLASS, false, loader) == serverComponent;
        } catch (ClassNotFoundException | LinkageError unsupported) {
            return false;
        }
    }
}
