package sigalon.view;

import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import sigalon.dao.PesananDao;
import sigalon.model.Pelanggan;
import sigalon.model.Pesanan;
import sigalon.util.Koneksi;
import sigalon.util.Sesi;
import sigalon.util.Validasi;

/** Pelanggan membuat pesanan antar galon dan melihat/membatalkan pesanannya sendiri. */
public class FrmPesananSaya extends JFrame {
    private final PesananDao dao = new PesananDao();
    private final Pelanggan saya = Sesi.getPelanggan();
    private final JTextField txtJumlah = new JTextField("1", 6), txtAlamat = new JTextField(30), txtCatatan = new JTextField(30);
    private final DefaultTableModel model = Ui.modelTabel("ID", "Tanggal", "Jumlah", "Alamat antar", "Catatan", "Status");
    private final JTable tabel = Ui.tabel(model);
    private final JLabel status = new JLabel(" ");

    public FrmPesananSaya() {
        if (saya == null) throw new IllegalStateException("Hanya untuk pelanggan.");
        setTitle("Pesan Galon - Gelora Mukti Water");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(0, 6));
        add(Ui.judul("Pesan Galon", "Pesanan diantar sesuai alamat; status diperbarui oleh pemilik atau karyawan"), BorderLayout.NORTH);
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Pesanan baru (tanda * wajib diisi)"));
        GridBagConstraints g = Ui.gbc();
        txtAlamat.setText(saya.getAlamat() == null ? "" : saya.getAlamat());
        Ui.tambahBaris(p, g, 0, "Jumlah galon *", txtJumlah);
        Ui.tambahBaris(p, g, 1, "Alamat antar *", txtAlamat);
        Ui.tambahBaris(p, g, 2, "Catatan", txtCatatan);
        JButton kirim = new JButton("Kirim pesanan"), batal = new JButton("Batalkan pesanan terpilih");
        JPanel baris = new JPanel(new FlowLayout(FlowLayout.LEFT));
        baris.add(kirim); baris.add(batal);
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(p, BorderLayout.NORTH); atas.add(baris, BorderLayout.SOUTH);
        JPanel isi = new JPanel(new BorderLayout(0, 6));
        isi.setBorder(BorderFactory.createEmptyBorder(6, 10, 4, 10));
        isi.add(atas, BorderLayout.NORTH);
        isi.add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);
        status.setBorder(BorderFactory.createEmptyBorder(2, 12, 6, 12));
        add(status, BorderLayout.SOUTH);
        kirim.addActionListener(e -> kirim());
        batal.addActionListener(e -> batalkan());
        muat();
        setSize(820, 520);
        setLocationRelativeTo(null);
    }

    private void kirim() {
        try {
            Pesanan ps = new Pesanan();
            ps.setIdPelanggan(saya.getIdPelanggan());
            int jml = Validasi.bilanganPositif(txtJumlah.getText(), "Jumlah galon");
            if (jml > 50) throw new IllegalArgumentException("Jumlah galon maksimal 50 per pesanan.");
            ps.setJumlah(jml);
            ps.setAlamatAntar(Validasi.panjangMaks(Validasi.wajib(txtAlamat.getText(), "Alamat antar"), 150, "Alamat antar"));
            ps.setCatatan(Validasi.panjangMaks(txtCatatan.getText().trim(), 150, "Catatan"));
            dao.tambah(ps);
            status.setText("Pesanan " + jml + " galon terkirim.");
            txtJumlah.setText("1"); txtCatatan.setText("");
            muat();
        } catch (IllegalArgumentException ex) {
            Ui.kesalahan(this, "Data belum benar", ex.getMessage());
        } catch (SQLException ex) {
            Ui.kesalahan(this, "Gagal mengirim", Koneksi.pesan(ex));
        }
    }

    private void batalkan() {
        int v = tabel.getSelectedRow();
        if (v < 0) { Ui.kesalahan(this, "Pilih pesanan", "Pilih baris pesanan yang akan dibatalkan."); return; }
        int id = (Integer) model.getValueAt(tabel.convertRowIndexToModel(v), 0);
        try {
            dao.batalkanSaya(id, saya.getIdPelanggan());
            status.setText("Pesanan " + id + " dibatalkan.");
            muat();
        } catch (SQLException ex) {
            Ui.kesalahan(this, "Tidak dapat membatalkan", Koneksi.pesan(ex));
        }
    }

    private void muat() {
        try {
            List<Pesanan> data = dao.daftarPelanggan(saya.getIdPelanggan());
            model.setRowCount(0);
            DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            for (Pesanan p : data) {
                model.addRow(new Object[]{p.getIdPesanan(), p.getTanggal().format(f), p.getJumlah(),
                        p.getAlamatAntar(), p.getCatatan(), p.getStatus()});
            }
        } catch (SQLException ex) {
            Ui.kesalahan(this, "Kesalahan basis data", Koneksi.pesan(ex));
        }
    }
}