package sigalon.view;

import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import sigalon.dao.PelangganDao;
import sigalon.dao.PenggunaDao;
import sigalon.model.Pelanggan;
import sigalon.model.Pengguna;
import sigalon.util.Koneksi;
import sigalon.util.Sesi;
import sigalon.util.Validasi;

/** Login untuk Pemilik, Karyawan, dan Pelanggan. Pelanggan baru mendaftar dulu lewat tombol Daftar. */
public class FrmLogin extends JFrame {
    private final JTextField txtUser = new JTextField(16);
    private final JPasswordField txtSandi = new JPasswordField(16);
    private final PenggunaDao dao = new PenggunaDao();
    private final PelangganDao pelangganDao = new PelangganDao();
    private int gagal = 0;

    public FrmLogin() {
        setTitle("Masuk - Gelora Mukti Water");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(Ui.judul("SIGALON", "Sistem Informasi Gelora Mukti Water"), BorderLayout.NORTH);
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(14, 14, 6, 14));
        GridBagConstraints g = Ui.gbc();
        Ui.tambahBaris(p, g, 0, "Username", txtUser);
        Ui.tambahBaris(p, g, 1, "Kata sandi", txtSandi);
        JButton masuk = new JButton("Masuk");
        JButton daftar = new JButton("Daftar (pelanggan baru)");
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(daftar);
        bawah.add(masuk);
        add(p, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
        masuk.addActionListener(e -> proses());
        daftar.addActionListener(e -> new FrmDaftar(this).setVisible(true));
        getRootPane().setDefaultButton(masuk);
        pack();
        setLocationRelativeTo(null);
    }

    private void proses() {
        try {
            String u = Validasi.wajib(txtUser.getText(), "Username");
            String s = Validasi.wajib(new String(txtSandi.getPassword()), "Kata sandi");
            Pengguna p = dao.login(u, s);
            if (p != null) {                       // Pemilik atau Karyawan
                Sesi.mulai(p);
                new FrmUtama().setVisible(true);
                dispose();
                return;
            }
            Pelanggan c = pelangganDao.login(u, s);
            if (c != null) {                       // Pelanggan
                Sesi.mulaiPelanggan(c);
                new FrmMenuPelanggan().setVisible(true);
                dispose();
                return;
            }
            gagal++;
            txtSandi.setText("");
            Ui.kesalahan(this, "Gagal masuk", "Username atau kata sandi salah, atau akun tidak aktif."
                    + (gagal >= 3 ? "\nPercobaan gagal: " + gagal + " kali." : ""));
        } catch (IllegalArgumentException ex) {
            Ui.kesalahan(this, "Data belum lengkap", ex.getMessage());
        } catch (SQLException ex) {
            Ui.kesalahan(this, "Kesalahan basis data", Koneksi.pesan(ex));
        }
    }

    /** Dipakai FrmDaftar agar username terisi otomatis setelah pendaftaran. */
    void isiUsername(String u) { txtUser.setText(u); txtSandi.requestFocus(); }
}