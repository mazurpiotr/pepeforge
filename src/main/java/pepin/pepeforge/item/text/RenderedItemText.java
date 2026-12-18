package pepin.pepeforge.item.text;

import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

public record RenderedItemText(List<Part> name, List<Part> lore) {
    public RenderedItemText {
        name = List.copyOf(name);
        lore = List.copyOf(lore);
    }

    public record Part(String fallback, @Nullable String translationKey, List<Part> arguments,
                       @Nullable String color) {
        public Part {
            Objects.requireNonNull(fallback);
            arguments = List.copyOf(arguments);
        }
    }
}
