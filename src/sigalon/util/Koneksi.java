package sigalon.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Membuka koneksi ke MySQL. Pengaturan dibaca dari db.properties (bukan ditulis di kode). */
public class Koneksi {

    private static final Properties CFG = new Properties();
    private static String galatMuat = null;

    static {
        String lokasi = System.getProperty("db.config", "db.properties");
        try (FileInputStream in = new FileInputStream(lokasi)) {
            CFG.load(in);
        } catch (IOException e) {
            galatMuat = "Berkas konfigurasi '" + lokasi + "' tidak ditemukan. "
                    + "Salin db.properties.contoh menjadi db.properties lalu sesuaikan.";
        }
    }

    public static Connection buka() throws SQLException {
        if (galatMuat != null) {
            throw new SQLException(galatMuat, "45000");
        }
        return DriverManager.getConnection(
                CFG.getProperty("db.url"),
                CFG.getProperty("db.user"),
                CFG.getProperty("db.password"));
    }

    /** Mengubah SQLException menjadi pesan yang aman dan jelas bagi pengguna. */
    public static String pesan(SQLException ex) {
        if ("45000".equals(ex.getSQLState())) {
            return ex.getMessage();                       // aturan aplikasi (mis. stok kurang)
        }
        switch (ex.getErrorCode()) {
            case 1451: return "Data tidak dapat dihapus karena masih dipakai di tabel lain.";
            case 1452: return "Data acuan (pelanggan/produk/pengguna) tidak ditemukan.";
            case 1062: return "Data dengan kunci/username yang sama sudah ada.";
            case 1045: return "Pengguna atau kata sandi basis data salah. Periksa db.properties.";
            case 1049: return "Basis data belum dibuat. Impor sigalon_SQL.sql dan sigalon_tambahan_tahap2.sql.";
            default:
                String sk = ex.getSQLState();
                if (sk != null && sk.startsWith("08")) {
                    return "Tidak dapat terhubung ke server MySQL. Pastikan MySQL sudah menyala.";
                }
                return "Terjadi kesalahan pada basis data (kode " + ex.getErrorCode() + ").";
        }
    }
}