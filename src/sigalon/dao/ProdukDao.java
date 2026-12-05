package sigalon.dao;

import java.sql.*;
import java.util.*;
import sigalon.model.Produk;
import sigalon.util.Koneksi;

public class ProdukDao {

    public static final Map<String, String> URUTAN = new LinkedHashMap<>();
    static {
        URUTAN.put("ID", "id_produk");
        URUTAN.put("Nama A-Z", "nama_produk");
        URUTAN.put("Harga termurah", "harga, nama_produk");
        URUTAN.put("Stok terbanyak", "stok DESC, nama_produk");
    }

    public String idBerikutnya() throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(id_produk, 2) AS UNSIGNED)), 0) + 1 FROM produk";
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return String.format("P%03d", rs.getInt(1));
        }
    }

    public boolean tambah(Produk p) throws SQLException {
        String sql = "INSERT INTO produk (id_produk, nama_produk, jenis, harga, stok) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getIdProduk());
            ps.setString(2, p.getNamaProduk());
            ps.setString(3, p.getJenis());
            ps.setInt(4, p.getHarga());
            isiStok(ps, 5, p);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean ubah(Produk p) throws SQLException {
        String sql = "UPDATE produk SET nama_produk = ?, jenis = ?, harga = ?, stok = ? WHERE id_produk = ?";
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNamaProduk());
            ps.setString(2, p.getJenis());
            ps.setInt(3, p.getHarga());
            isiStok(ps, 4, p);
            ps.setString(5, p.getIdProduk());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean hapus(String id) throws SQLException {
        try (Connection con = Koneksi.buka();
             PreparedStatement ps = con.prepareStatement("DELETE FROM produk WHERE id_produk = ?")) {
            ps.setString(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    public List<Produk> cari(String kata, String urutan) throws SQLException {
        String kolom = URUTAN.getOrDefault(urutan, "id_produk");
        String sql = "SELECT id_produk, nama_produk, jenis, harga, stok FROM produk"
                + " WHERE id_produk LIKE ? OR nama_produk LIKE ? OR jenis LIKE ? ORDER BY " + kolom;
        String pola = "%" + kata + "%";
        List<Produk> hasil = new ArrayList<>();
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pola); ps.setString(2, pola); ps.setString(3, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(petakan(rs));
            }
        }
        return hasil;
    }

    public Produk cariId(String id) throws SQLException {
        String sql = "SELECT id_produk, nama_produk, jenis, harga, stok FROM produk WHERE id_produk = ?";
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    private void isiStok(PreparedStatement ps, int idx, Produk p) throws SQLException {
        if (p.isBarang() && p.getStok() != null) ps.setInt(idx, p.getStok());
        else ps.setNull(idx, Types.INTEGER);          // layanan tidak memakai stok
    }

    private Produk petakan(ResultSet rs) throws SQLException {
        int stok = rs.getInt(5);
        Integer s = rs.wasNull() ? null : stok;
        return new Produk(rs.getString(1), rs.getString(2), rs.getString(3), rs.getInt(4), s);
    }
}