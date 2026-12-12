package pepin.pepeforge.util.env;

import java.util.Objects;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Loads platform-specific adapters by class name, so their API references are linked only on platforms that
 * provide them. When the adapter cannot be loaded or initialized, including linkage errors from an API that changed
 * shape, a warning is logged and the portable fallback is used instead of breaking the calling facade.
 */
public final class PlatformAdapters {

    private static final Logger LOGGER = Logger.getLogger("PepeForge");
    private static final Class<?>[] NO_PARAMETERS = new Class<?>[0];

    private PlatformAdapters() {
    }

    /**
     * Instantiates {@code className} through its no-argument constructor.
     *
     * @param warning logged with the cause when the adapter cannot be used; it should name the fallback
     */
    public static <T> T load(Class<T> type, String className, String warning, Supplier<? extends T> fallback) {
        return load(type, className, warning, fallback, NO_PARAMETERS);
    }

    /**
     * Instantiates {@code className} through the public constructor taking {@code parameterTypes}.
     *
     * @param warning logged with the cause when the adapter cannot be used; it should name the fallback
     */
    public static <T> T load(Class<T> type, String className, String warning, Supplier<? extends T> fallback,
            Class<?>[] parameterTypes, Object... arguments) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(className, "className");
        Objects.requireNonNull(warning, "warning");
        Objects.requireNonNull(fallback, "fallback");
        Object adapter;
        try {
            adapter = Class.forName(className).getConstructor(parameterTypes).newInstance(arguments);
        } catch (ReflectiveOperationException | LinkageError error) {
            LOGGER.log(Level.WARNING, warning, error);
            return Objects.requireNonNull(fallback.get(), "fallback adapter");
        }
        // An adapter of the wrong type is a programming error, not a platform difference.
        return type.cast(adapter);
    }
}
