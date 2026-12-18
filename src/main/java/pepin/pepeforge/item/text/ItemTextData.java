package pepin.pepeforge.item.text;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

public record ItemTextData(Map<String, TextValue> values, Map<String, List<TextValue>> blocks,
                           @Nullable TextValue nameSuffix) {
    public ItemTextData {
        values = Map.copyOf(values);
        Map<String, List<TextValue>> copy = new HashMap<>();
        blocks.forEach((key, lines) -> copy.put(key, List.copyOf(lines)));
        blocks = Map.copyOf(copy);
    }

    public static ItemTextData values(Map<String, TextValue> values) {
        return new ItemTextData(values, Map.of(), null);
    }

    public ItemTextData withBlock(String name, List<TextValue> lines) {
        Map<String, List<TextValue>> copy = new HashMap<>(blocks);
        copy.put(name, lines);
        return new ItemTextData(values, copy, nameSuffix);
    }

    public ItemTextData withNameSuffix(TextValue suffix) {
        return new ItemTextData(values, blocks, suffix);
    }
}
