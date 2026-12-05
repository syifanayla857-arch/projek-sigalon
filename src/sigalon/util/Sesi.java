package sigalon.util;

import sigalon.model.Pelanggan;
import sigalon.model.Pengguna;

/** Menyimpan akun yang sedang masuk: pengguna (Pemilik/Karyawan) atau pelanggan. */
public class Sesi {
    private static Pengguna pengguna;
    private static Pelanggan pelanggan;

    public static void mulai(Pengguna p) { pengguna = p; pelanggan = null; }
    public static void mulaiPelanggan(Pelanggan p) { pelanggan = p; pengguna = null; }
    public static Pengguna getPengguna() { return pengguna; }
    public static Pelanggan getPelanggan() { return pelanggan; }
    public static void akhiri() { pengguna = null; pelanggan = null; }
    public static boolean isPemilik() { return pengguna != null && pengguna.isPemilik(); }
    public static boolean isPelanggan() { return pelanggan != null; }

    /** Nama untuk ditampilkan pada judul form. */
    public static String namaTampil() {
        if (pengguna != null) return pengguna.getNamaPengguna();
        return pelanggan != null ? pelanggan.getNama() : "-";
    }

    /** Peran untuk ditampilkan: Pemilik disebut juga Admin. */
    public static String peranTampil() {
        if (pengguna != null) return pengguna.isPemilik() ? "Pemilik / Admin" : "Karyawan";
        return pelanggan != null ? "Pelanggan" : "-";
    }
}