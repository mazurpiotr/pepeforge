package pepin.pepeforge.lang;

import java.util.Locale;

/** A CLDR plural category, used as the key of one plural form in a language file. */
public enum PluralCategory {
    ONE,
    FEW,
    MANY,
    OTHER;

    /** The YAML key of this form, such as {@code one} or {@code other}. */
    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }
}
