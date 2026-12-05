package sigalon.dao;

import java.sql.*;
import java.util.*;
import sigalon.model.Pesanan;
import sigalon.util.Koneksi;

public class PesananDao {

    public static final String[] STATUS = {"Baru", "Diproses", "Selesai", "Batal"};

    public void tambah(Pesanan p) throws SQLException {
        String sql = "INSERT INTO pesanan (id_pelanggan, jumlah, alamat_antar, catatan) VALUES (?, ?, ?, ?)";
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getIdPelanggan());
            ps.setInt(2, p.getJumlah());
            ps.setString(3, p.getAlamatAntar());
            ps.setString(4, p.getCatatan());
            ps.executeUpdate();
        }
    }

    /** Pesanan milik satu pelanggan (untuk pelanggan itu sendiri). */
    public List<Pesanan> daftarPelanggan(String idPelanggan) throws SQLException {
        String sql = "SELECT p.id_pesanan, p.tanggal, p.id_pelanggan, c.nama_pelanggan, p.jumlah,"
                + " p.alamat_antar, p.catatan, p.status FROM pesanan p"
                + " JOIN pelanggan c ON c.id_pelanggan = p.id_pelanggan"
                + " WHERE p.id_pelanggan = ? ORDER BY p.tanggal DESC, p.id_pesanan DESC";
        List<Pesanan> hasil = new ArrayList<>();
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, idPelanggan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(petakan(rs));
            }
        }
        return hasil;
    }

    /** Seluruh pesanan untuk Pemilik/Karyawan; status "Semua" berarti tanpa saringan. */
    public List<Pesanan> cari(String kata, String status) throws SQLException {
        boolean semua = status == null || "Semua".equals(status);
        String sql = "SELECT p.id_pesanan, p.tanggal, p.id_pelanggan, c.nama_pelanggan, p.jumlah,"
                + " p.alamat_antar, p.catatan, p.status FROM pesanan p"
                + " JOIN pelanggan c ON c.id_pelanggan = p.id_pelanggan"
                + " WHERE (c.nama_pelanggan LIKE ? OR p.alamat_antar LIKE ? OR p.catatan LIKE ?)"
                + (semua ? "" : " AND p.status = ?") + " ORDER BY p.tanggal DESC, p.id_pesanan DESC";
        String pola = "%" + kata + "%";
        List<Pesanan> hasil = new ArrayList<>();
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pola); ps.setString(2, pola); ps.setString(3, pola);
            if (!semua) ps.setString(4, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(petakan(rs));
            }
        }
        return hasil;
    }

    /** Pelanggan hanya boleh membatalkan pesanannya sendiri yang masih berstatus Baru. */
    public void batalkanSaya(int idPesanan, String idPelanggan) throws SQLException {
        String sql = "UPDATE pesanan SET status = 'Batal' WHERE id_pesanan = ? AND id_pelanggan = ? AND status = 'Baru'";
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPesanan);
            ps.setString(2, idPelanggan);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Pesanan hanya dapat dibatalkan saat berstatus Baru.", "45000");
            }
        }
    }

    /** Alur status oleh staf: Baru -> Diproses -> Selesai; Baru atau Diproses dapat dibatalkan. */
    public void ubahStatus(int idPesanan, String baru) throws SQLException {
        try (Connection con = Koneksi.buka()) {
            con.setAutoCommit(false);
            try {
                String lama;
                try (PreparedStatement ps = con.prepareStatement("SELECT status FROM pesanan WHERE id_pesanan = ? FOR UPDATE")) {
                    ps.setInt(1, idPesanan);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Pesanan tidak ditemukan.", "45000");
                        lama = rs.getString(1);
                    }
                }
                boolean boleh = ("Baru".equals(lama) && ("Diproses".equals(baru) || "Batal".equals(baru)))
                        || ("Diproses".equals(lama) && ("Selesai".equals(baru) || "Batal".equals(baru)));
                if (!boleh) {
                    throw new SQLException("Status " + lama + " tidak dapat diubah menjadi " + baru + ".", "45000");
                }
                try (PreparedStatement ps = con.prepareStatement("UPDATE pesanan SET status = ? WHERE id_pesanan = ?")) {
                    ps.setString(1, baru);
                    ps.setInt(2, idPesanan);
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    private Pesanan petakan(ResultSet rs) throws SQLException {
        Pesanan p = new Pesanan();
        p.setIdPesanan(rs.getInt(1));
        p.setTanggal(rs.getTimestamp(2).toLocalDateTime());
        p.setIdPelanggan(rs.getString(3));
        p.setNamaPelanggan(rs.getString(4));
        p.setJumlah(rs.getInt(5));
        p.setAlamatAntar(rs.getString(6));
        p.setCatatan(rs.getString(7));
        p.setStatus(rs.getString(8));
        return p;
    }
}