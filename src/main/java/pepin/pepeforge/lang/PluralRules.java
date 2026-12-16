package pepin.pepeforge.lang;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

/**
 * CLDR cardinal plural rules for the languages PepeForge knows. Any other language uses only {@code other}.
 *
 * @see <a href="https://www.unicode.org/cldr/charts/latest/supplemental/language_plural_rules.html">CLDR rules</a>
 */
public final class PluralRules {

    private static final BigInteger TEN = BigInteger.TEN;
    private static final BigInteger HUNDRED = BigInteger.valueOf(100);

    private PluralRules() {
    }

    /** Selects the plural category of a displayed number in the given language, such as {@code de_de}. */
    public static PluralCategory select(String language, BigDecimal value) {
        BigDecimal number = value.abs().stripTrailingZeros();
        boolean integer = number.scale() <= 0;
        BigInteger digits = number.toBigInteger();
        return switch (baseLanguage(language)) {
            case "en", "de" -> integer && digits.equals(BigInteger.ONE) ? PluralCategory.ONE : PluralCategory.OTHER;
            case "pl" -> polish(integer, digits);
            default -> PluralCategory.OTHER;
        };
    }

    /** The categories a language distinguishes; its language file should define exactly these forms. */
    public static Set<PluralCategory> categories(String language) {
        return switch (baseLanguage(language)) {
            case "en", "de" -> EnumSet.of(PluralCategory.ONE, PluralCategory.OTHER);
            case "pl" -> EnumSet.of(PluralCategory.ONE, PluralCategory.FEW, PluralCategory.MANY, PluralCategory.OTHER);
            default -> EnumSet.of(PluralCategory.OTHER);
        };
    }

    private static PluralCategory polish(boolean integer, BigInteger digits) {
        if (!integer) {
            return PluralCategory.OTHER;
        }
        if (digits.equals(BigInteger.ONE)) {
            return PluralCategory.ONE;
        }
        int lastDigit = digits.mod(TEN).intValue();
        int lastTwoDigits = digits.mod(HUNDRED).intValue();
        if (lastDigit >= 2 && lastDigit <= 4 && (lastTwoDigits < 12 || lastTwoDigits > 14)) {
            return PluralCategory.FEW;
        }
        return PluralCategory.MANY;
    }

    private static String baseLanguage(String language) {
        String normalized = language.toLowerCase(Locale.ROOT).replace('-', '_');
        int separator = normalized.indexOf('_');
        return separator < 0 ? normalized : normalized.substring(0, separator);
    }
}
