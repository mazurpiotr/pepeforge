package pepin.pepeforge.item.factory;

import org.bukkit.attribute.Attribute;
import org.jspecify.annotations.NonNull;

import java.util.Objects;

public record ItemAttributeSpec(@NonNull Attribute attribute, @NonNull String idSuffix, double value) {

    public ItemAttributeSpec {
        Objects.requireNonNull(attribute, "Attribute");
        Objects.requireNonNull(idSuffix, "Attribute id suffix");
        if (idSuffix.isBlank()) {
            throw new IllegalArgumentException("Attribute id suffix must not be blank");
        }
    }
}
