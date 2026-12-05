package sigalon.dao;

import java.sql.*;
import java.util.*;
import sigalon.model.Pengguna;
import sigalon.util.Keamanan;
import sigalon.util.Koneksi;

public class PenggunaDao {

    public static final Map<String, String> URUTAN = new LinkedHashMap<>();
    static {
        URUTAN.put("ID", "id_pengguna");
        URUTAN.put("Nama A-Z", "nama_pengguna");
        URUTAN.put("Username", "username");
        URUTAN.put("Peran", "peran, nama_pengguna");
    }

    /** Mengembalikan pengguna aktif bila username dan hash kata sandi cocok; null bila salah. */
    public Pengguna login(String username, String kataSandi) throws SQLException {
        String sql = "SELECT id_pengguna, nama_pengguna, username, kata_sandi, peran, aktif"
                + " FROM pengguna WHERE username = ? AND kata_sandi = ? AND aktif = 1";
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, Keamanan.hash(kataSandi));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    public String idBerikutnya() throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(id_pengguna, 2) AS UNSIGNED)), 0) + 1 FROM pengguna";
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return String.format("U%03d", rs.getInt(1));
        }
    }

    public boolean tambah(Pengguna p) throws SQLException {
        String sql = "INSERT INTO pengguna (id_pengguna, username, kata_sandi, nama_pengguna, peran, aktif)"
                + " VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Koneksi.buka()) {
            try (PreparedStatement cek = con.prepareStatement("SELECT 1 FROM pelanggan WHERE username = ?")) {
                cek.setString(1, p.getUsername());
                try (ResultSet rs = cek.executeQuery()) {
                    if (rs.next()) throw new SQLException("Username sudah dipakai oleh akun pelanggan.", "45000");
                }
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getIdPengguna());
            ps.setString(2, p.getUsername());
            ps.setString(3, Keamanan.hash(p.getKataSandi()));
            ps.setString(4, p.getNamaPengguna());
            ps.setString(5, p.getPeran());
            ps.setBoolean(6, p.isAktif());
            return ps.executeUpdate() == 1;
            }
        }
    }

    /** Kata sandi baru opsional: bila null/kosong, kata sandi lama dipertahankan. */
    public boolean ubah(Pengguna p, String sandiBaru) throws SQLException {
        boolean gantiSandi = sandiBaru != null && !sandiBaru.isEmpty();
        String sql = "UPDATE pengguna SET nama_pengguna = ?, username = ?, peran = ?, aktif = ?"
                + (gantiSandi ? ", kata_sandi = ?" : "") + " WHERE id_pengguna = ?";
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            int i = 1;
            ps.setString(i++, p.getNamaPengguna());
            ps.setString(i++, p.getUsername());
            ps.setString(i++, p.getPeran());
            ps.setBoolean(i++, p.isAktif());
            if (gantiSandi) ps.setString(i++, Keamanan.hash(sandiBaru));
            ps.setString(i, p.getIdPengguna());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean hapus(String id) throws SQLException {
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement("DELETE FROM pengguna WHERE id_pengguna = ?")) {
            ps.setString(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    public List<Pengguna> cari(String kata, String urutan) throws SQLException {
        String kolom = URUTAN.getOrDefault(urutan, "id_pengguna");
        String sql = "SELECT id_pengguna, nama_pengguna, username, kata_sandi, peran, aktif FROM pengguna"
                + " WHERE id_pengguna LIKE ? OR nama_pengguna LIKE ? OR username LIKE ? ORDER BY " + kolom;
        String pola = "%" + kata + "%";
        List<Pengguna> hasil = new ArrayList<>();
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pola); ps.setString(2, pola); ps.setString(3, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(petakan(rs));
            }
        }
        return hasil;
    }

    private Pengguna petakan(ResultSet rs) throws SQLException {
        return new Pengguna(rs.getString(1), rs.getString(2), rs.getString(3),
                rs.getString(4), rs.getString(5), rs.getBoolean(6));
    }
}