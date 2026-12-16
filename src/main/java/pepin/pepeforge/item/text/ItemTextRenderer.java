package pepin.pepeforge.item.text;

import java.math.BigDecimal;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.Nullable;
import pepin.pepeforge.item.text.RenderedItemText.Part;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.util.ColorUtil;
import pepin.pepeforge.util.itemmeta.DataComponentCompat;
import pepin.pepeforge.util.itemmeta.ItemMetaCompat;

public final class ItemTextRenderer {
    private static final Pattern PLACEHOLDER = Pattern.compile("\\{([a-zA-Z0-9_]+)}");

    private final JavaPlugin plugin;
    private final PluginLang lang;

    public ItemTextRenderer(JavaPlugin plugin, PluginLang lang) {
        this.plugin = plugin;
        this.lang = lang;
    }

    public void apply(ItemStack item, ItemTextDefinition definition, ItemTextData data) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return;
        }
        RenderedItemText text = render(definition, data);
        if (plugin.getConfig().getBoolean("translations.use_client_side", true)
                && DataComponentCompat.applyItemText(item, text)) {
            return;
        }
        if (!text.name().isEmpty()) {
            Part base = text.name().get(0);
            Part suffix = text.name().get(1);
            String name = base.fallback() + legacyColor(suffix.color()) + " " + suffix.fallback();
            ItemMetaCompat.setItemName(meta, name);
            ItemMetaCompat.setDisplayName(meta, name);
        }
        ItemMetaCompat.setLore(meta, text.lore().stream().map(Part::fallback).toList());
        item.setItemMeta(meta);
    }

    public RenderedItemText render(ItemTextDefinition definition, ItemTextData data) {
        String language = serverLanguage();
        List<String> templates = lang.getItemLoreForLang(definition.langPath(), language);
        List<Part> lore = new ArrayList<>();
        int rarityIndex = templates.size() - 1;
        if (rarityIndex >= 0 && ColorUtil.stripLeadingColorCodes(templates.get(rarityIndex)).matches("-+")) {
            rarityIndex--;
        }
        for (int index = 0; index < templates.size(); index++) {
            String template = templates.get(index);
            String path = "lore[" + index + "]";
            Matcher block = PLACEHOLDER.matcher(template);
            if (block.matches() && data.blocks().containsKey(block.group(1))) {
                for (TextValue line : data.blocks().get(block.group(1))) {
                    lore.add(resolve(definition, line, language));
                }
                continue;
            }
            String color = definition.clientColors().getOrDefault(index,
                    index == rarityIndex ? definition.rarity().colorName() : null);
            Part line = template(definition, path, template, definition.loreKey(index), data.values(), color, language);
            lore.add(index == rarityIndex
                    ? new Part(definition.rarity().formatLegacy(line.fallback()), line.translationKey(), line.arguments(), color)
                    : line);
        }
        List<Part> name = new ArrayList<>();
        if (data.nameSuffix() != null) {
            name.add(new Part(definition.nameColor().formatLegacy(lang.getItemNameForLang(definition.langPath(), language)),
                    definition.translationKeyBase() + ".name", List.of(), definition.nameColor().colorName()));
            name.add(resolve(definition, data.nameSuffix(), language));
        }
        return new RenderedItemText(name, lore);
    }

    public String formatNumber(double value) {
        char separator = DecimalFormatSymbols.getInstance(
                Locale.forLanguageTag(serverLanguage().replace('_', '-'))).getDecimalSeparator();
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString().replace('.', separator);
    }

    private Part resolve(ItemTextDefinition definition, TextValue value, String language) {
        if (value instanceof TextValue.Literal literal) {
            return new Part(literal.text(), null, List.of(), literal.color());
        }
        TextValue.Translated translated = (TextValue.Translated) value;
        String path = "items." + definition.langPath() + "." + translated.path();
        String source = lang.getTextForLang(path, language);
        if (path.equals(source)) {
            throw new IllegalArgumentException("Missing item text template: " + path);
        }
        String key = translated.path().replaceFirst("^dynamic_text\\.", "dynamic.")
                .replaceFirst("^features\\.", "feature.");
        return template(definition, translated.path(), source, definition.translationKeyBase() + "." + key,
                translated.arguments(), translated.color(), language);
    }

    private Part template(ItemTextDefinition definition, String path, String source, String key,
                          Map<String, TextValue> values, @Nullable String color, String language) {
        Matcher matcher = PLACEHOLDER.matcher(source);
        // Client arguments follow sorted unique placeholder names, matching the generated positional %N$s
        // format, so translations may reorder placeholders freely.
        Map<String, Part> resolved = new TreeMap<>();
        while (matcher.find()) {
            String name = matcher.group(1);
            if (resolved.containsKey(name)) {
                continue;
            }
            TextValue value = values.get(name);
            if (value == null) {
                throw new IllegalArgumentException("Missing placeholder '" + name
                        + "' in items." + definition.langPath() + "." + path);
            }
            resolved.put(name, resolve(definition, value, language));
        }
        matcher.reset();
        StringBuilder fallback = new StringBuilder();
        while (matcher.find()) {
            matcher.appendReplacement(fallback,
                    Matcher.quoteReplacement(resolved.get(matcher.group(1)).fallback()));
        }
        matcher.appendTail(fallback);
        return new Part(ColorUtil.translate(fallback.toString()), key, List.copyOf(resolved.values()), color);
    }

    private String serverLanguage() {
        return plugin.getConfig().getString("translations.server_language", "en_us");
    }

    private String legacyColor(@Nullable String color) {
        if (color == null) {
            return "";
        }
        return ColorUtil.namedColor(color);
    }
}
