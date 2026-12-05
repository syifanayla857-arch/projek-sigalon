package sigalon.util;

/** Aturan validasi masukan; melempar IllegalArgumentException berisi pesan untuk pengguna. */
import java.math.BigDecimal;

public class Validasi {

    public static String wajib(String nilai, String namaBidang) {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalArgumentException(namaBidang + " wajib diisi.");
        }
        return nilai.trim();
    }

    public static int bilanganPositif(String nilai, String namaBidang) {
        String t = wajib(nilai, namaBidang);
        try {
            int n = Integer.parseInt(t);
            if (n <= 0) {
                throw new IllegalArgumentException(namaBidang + " harus lebih dari 0.");
            }
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaBidang + " harus berupa angka bulat.");
        }
    }

    public static int bilanganNol(String nilai, String namaBidang) {
        String t = wajib(nilai, namaBidang);
        try {
            int n = Integer.parseInt(t);
            if (n < 0) {
                throw new IllegalArgumentException(namaBidang + " tidak boleh negatif.");
            }
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaBidang + " harus berupa angka bulat.");
        }
    }

    /** Nomor HP: 8-15 digit (boleh diawali +), atau tanda hubung bila tidak ada. */
    public static String noHp(String nilai) {
        String t = (nilai == null) ? "" : nilai.trim();
        if (t.isEmpty() || t.equals("-")) {
            return "-";
        }
        if (!t.matches("\\+?\\d{8,15}")) {
            throw new IllegalArgumentException("Nomor HP harus 8-15 digit angka.");
        }
        return t;
    }

    public static String panjangMaks(String nilai, int maks, String namaBidang) {
        if (nilai != null && nilai.length() > maks) {
            throw new IllegalArgumentException(namaBidang + " maksimal " + maks + " karakter.");
        }
        return nilai;
    }

    /** Bilangan desimal (titik atau koma) yang harus lebih dari 0. */
    public static BigDecimal desimalPositif(String nilai, String namaBidang) {
        BigDecimal b = desimal(nilai, namaBidang);
        if (b.signum() <= 0) {
            throw new IllegalArgumentException(namaBidang + " harus lebih dari 0.");
        }
        return b;
    }

    /** Bilangan desimal yang tidak boleh negatif. */
    public static BigDecimal desimalNol(String nilai, String namaBidang) {
        BigDecimal b = desimal(nilai, namaBidang);
        if (b.signum() < 0) {
            throw new IllegalArgumentException(namaBidang + " tidak boleh negatif.");
        }
        return b;
    }

    private static BigDecimal desimal(String nilai, String namaBidang) {
        String t = wajib(nilai, namaBidang).replace(',', '.');
        try {
            return new BigDecimal(t);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaBidang + " harus berupa angka.");
        }
    }
}