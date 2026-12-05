package sigalon.dao;

import java.sql.*;
import java.util.*;
import sigalon.model.Pelanggan;
import sigalon.util.Keamanan;
import sigalon.util.Koneksi;

public class PelangganDao {

    /** Pelanggan Umum dipakai sebagai pelanggan bawaan transaksi; tidak boleh dihapus. */
    public static final String ID_UMUM = "PL000";

    public static final Map<String, String> URUTAN = new LinkedHashMap<>();
    static {
        URUTAN.put("ID", "id_pelanggan");
        URUTAN.put("Nama A-Z", "nama_pelanggan");
        URUTAN.put("Alamat", "alamat, nama_pelanggan");
    }

    public String idBerikutnya() throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(id_pelanggan, 3) AS UNSIGNED)), 0) + 1 FROM pelanggan";
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return String.format("PL%03d", rs.getInt(1));
        }
    }


    /** Login pelanggan: username dan hash kata sandi harus cocok; null bila salah. */
    public Pelanggan login(String username, String kataSandi) throws SQLException {
        String sql = "SELECT id_pelanggan, nama_pelanggan, alamat, no_hp FROM pelanggan"
                + " WHERE username = ? AND kata_sandi = ?";
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, Keamanan.hash(kataSandi));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Pelanggan p = new Pelanggan(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), true);
                p.setUsername(username);
                return p;
            }
        }
    }

    /** Pendaftaran mandiri pelanggan baru. Username tidak boleh sama dengan akun pengguna maupun pelanggan lain. */
    public Pelanggan daftar(String nama, String alamat, String noHp, String username, String kataSandi) throws SQLException {
        try (Connection con = Koneksi.buka()) {
            try (PreparedStatement cek = con.prepareStatement("SELECT 1 FROM pengguna WHERE username = ?")) {
                cek.setString(1, username);
                try (ResultSet rs = cek.executeQuery()) {
                    if (rs.next()) throw new SQLException("Username sudah dipakai. Pilih username lain.", "45000");
                }
            }
            try (PreparedStatement cek = con.prepareStatement("SELECT 1 FROM pelanggan WHERE username = ?")) {
                cek.setString(1, username);
                try (ResultSet rs = cek.executeQuery()) {
                    if (rs.next()) throw new SQLException("Username sudah dipakai. Pilih username lain.", "45000");
                }
            }
            String id = idBerikutnya();
            String sql = "INSERT INTO pelanggan (id_pelanggan, nama_pelanggan, alamat, no_hp, username, kata_sandi)"
                    + " VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, id);
                ps.setString(2, nama);
                ps.setString(3, alamat);
                ps.setString(4, noHp);
                ps.setString(5, username);
                ps.setString(6, Keamanan.hash(kataSandi));
                ps.executeUpdate();
            }
            Pelanggan p = new Pelanggan(id, nama, alamat, noHp, true);
            p.setUsername(username);
            return p;
        }
    }

    public boolean tambah(Pelanggan p) throws SQLException {
        String sql = "INSERT INTO pelanggan (id_pelanggan, nama_pelanggan, alamat, no_hp) VALUES (?, ?, ?, ?)";
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getIdPelanggan());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getAlamat());
            ps.setString(4, p.getNoHp());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean ubah(Pelanggan p) throws SQLException {
        String sql = "UPDATE pelanggan SET nama_pelanggan = ?, alamat = ?, no_hp = ? WHERE id_pelanggan = ?";   // WHERE wajib
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getAlamat());
            ps.setString(3, p.getNoHp());
            ps.setString(4, p.getIdPelanggan());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean hapus(String id) throws SQLException {
        if (ID_UMUM.equals(id)) {
            throw new SQLException("Pelanggan Umum dipakai sebagai pelanggan bawaan dan tidak boleh dihapus.", "45000");
        }
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement("DELETE FROM pelanggan WHERE id_pelanggan = ?")) {
            ps.setString(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    public List<Pelanggan> semua() throws SQLException {
        return cari("", "ID");
    }

    public List<Pelanggan> cari(String kata, String urutan) throws SQLException {
        String kolom = URUTAN.getOrDefault(urutan, "id_pelanggan");
        String sql = "SELECT id_pelanggan, nama_pelanggan, alamat, no_hp, (username IS NOT NULL) FROM pelanggan"
                + " WHERE id_pelanggan LIKE ? OR nama_pelanggan LIKE ? OR alamat LIKE ? OR no_hp LIKE ?"
                + " ORDER BY " + kolom;
        String pola = "%" + kata + "%";
        List<Pelanggan> hasil = new ArrayList<>();
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) ps.setString(i, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Pelanggan(rs.getString(1), rs.getString(2), rs.getString(3),
                            rs.getString(4), rs.getBoolean(5)));
                }
            }
        }
        return hasil;
    }
}