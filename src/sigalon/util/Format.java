package sigalon.util;

import java.text.NumberFormat;
import java.util.Locale;

public class Format {
    private static final NumberFormat RUPIAH = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"));

    public static String rupiah(long nilai) {
        return "Rp" + RUPIAH.format(nilai);
    }
}