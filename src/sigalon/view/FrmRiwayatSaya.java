package sigalon.view;

import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import sigalon.dao.PiutangDao;
import sigalon.dao.TransaksiDao;
import sigalon.model.Pelanggan;
import sigalon.model.Transaksi;
import sigalon.util.Format;
import sigalon.util.Koneksi;
import sigalon.util.Sesi;

/** Pelanggan melihat riwayat nota dan sisa utangnya sendiri (hanya baca). */
public class FrmRiwayatSaya extends JFrame {

    public FrmRiwayatSaya() {
        Pelanggan saya = Sesi.getPelanggan();
        if (saya == null) throw new IllegalStateException("Hanya untuk pelanggan.");
        setTitle("Riwayat Saya - Gelora Mukti Water");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(0, 6));
        add(Ui.judul("Riwayat dan Utang Saya", "Hanya menampilkan transaksi atas nama " + saya.getNama()), BorderLayout.NORTH);
        DefaultTableModel model = Ui.modelTabel("No. Transaksi", "Tanggal", "Total", "Dibayar", "Status", "Metode");
        JTable tabel = Ui.tabel(model);
        Ui.kolomRupiah(tabel, 2, 3);
        JLabel lblUtang = new JLabel(" ");
        lblUtang.setFont(lblUtang.getFont().deriveFont(Font.BOLD, 15f));
        lblUtang.setBorder(BorderFactory.createEmptyBorder(6, 12, 8, 12));
        try {
            List<Transaksi> data = new TransaksiDao().riwayatPelanggan(saya.getIdPelanggan());
            for (Transaksi t : data) {
                model.addRow(new Object[]{t.getNoTransaksi(), t.getTanggal(), t.getTotal(), t.getDibayar(),
                        t.getStatusBayar(), t.getMetode()});
            }
            lblUtang.setText("Sisa utang Anda: " + Format.rupiah(new PiutangDao().totalSisa(saya.getIdPelanggan())));
        } catch (SQLException ex) {
            Ui.kesalahan(this, "Kesalahan basis data", Koneksi.pesan(ex));
        }
        JPanel isi = new JPanel(new BorderLayout());
        isi.setBorder(BorderFactory.createEmptyBorder(8, 10, 0, 10));
        isi.add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);
        add(lblUtang, BorderLayout.SOUTH);
        setSize(760, 420);
        setLocationRelativeTo(null);
    }
}