package sigalon.view;

import java.awt.*;
import javax.swing.*;
import sigalon.util.Sesi;

/** Menu untuk peran Pelanggan: memesan galon dan melihat riwayat sendiri. */
public class FrmMenuPelanggan extends JFrame {

    public FrmMenuPelanggan() {
        setTitle("Menu Pelanggan - Gelora Mukti Water");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(Ui.judul("Menu Pelanggan", "Masuk sebagai " + Sesi.namaTampil() + " (" + Sesi.peranTampil() + ")"),
                BorderLayout.NORTH);
        JPanel grid = new JPanel(new GridLayout(0, 2, 10, 10));
        grid.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        JButton psn = new JButton("Pesan Galon"), rwy = new JButton("Riwayat dan Utang Saya");
        psn.setPreferredSize(new Dimension(200, 60));
        grid.add(psn); grid.add(rwy);
        psn.addActionListener(e -> new FrmPesananSaya().setVisible(true));
        rwy.addActionListener(e -> new FrmRiwayatSaya().setVisible(true));
        JButton keluar = new JButton("Keluar");
        keluar.addActionListener(e -> { Sesi.akhiri(); new FrmLogin().setVisible(true); dispose(); });
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(keluar);
        add(grid, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
        setSize(520, 230);
        setLocationRelativeTo(null);
    }
}