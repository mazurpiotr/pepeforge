package pepin.pepeforge.item.text;

import java.util.Map;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

public sealed interface TextValue {
    @Nullable String color();

    static Literal literal(String text) {
        return new Literal(text, null);
    }

    static Translated translated(String path, Map<String, TextValue> arguments) {
        return new Translated(path, arguments, null);
    }

    record Literal(String text, @Nullable String color) implements TextValue {
        public Literal {
            Objects.requireNonNull(text);
        }

        public Literal colored(String color) {
            return new Literal(text, color);
        }
    }

    record Translated(String path, Map<String, TextValue> arguments, @Nullable String color) implements TextValue {
        public Translated {
            Objects.requireNonNull(path);
            arguments = Map.copyOf(arguments);
        }

        public Translated colored(String color) {
            return new Translated(path, arguments, color);
        }
    }
}
