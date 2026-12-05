package sigalon.view;

import java.sql.SQLException;
import java.util.*;
import javax.swing.*;
import sigalon.dao.PelangganDao;
import sigalon.model.Pelanggan;
import sigalon.util.Koneksi;
import sigalon.util.Sesi;
import sigalon.util.Validasi;

public class FrmPelanggan extends FrmMaster {
    private final PelangganDao dao = new PelangganDao();
    private final JTextField txtId = new JTextField(10), txtNama = new JTextField(24),
            txtAlamat = new JTextField(30), txtHp = new JTextField(16);
    private boolean baru = true;

    public FrmPelanggan() { susun(); }

    @Override protected String judulForm() { return "Data Pelanggan"; }
    @Override protected String subJudul() { return "Kelola data pelanggan"; }
    @Override protected String[] kolom() { return new String[]{"ID", "Nama", "Alamat", "No. HP", "Akun"}; }
    @Override protected Collection<String> daftarUrutan() { return PelangganDao.URUTAN.keySet(); }

    @Override protected JPanel buatIsian() {
        JPanel p = new JPanel(new java.awt.GridBagLayout());
        java.awt.GridBagConstraints g = Ui.gbc();
        txtId.setEditable(false);
        Ui.tambahBaris(p, g, 0, "ID", txtId);
        Ui.tambahBaris(p, g, 1, "Nama *", txtNama);
        Ui.tambahBaris(p, g, 2, "Alamat", txtAlamat);
        Ui.tambahBaris(p, g, 3, "No. HP", txtHp);
        return p;
    }

    @Override protected void muatTabel() {
        try {
            List<Pelanggan> data = dao.cari(txtCari.getText().trim(), urutanDipilih());
            mulaiMuat();
            for (Pelanggan p : data) {
                model.addRow(new Object[]{p.getIdPelanggan(), p.getNama(), p.getAlamat(), p.getNoHp(),
                        p.isPunyaAkun() ? "Ya" : "-"});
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
        txtNama.setText(""); txtAlamat.setText(""); txtHp.setText("");
        baru = true;
        btnHapus.setEnabled(false);
        tabel.clearSelection();
        txtNama.requestFocus();
    }

    @Override protected void isiDariBaris(int r) {
        txtId.setText(String.valueOf(model.getValueAt(r, 0)));
        txtNama.setText(String.valueOf(model.getValueAt(r, 1)));
        Object a = model.getValueAt(r, 2), h = model.getValueAt(r, 3);
        txtAlamat.setText(a == null ? "" : a.toString());
        txtHp.setText(h == null ? "" : h.toString());
        baru = false;
        btnHapus.setEnabled(Sesi.isPemilik());
    }

    @Override protected void aksiSimpan() {
        try {
            Pelanggan p = new Pelanggan();
            p.setIdPelanggan(txtId.getText());
            p.setNama(Validasi.panjangMaks(Validasi.wajib(txtNama.getText(), "Nama"), 60, "Nama"));
            p.setAlamat(Validasi.panjangMaks(txtAlamat.getText().trim(), 120, "Alamat"));
            p.setNoHp(Validasi.noHp(txtHp.getText()));
            if (baru) dao.tambah(p); else dao.ubah(p);
            setStatus("Data pelanggan " + p.getNama() + " tersimpan.");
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
        if (!konfirmasi("Hapus pelanggan " + txtNama.getText() + "?", "Konfirmasi hapus")) return;
        try {
            dao.hapus(txtId.getText());
            setStatus("Pelanggan dihapus.");
            muatTabel();
            kosongkan();
        } catch (SQLException ex) {
            Ui.kesalahan(this, "Gagal menghapus", Koneksi.pesan(ex));
        }
    }
}