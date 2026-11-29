package pepin.pepeforge.item;

import pepin.pepeforge.item.factory.ItemCreator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class ItemRegistry {

    private final Map<String, ItemCreator> creators;

    public ItemRegistry(List<ItemCreator> creators) {
        Objects.requireNonNull(creators, "Item creators");
        LinkedHashMap<String, ItemCreator> orderedCreators = new LinkedHashMap<>();
        for (ItemCreator creator : creators) {
            Objects.requireNonNull(creator, "Item creator");
            String itemId = creator.spec().itemId();
            if (orderedCreators.putIfAbsent(itemId, creator) != null) {
                throw new IllegalArgumentException("Duplicate item id: " + itemId);
            }
        }
        if (orderedCreators.size() != ItemIds.ALL.size()
                || !orderedCreators.keySet().containsAll(ItemIds.ALL)
                || !ItemIds.ALL.containsAll(orderedCreators.keySet())) {
            List<String> missingIds = new ArrayList<>(ItemIds.ALL);
            missingIds.removeAll(orderedCreators.keySet());
            List<String> unexpectedIds = new ArrayList<>(orderedCreators.keySet());
            unexpectedIds.removeAll(ItemIds.ALL);
            throw new IllegalArgumentException("Item registry must match ItemIds.ALL exactly; missing="
                    + missingIds + ", unexpected=" + unexpectedIds);
        }
        LinkedHashMap<String, ItemCreator> canonicalCreators = new LinkedHashMap<>();
        for (String itemId : ItemIds.ALL) {
            canonicalCreators.put(itemId, orderedCreators.get(itemId));
        }
        this.creators = Collections.unmodifiableMap(canonicalCreators);
    }

    public List<String> itemIds() {
        return List.copyOf(creators.keySet());
    }

    public Optional<String> resolveId(String candidate) {
        if (candidate == null) {
            return Optional.empty();
        }
        String normalized = candidate.toLowerCase(Locale.ROOT);
        return creators.containsKey(normalized) ? Optional.of(normalized) : Optional.empty();
    }

    public ItemCreator requireCreator(String canonicalId) {
        ItemCreator creator = creators.get(Objects.requireNonNull(canonicalId, "Canonical item id"));
        if (creator == null) {
            throw new IllegalArgumentException("Unknown item id: " + canonicalId);
        }
        return creator;
    }

    public boolean contains(String canonicalId) {
        return canonicalId != null && creators.containsKey(canonicalId);
    }
}
