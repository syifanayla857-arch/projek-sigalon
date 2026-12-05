package sigalon.view;

import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import sigalon.dao.PelangganDao;
import sigalon.util.Koneksi;
import sigalon.util.Validasi;

/** Pendaftaran akun pelanggan baru. */
public class FrmDaftar extends JDialog {
    private final JTextField txtNama = new JTextField(22), txtAlamat = new JTextField(28),
            txtHp = new JTextField(16), txtUser = new JTextField(16);
    private final JPasswordField txtSandi = new JPasswordField(16), txtUlang = new JPasswordField(16);
    private final PelangganDao dao = new PelangganDao();
    private final FrmLogin induk;

    public FrmDaftar(FrmLogin induk) {
        super(induk, "Daftar Pelanggan Baru", true);
        this.induk = induk;
        setLayout(new BorderLayout());
        add(Ui.judul("Daftar Pelanggan Baru", "Buat akun untuk memesan galon dan melihat riwayat"), BorderLayout.NORTH);
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(10, 14, 4, 14));
        GridBagConstraints g = Ui.gbc();
        Ui.tambahBaris(p, g, 0, "Nama *", txtNama);
        Ui.tambahBaris(p, g, 1, "Alamat", txtAlamat);
        Ui.tambahBaris(p, g, 2, "No. HP", txtHp);
        Ui.tambahBaris(p, g, 3, "Username *", txtUser);
        Ui.tambahBaris(p, g, 4, "Kata sandi *", txtSandi);
        Ui.tambahBaris(p, g, 5, "Ulangi kata sandi *", txtUlang);
        JButton simpan = new JButton("Daftar"), batal = new JButton("Batal");
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(batal); bawah.add(simpan);
        add(p, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
        simpan.addActionListener(e -> daftar());
        batal.addActionListener(e -> dispose());
        pack();
        setLocationRelativeTo(induk);
    }

    private void daftar() {
        try {
            String nama = Validasi.panjangMaks(Validasi.wajib(txtNama.getText(), "Nama"), 60, "Nama");
            String alamat = Validasi.panjangMaks(txtAlamat.getText().trim(), 120, "Alamat");
            String hp = Validasi.noHp(txtHp.getText());
            String user = Validasi.panjangMaks(Validasi.wajib(txtUser.getText(), "Username"), 30, "Username");
            if (user.length() < 3) {
                throw new IllegalArgumentException("Username minimal 3 karakter (maksimal 30), bebas diisi.");
            }
            String sandi = new String(txtSandi.getPassword());
            if (sandi.length() < 6) throw new IllegalArgumentException("Kata sandi minimal 6 karakter.");
            if (!sandi.equals(new String(txtUlang.getPassword()))) {
                throw new IllegalArgumentException("Pengulangan kata sandi tidak sama.");
            }
            dao.daftar(nama, alamat, hp, user, sandi);
            Ui.informasi(this, "Pendaftaran berhasil", "Akun dibuat. Silakan masuk dengan username " + user + ".");
            induk.isiUsername(user);
            dispose();
        } catch (IllegalArgumentException ex) {
            Ui.kesalahan(this, "Data belum benar", ex.getMessage());
        } catch (SQLException ex) {
            Ui.kesalahan(this, "Gagal mendaftar", Koneksi.pesan(ex));
        }
    }
}