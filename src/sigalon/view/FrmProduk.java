package sigalon.view;

import java.sql.SQLException;
import java.util.*;
import javax.swing.*;
import sigalon.dao.ProdukDao;
import sigalon.model.Produk;
import sigalon.util.Format;
import sigalon.util.Koneksi;
import sigalon.util.Sesi;
import sigalon.util.Validasi;

public class FrmProduk extends FrmMaster {
    private final ProdukDao dao = new ProdukDao();
    private final JTextField txtId = new JTextField(10), txtNama = new JTextField(24),
            txtHarga = new JTextField(12), txtStok = new JTextField(8);
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"Layanan", "Barang"});
    private boolean baru = true;

    public FrmProduk() { susun(); }

    @Override protected String judulForm() { return "Data Produk"; }
    @Override protected String subJudul() { return "Layanan isi ulang dan barang (galon, tutup, dll.)"; }
    @Override protected String[] kolom() { return new String[]{"ID", "Nama", "Jenis", "Harga", "Stok"}; }
    @Override protected Collection<String> daftarUrutan() { return ProdukDao.URUTAN.keySet(); }
    @Override protected void kolomUang(JTable t) { Ui.kolomRupiah(t, 3); }

    @Override protected JPanel buatIsian() {
        JPanel p = new JPanel(new java.awt.GridBagLayout());
        java.awt.GridBagConstraints g = Ui.gbc();
        txtId.setEditable(false);
        Ui.tambahBaris(p, g, 0, "ID", txtId);
        Ui.tambahBaris(p, g, 1, "Nama *", txtNama);
        Ui.tambahBaris(p, g, 2, "Jenis *", cmbJenis);
        Ui.tambahBaris(p, g, 3, "Harga (Rp) *", txtHarga);
        Ui.tambahBaris(p, g, 4, "Stok (Barang)", txtStok);
        cmbJenis.addActionListener(e -> txtStok.setEnabled("Barang".equals(cmbJenis.getSelectedItem())));
        return p;
    }

    @Override protected void muatTabel() {
        try {
            List<Produk> data = dao.cari(txtCari.getText().trim(), urutanDipilih());
            mulaiMuat();
            for (Produk p : data) {
                model.addRow(new Object[]{p.getIdProduk(), p.getNamaProduk(), p.getJenis(), p.getHarga(),
                        p.getStok() == null ? "-" : p.getStok()});
            }
            selesaiMuat();
            setStatus(data.size() + " data ditampilkan");
        } catch (SQLException ex) {
            selesaiMuat();
            Ui.kesalahan(this, "Kesalahan basis data", Koneksi.pesan(ex));
        }
    }

    @Override protected void kosongkan() {
        try { txtId.setText(dao.idBerikutnya()); } catch (SQLException ex) { txtId.setText(""); }
        txtNama.setText(""); txtHarga.setText(""); txtStok.setText("0");
        cmbJenis.setSelectedIndex(0);
        baru = true;
        btnHapus.setEnabled(false);
        tabel.clearSelection();
    }

    @Override protected void isiDariBaris(int r) {
        txtId.setText(String.valueOf(model.getValueAt(r, 0)));
        txtNama.setText(String.valueOf(model.getValueAt(r, 1)));
        cmbJenis.setSelectedItem(model.getValueAt(r, 2));
        txtHarga.setText(String.valueOf(model.getValueAt(r, 3)));
        Object s = model.getValueAt(r, 4);
        txtStok.setText("-".equals(String.valueOf(s)) ? "" : String.valueOf(s));
        baru = false;
        btnHapus.setEnabled(Sesi.isPemilik());
    }

    @Override protected void aksiSimpan() {
        try {
            Produk p = new Produk();
            p.setIdProduk(txtId.getText());
            p.setNamaProduk(Validasi.panjangMaks(Validasi.wajib(txtNama.getText(), "Nama"), 60, "Nama"));
            p.setJenis((String) cmbJenis.getSelectedItem());
            p.setHarga(Validasi.bilanganPositif(txtHarga.getText(), "Harga"));
            p.setStok(p.isBarang() ? Validasi.bilanganNol(txtStok.getText(), "Stok") : null);
            if (baru) dao.tambah(p); else dao.ubah(p);
            setStatus("Produk " + p.getNamaProduk() + " (" + Format.rupiah(p.getHarga()) + ") tersimpan.");
            muatTabel();
            kosongkan();
        } catch (IllegalArgumentException ex) {
            Ui.kesalahan(this, "Data belum benar", ex.getMessage());
        } catch (SQLException ex) {
            Ui.kesalahan(this, "Gagal menyimpan", Koneksi.pesan(ex));
        }
    }

    @Override protected void aksiHapus() {
        if (!Sesi.isPemilik()) { Ui.kesalahan(this, "Akses ditolak", "Hanya Pemilik yang boleh menghapus."); return; }
        if (!konfirmasi("Hapus produk " + txtNama.getText() + "?", "Konfirmasi hapus")) return;
        try {
            dao.hapus(txtId.getText());
            setStatus("Produk dihapus.");
            muatTabel();
            kosongkan();
        } catch (SQLException ex) {
            Ui.kesalahan(this, "Gagal menghapus", Koneksi.pesan(ex));
        }
    }
}