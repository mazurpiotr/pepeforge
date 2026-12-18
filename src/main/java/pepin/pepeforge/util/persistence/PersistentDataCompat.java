package pepin.pepeforge.util.persistence;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.persistence.PersistentDataHolder;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public final class PersistentDataCompat {

    private PersistentDataCompat() {
    }

    public static int getInt(Player player, @NotNull NamespacedKey key) {
        PersistentDataContainer container = getWritableContainer(player);
        @NotNull NamespacedKey nonNullKey = Objects.requireNonNull(key);
        @NotNull PersistentDataType<Integer, Integer> integerType = Objects.requireNonNull(
            PersistentDataType.INTEGER);
        return container.getOrDefault(nonNullKey, integerType, 0);
    }

    public static void setInt(Player player, @NotNull NamespacedKey key, int value) {
        @NotNull NamespacedKey nonNullKey = Objects.requireNonNull(key);
        @NotNull PersistentDataType<Integer, Integer> integerType = Objects.requireNonNull(
            PersistentDataType.INTEGER);
        getWritableContainer(player).set(nonNullKey, integerType, value);
    }

    /**
     * Reads a value, or returns {@code null} when the key is missing or holds another type. Tags in the
     * {@code pepeforge} namespace can be written by commands such as {@code /give}, so a wrong type must not
     * make every handler that inspects the item throw.
     */
    public static <P, C> @Nullable C get(PersistentDataContainer container, NamespacedKey key,
            PersistentDataType<P, C> type) {
        return container.has(key, type) ? container.get(key, type) : null;
    }

    /** Like {@link #get}, but returns {@code defaultValue} when the key is missing or holds another type. */
    public static <P, C> C getOrDefault(PersistentDataContainer container, NamespacedKey key,
            PersistentDataType<P, C> type, C defaultValue) {
        C value = get(container, key, type);
        return value == null ? defaultValue : value;
    }

    private static PersistentDataContainer getWritableContainer(Player player) {
        // Select Bukkit's writable getter rather than Paper's OfflinePlayer read-only view.
        return ((PersistentDataHolder) player).getPersistentDataContainer();
    }
}
