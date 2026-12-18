package pepin.pepeforge.lang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

class PluralRulesTest {

    @ParameterizedTest
    @CsvSource({
            "en_us, 1, ONE", "en_us, 1.0, ONE", "en_us, 0, OTHER", "en_us, 1.5, OTHER", "en_us, 2, OTHER",
            "de_de, 1, ONE", "de_de, 0.5, OTHER", "de_de, 21, OTHER", "de_de, -1, ONE",
            "pl_pl, 1, ONE", "pl_pl, 2, FEW", "pl_pl, 4, FEW", "pl_pl, 22, FEW", "pl_pl, 104, FEW",
            "pl_pl, 0, MANY", "pl_pl, 5, MANY", "pl_pl, 11, MANY", "pl_pl, 12, MANY", "pl_pl, 14, MANY",
            "pl_pl, 21, MANY", "pl_pl, 112, MANY", "pl_pl, 0.5, OTHER", "pl_pl, 1.5, OTHER", "pl_pl, 2.25, OTHER",
            "fr_fr, 1, OTHER", "xx, 2, OTHER"})
    void selectsTheCldrCategory(String language, String value, PluralCategory expected) {
        assertEquals(expected, PluralRules.select(language, new BigDecimal(value)));
    }

    @Test
    void findsTheFormFallsBackToOtherAndAcceptsAPlainString() {
        YamlConfiguration language = new YamlConfiguration();
        language.set("units.blocks.one", "{value} block");
        language.set("units.blocks.other", "{value} blocks");
        language.set("units.hp", "{value} HP");

        assertEquals("{value} block", PluralForms.find(language, "units.blocks", PluralCategory.ONE));
        assertEquals("{value} blocks", PluralForms.find(language, "units.blocks", PluralCategory.FEW));
        assertEquals("{value} HP", PluralForms.find(language, "units.hp", PluralCategory.ONE));
        assertNull(PluralForms.find(language, "units.missing", PluralCategory.OTHER));
    }

    @Test
    void aPartlyTranslatedSectionDoesNotBorrowFormsFromDefaults() {
        YamlConfiguration english = new YamlConfiguration();
        english.set("units.blocks.one", "{value} block");
        english.set("units.blocks.other", "{value} blocks");
        YamlConfiguration custom = new YamlConfiguration();
        custom.set("units.blocks.other", "{value} blocchi");
        custom.setDefaults(english);

        assertEquals("{value} blocchi", PluralForms.find(custom, "units.blocks", PluralCategory.ONE));
    }

    @Test
    void anOlderCustomFileKeepsItsSingleFormOverPluralDefaults() {
        YamlConfiguration english = new YamlConfiguration();
        english.set("units.blocks.one", "{value} block");
        english.set("units.blocks.other", "{value} blocks");
        YamlConfiguration custom = new YamlConfiguration();
        custom.set("units.blocks", "{value} blocchi");
        custom.setDefaults(english);

        assertEquals("{value} blocchi", PluralForms.find(custom, "units.blocks", PluralCategory.ONE));
    }
}
