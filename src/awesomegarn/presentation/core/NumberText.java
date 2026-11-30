package awesomegarn.presentation.core;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Dansk talformatering (komma som decimaltegn, punktum som tusindtalsseparator). */
public final class NumberText {

    private NumberText() { }

    /** Fx 4,5 eller 100 (højst to decimaler, ingen tusindtalsseparator). Bruges i formularer og søgning. */
    public static String plain(double value) {
        return format(value, "0.##");
    }

    /** Fx 18.250 eller 1.175,5. Bruges til visning af vægt. */
    public static String grouped(double value) {
        return format(value, "#,##0.##");
    }

    private static String format(double value, String pattern) {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.forLanguageTag("da-DK"));
        return new DecimalFormat(pattern, symbols).format(value);
    }
}
