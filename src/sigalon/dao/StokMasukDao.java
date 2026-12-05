package sigalon.dao;

import java.sql.*;
import java.util.*;
import sigalon.model.StokMasuk;
import sigalon.util.Koneksi;

public class StokMasukDao {

    public boolean tambah(StokMasuk s) throws SQLException {
        String sql = "INSERT INTO stok_masuk (tanggal, jenis, keterangan, jumlah, biaya, id_pengguna)"
                + " VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(s.getTanggal()));
            ps.setString(2, s.getJenis());
            ps.setString(3, s.getKeterangan());
            ps.setBigDecimal(4, s.getJumlah());
            ps.setBigDecimal(5, s.getBiaya());
            ps.setString(6, s.getIdPengguna());
            return ps.executeUpdate() == 1;
        }
    }

    public List<StokMasuk> cari(String kata) throws SQLException {
        String sql = "SELECT id_stok, tanggal, jenis, keterangan, jumlah, biaya, id_pengguna FROM stok_masuk"
                + " WHERE jenis LIKE ? OR keterangan LIKE ? ORDER BY tanggal DESC, id_stok DESC";
        String pola = "%" + kata + "%";
        List<StokMasuk> hasil = new ArrayList<>();
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pola); ps.setString(2, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StokMasuk s = new StokMasuk();
                    s.setIdStok(rs.getInt(1));
                    s.setTanggal(rs.getDate(2).toLocalDate());
                    s.setJenis(rs.getString(3));
                    s.setKeterangan(rs.getString(4));
                    s.setJumlah(rs.getBigDecimal(5));
                    s.setBiaya(rs.getBigDecimal(6));
                    s.setIdPengguna(rs.getString(7));
                    hasil.add(s);
                }
            }
        }
        return hasil;
    }
}