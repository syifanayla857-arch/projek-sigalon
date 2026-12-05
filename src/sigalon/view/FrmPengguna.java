package sigalon.view;

import java.sql.SQLException;
import java.util.*;
import javax.swing.*;
import sigalon.dao.PenggunaDao;
import sigalon.model.Pengguna;
import sigalon.util.Koneksi;
import sigalon.util.Sesi;
import sigalon.util.Validasi;

public class FrmPengguna extends FrmMaster {
    private final PenggunaDao dao = new PenggunaDao();
    private final JTextField txtId = new JTextField(10), txtNama = new JTextField(24), txtUser = new JTextField(16);
    private final JPasswordField txtSandi = new JPasswordField(16);
    private final JComboBox<String> cmbPeran = new JComboBox<>(new String[]{"Karyawan", "Pemilik"});
    private final JCheckBox chkAktif = new JCheckBox("Aktif", true);
    private boolean baru = true;

    public FrmPengguna() {
        if (!Sesi.isPemilik()) throw new IllegalStateException("Hanya Pemilik.");
        susun();
    }

    @Override protected String judulForm() { return "Data Pengguna"; }
    @Override protected String subJudul() { return "Akun Pemilik dan Karyawan (kata sandi disimpan sebagai hash SHA-256)"; }
    @Override protected String[] kolom() { return new String[]{"ID", "Nama", "Username", "Peran", "Aktif"}; }
    @Override protected Collection<String> daftarUrutan() { return PenggunaDao.URUTAN.keySet(); }

    @Override protected JPanel buatIsian() {
        JPanel p = new JPanel(new java.awt.GridBagLayout());
        java.awt.GridBagConstraints g = Ui.gbc();
        txtId.setEditable(false);
        Ui.tambahBaris(p, g, 0, "ID", txtId);
        Ui.tambahBaris(p, g, 1, "Nama *", txtNama);
        Ui.tambahBaris(p, g, 2, "Username *", txtUser);
        Ui.tambahBaris(p, g, 3, "Kata sandi *", txtSandi);
        Ui.tambahBaris(p, g, 4, "Peran *", cmbPeran);
        Ui.tambahBaris(p, g, 5, "Status", chkAktif);
        return p;
    }

    @Override protected void muatTabel() {
        try {
            List<Pengguna> data = dao.cari(txtCari.getText().trim(), urutanDipilih());
            mulaiMuat();
            for (Pengguna p : data) {
                model.addRow(new Object[]{p.getIdPengguna(), p.getNamaPengguna(), p.getUsername(),
                        p.getPeran(), p.isAktif() ? "Ya" : "Tidak"});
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
        txtNama.setText(""); txtUser.setText(""); txtSandi.setText("");
        cmbPeran.setSelectedIndex(0); chkAktif.setSelected(true);
        baru = true;
        btnHapus.setEnabled(false);
        tabel.clearSelection();
    }

    @Override protected void isiDariBaris(int r) {
        txtId.setText(String.valueOf(model.getValueAt(r, 0)));
        txtNama.setText(String.valueOf(model.getValueAt(r, 1)));
        txtUser.setText(String.valueOf(model.getValueAt(r, 2)));
        cmbPeran.setSelectedItem(model.getValueAt(r, 3));
        chkAktif.setSelected("Ya".equals(model.getValueAt(r, 4)));
        txtSandi.setText("");                       // kosong = kata sandi lama dipertahankan
        baru = false;
        btnHapus.setEnabled(true);
    }

    @Override protected void aksiSimpan() {
        if (!Sesi.isPemilik()) { Ui.kesalahan(this, "Akses ditolak", "Hanya Pemilik."); return; }
        try {
            Pengguna p = new Pengguna();
            p.setIdPengguna(txtId.getText());
            p.setNamaPengguna(Validasi.panjangMaks(Validasi.wajib(txtNama.getText(), "Nama"), 60, "Nama"));
            p.setUsername(Validasi.panjangMaks(Validasi.wajib(txtUser.getText(), "Username"), 30, "Username"));
            p.setPeran((String) cmbPeran.getSelectedItem());
            p.setAktif(chkAktif.isSelected());
            String sandi = new String(txtSandi.getPassword());
            if (baru) {
                if (sandi.length() < 6) throw new IllegalArgumentException("Kata sandi minimal 6 karakter.");
                p.setKataSandi(sandi);
                dao.tambah(p);
            } else {
                if (!sandi.isEmpty() && sandi.length() < 6) {
                    throw new IllegalArgumentException("Kata sandi minimal 6 karakter.");
                }
                if (p.getIdPengguna().equals(Sesi.getPengguna().getIdPengguna())
                        && (!p.isAktif() || !p.isPemilik())) {
                    throw new IllegalArgumentException("Akun yang sedang dipakai tidak boleh dinonaktifkan atau diturunkan perannya.");
                }
                dao.ubah(p, sandi);
            }
            setStatus("Pengguna " + p.getUsername() + " tersimpan.");
            muatTabel();
            kosongkan();
        } catch (IllegalArgumentException ex) {
            Ui.kesalahan(this, "Data belum benar", ex.getMessage());
        } catch (SQLException ex) {
            Ui.kesalahan(this, "Gagal menyimpan", Koneksi.pesan(ex));
        }
    }

    @Override protected void aksiHapus() {
        if (txtId.getText().equals(Sesi.getPengguna().getIdPengguna())) {
            Ui.kesalahan(this, "Tidak bisa", "Akun yang sedang dipakai tidak boleh dihapus.");
            return;
        }
        if (!konfirmasi("Hapus pengguna " + txtUser.getText() + "?", "Konfirmasi hapus")) return;
        try {
            dao.hapus(txtId.getText());
            setStatus("Pengguna dihapus.");
            muatTabel();
            kosongkan();
        } catch (SQLException ex) {
            Ui.kesalahan(this, "Gagal menghapus", Koneksi.pesan(ex));
        }
    }
}