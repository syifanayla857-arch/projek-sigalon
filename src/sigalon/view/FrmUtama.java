package sigalon.view;

import java.awt.*;
import javax.swing.*;
import sigalon.util.Sesi;

public class FrmUtama extends JFrame {

    public FrmUtama() {
        setTitle("Menu Utama - Gelora Mukti Water");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(Ui.judul("Menu Utama", "Masuk sebagai " + Sesi.namaTampil()
                + " (" + Sesi.peranTampil() + ")"), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 2, 10, 10));
        grid.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        JButton pel = tombol(grid, "Data Pelanggan");
        JButton prd = tombol(grid, "Data Produk");
        JButton pgn = tombol(grid, "Data Pengguna");
        JButton trx = tombol(grid, "Transaksi Penjualan");
        JButton stk = tombol(grid, "Stok Masuk");
        JButton plu = tombol(grid, "Pelunasan Piutang");
        JButton psn = tombol(grid, "Kelola Pesanan");
        pel.addActionListener(e -> new FrmPelanggan().setVisible(true));
        prd.addActionListener(e -> {
            if (!Sesi.isPemilik()) { Ui.kesalahan(this, "Akses ditolak", "Hanya Pemilik yang boleh."); return; }
            new FrmProduk().setVisible(true);
        });
        pgn.addActionListener(e -> {
            if (!Sesi.isPemilik()) { Ui.kesalahan(this, "Akses ditolak", "Hanya Pemilik yang boleh."); return; }
            new FrmPengguna().setVisible(true);
        });
        trx.addActionListener(e -> new FrmTransaksi().setVisible(true));
        stk.addActionListener(e -> new FrmStokMasuk().setVisible(true));
        plu.addActionListener(e -> new FrmPelunasan().setVisible(true));
        psn.addActionListener(e -> new FrmPesanan().setVisible(true));
        if (!Sesi.isPemilik()) {                   // Karyawan: Data Produk dan Data Pengguna disembunyikan
            grid.remove(prd);
            grid.remove(pgn);
        }

        JButton keluar = new JButton("Keluar (ganti pengguna)");
        keluar.addActionListener(e -> { Sesi.akhiri(); new FrmLogin().setVisible(true); dispose(); });
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(keluar);
        add(grid, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
        setSize(520, 390);
        setLocationRelativeTo(null);
    }

    private JButton tombol(JPanel p, String teks) {
        JButton b = new JButton(teks);
        b.setPreferredSize(new Dimension(200, 50));
        p.add(b);
        return b;
    }
}