package sigalon.dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import sigalon.model.Piutang;
import sigalon.util.Koneksi;

public class PiutangDao {

    public List<Piutang> cari(String kata, boolean hanyaBelumLunas) throws SQLException {
        String sql = "SELECT u.id_piutang, u.no_transaksi, p.nama_pelanggan, u.jumlah_piutang, u.terbayar, u.status"
                + " FROM piutang u JOIN transaksi t ON t.no_transaksi = u.no_transaksi"
                + " JOIN pelanggan p ON p.id_pelanggan = t.id_pelanggan"
                + " WHERE (u.no_transaksi LIKE ? OR p.nama_pelanggan LIKE ?)"
                + (hanyaBelumLunas ? " AND u.status = 'Belum Lunas'" : "") + " ORDER BY u.status DESC, u.id_piutang";
        String pola = "%" + kata + "%";
        List<Piutang> hasil = new ArrayList<>();
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pola); ps.setString(2, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Piutang u = new Piutang();
                    u.setIdPiutang(rs.getInt(1));
                    u.setNoTransaksi(rs.getString(2));
                    u.setNamaPelanggan(rs.getString(3));
                    u.setJumlahPiutang(rs.getInt(4));
                    u.setTerbayar(rs.getInt(5));
                    u.setStatus(rs.getString(6));
                    hasil.add(u);
                }
            }
        }
        return hasil;
    }

    /** Pelunasan: menambah terbayar dan memperbarui transaksi dalam satu transaksi basis data. */
    public void bayar(int idPiutang, int jumlah) throws SQLException {
        String sqlAmbil = "SELECT no_transaksi, jumlah_piutang, terbayar, status FROM piutang"
                + " WHERE id_piutang = ? FOR UPDATE";
        String sqlPiutang = "UPDATE piutang SET terbayar = ?, status = ?, tanggal_lunas = ? WHERE id_piutang = ?";
        String sqlTrx = "UPDATE transaksi SET dibayar = dibayar + ?, status_bayar = ? WHERE no_transaksi = ?";
        try (Connection con = Koneksi.buka()) {
            con.setAutoCommit(false);
            try {
                String noTrx; int jumlahPiutang, terbayar;
                try (PreparedStatement ps = con.prepareStatement(sqlAmbil)) {
                    ps.setInt(1, idPiutang);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Data piutang tidak ditemukan.", "45000");
                        if ("Lunas".equals(rs.getString(4))) throw new SQLException("Piutang ini sudah lunas.", "45000");
                        noTrx = rs.getString(1);
                        jumlahPiutang = rs.getInt(2);
                        terbayar = rs.getInt(3);
                    }
                }
                int sisa = jumlahPiutang - terbayar;
                if (jumlah > sisa) {
                    throw new SQLException("Pembayaran melebihi sisa piutang (" + sisa + ").", "45000");
                }
                boolean lunas = jumlah == sisa;
                try (PreparedStatement ps = con.prepareStatement(sqlPiutang)) {
                    ps.setInt(1, terbayar + jumlah);
                    ps.setString(2, lunas ? "Lunas" : "Belum Lunas");
                    if (lunas) ps.setDate(3, java.sql.Date.valueOf(LocalDate.now()));
                    else ps.setNull(3, Types.DATE);
                    ps.setInt(4, idPiutang);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(sqlTrx)) {
                    ps.setInt(1, jumlah);
                    ps.setString(2, lunas ? "Lunas" : "Utang");
                    ps.setString(3, noTrx);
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

    /** Total sisa utang yang belum lunas milik satu pelanggan. */
    public int totalSisa(String idPelanggan) throws SQLException {
        String sql = "SELECT COALESCE(SUM(u.jumlah_piutang - u.terbayar), 0) FROM piutang u"
                + " JOIN transaksi t ON t.no_transaksi = u.no_transaksi"
                + " WHERE t.id_pelanggan = ? AND u.status = 'Belum Lunas'";
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, idPelanggan);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}