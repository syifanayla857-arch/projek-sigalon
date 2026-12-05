package sigalon.dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import sigalon.model.DetailTransaksi;
import sigalon.model.Transaksi;
import sigalon.util.Koneksi;

public class TransaksiDao {

    public String noBerikutnya(LocalDate tgl) throws SQLException {
        String awal = "TR-" + tgl.toString().replace("-", "") + "-";
        String sql = "SELECT COUNT(*) + 1 FROM transaksi WHERE no_transaksi LIKE ?";
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, awal + "%");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return String.format("%s%03d", awal, rs.getInt(1));
            }
        }
    }

    /**
     * Menyimpan transaksi master-detail dalam SATU transaksi basis data.
     * Bila satu langkah gagal (mis. stok kurang), seluruh perubahan dibatalkan (rollback).
     */
    public void simpan(Transaksi t) throws SQLException {
        String sqlMaster = "INSERT INTO transaksi (no_transaksi, tanggal, id_pelanggan, id_pengguna,"
                + " total, dibayar, status_bayar, metode) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO detail_transaksi (no_transaksi, id_produk, jumlah, harga_satuan, subtotal)"
                + " VALUES (?, ?, ?, ?, ?)";
        String sqlStok = "UPDATE produk SET stok = stok - ? WHERE id_produk = ? AND stok IS NOT NULL AND stok >= ?";
        String sqlCek = "SELECT stok FROM produk WHERE id_produk = ?";
        String sqlUtang = "INSERT INTO piutang (no_transaksi, jumlah_piutang) VALUES (?, ?)";

        try (Connection con = Koneksi.buka()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(sqlMaster)) {
                    ps.setString(1, t.getNoTransaksi());
                    ps.setDate(2, java.sql.Date.valueOf(t.getTanggal()));
                    ps.setString(3, t.getIdPelanggan());
                    ps.setString(4, t.getIdPengguna());
                    ps.setInt(5, t.getTotal());
                    ps.setInt(6, t.getDibayar());
                    ps.setString(7, t.getStatusBayar());
                    ps.setString(8, t.getMetode());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(sqlDetail)) {
                    for (DetailTransaksi d : t.getDetail()) {
                        ps.setString(1, t.getNoTransaksi());
                        ps.setString(2, d.getIdProduk());
                        ps.setInt(3, d.getJumlah());
                        ps.setInt(4, d.getHargaSatuan());
                        ps.setInt(5, d.getSubtotal());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                try (PreparedStatement psStok = con.prepareStatement(sqlStok);
                     PreparedStatement psCek = con.prepareStatement(sqlCek)) {
                    for (DetailTransaksi d : t.getDetail()) {
                        psStok.setInt(1, d.getJumlah());
                        psStok.setString(2, d.getIdProduk());
                        psStok.setInt(3, d.getJumlah());
                        if (psStok.executeUpdate() == 0) {
                            psCek.setString(1, d.getIdProduk());
                            try (ResultSet rs = psCek.executeQuery()) {
                                boolean memakaiStok = rs.next() && rs.getObject(1) != null;
                                if (memakaiStok) {
                                    throw new SQLException("Stok " + d.getNamaProduk()
                                            + " tidak mencukupi untuk " + d.getJumlah() + " item.", "45000");
                                }
                            }
                        }
                    }
                }
                if ("Utang".equals(t.getStatusBayar())) {
                    try (PreparedStatement ps = con.prepareStatement(sqlUtang)) {
                        ps.setString(1, t.getNoTransaksi());
                        ps.setInt(2, t.getTotal() - t.getDibayar());
                        ps.executeUpdate();
                    }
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

    public List<Transaksi> cari(String kata) throws SQLException {
        String sql = "SELECT t.no_transaksi, t.tanggal, t.id_pelanggan, p.nama_pelanggan, t.id_pengguna,"
                + " t.total, t.dibayar, t.status_bayar, t.metode FROM transaksi t"
                + " JOIN pelanggan p ON p.id_pelanggan = t.id_pelanggan"
                + " WHERE t.no_transaksi LIKE ? OR p.nama_pelanggan LIKE ? OR t.status_bayar LIKE ?"
                + " ORDER BY t.tanggal DESC, t.no_transaksi DESC";
        String pola = "%" + kata + "%";
        List<Transaksi> hasil = new ArrayList<>();
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pola); ps.setString(2, pola); ps.setString(3, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transaksi t = new Transaksi();
                    t.setNoTransaksi(rs.getString(1));
                    t.setTanggal(rs.getDate(2).toLocalDate());
                    t.setIdPelanggan(rs.getString(3));
                    t.setNamaPelanggan(rs.getString(4));
                    t.setIdPengguna(rs.getString(5));
                    t.setTotal(rs.getInt(6));
                    t.setDibayar(rs.getInt(7));
                    t.setStatusBayar(rs.getString(8));
                    t.setMetode(rs.getString(9));
                    hasil.add(t);
                }
            }
        }
        return hasil;
    }

    /** Riwayat nota milik satu pelanggan (untuk pelanggan itu sendiri). */
    public List<Transaksi> riwayatPelanggan(String idPelanggan) throws SQLException {
        String sql = "SELECT t.no_transaksi, t.tanggal, t.id_pelanggan, p.nama_pelanggan, t.id_pengguna,"
                + " t.total, t.dibayar, t.status_bayar, t.metode FROM transaksi t"
                + " JOIN pelanggan p ON p.id_pelanggan = t.id_pelanggan"
                + " WHERE t.id_pelanggan = ? ORDER BY t.tanggal DESC, t.no_transaksi DESC";
        List<Transaksi> hasil = new ArrayList<>();
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, idPelanggan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transaksi t = new Transaksi();
                    t.setNoTransaksi(rs.getString(1));
                    t.setTanggal(rs.getDate(2).toLocalDate());
                    t.setIdPelanggan(rs.getString(3));
                    t.setNamaPelanggan(rs.getString(4));
                    t.setIdPengguna(rs.getString(5));
                    t.setTotal(rs.getInt(6));
                    t.setDibayar(rs.getInt(7));
                    t.setStatusBayar(rs.getString(8));
                    t.setMetode(rs.getString(9));
                    hasil.add(t);
                }
            }
        }
        return hasil;
    }
}