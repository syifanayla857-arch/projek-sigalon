package sigalon.view;

import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import sigalon.dao.PelangganDao;
import sigalon.dao.ProdukDao;
import sigalon.dao.TransaksiDao;
import sigalon.model.*;
import sigalon.util.Format;
import sigalon.util.Koneksi;
import sigalon.util.Sesi;
import sigalon.util.Validasi;

/** Modul transaksi penjualan: master-detail, disimpan dalam satu transaksi (commit/rollback). */
public class FrmTransaksi extends JFrame {
    private final TransaksiDao dao = new TransaksiDao();
    private final ProdukDao produkDao = new ProdukDao();
    private final PelangganDao pelangganDao = new PelangganDao();
    private final Transaksi trx = new Transaksi();

    private final JTextField txtNo = new JTextField(16), txtJumlah = new JTextField(5), txtDibayar = new JTextField(10);
    private final JComboBox<Pelanggan> cmbPelanggan = new JComboBox<>();
    private final JComboBox<Produk> cmbProduk = new JComboBox<>();
    private final JComboBox<String> cmbMetode = new JComboBox<>(new String[]{"Tunai", "Transfer"});
    private final JLabel lblTotal = new JLabel("Total: Rp 0"), status = new JLabel(" ");
    private final DefaultTableModel modelDetail = Ui.modelTabel("ID", "Produk", "Jumlah", "Harga", "Subtotal");
    private final JTable tblDetail = Ui.tabel(modelDetail);
    private final DefaultTableModel modelRiwayat = Ui.modelTabel("No. Transaksi", "Tanggal", "Pelanggan", "Total", "Dibayar", "Status");
    private final JTable tblRiwayat = Ui.tabel(modelRiwayat);
    private final JTextField txtCari = new JTextField(14);

    public FrmTransaksi() {
        setTitle("Transaksi Penjualan - Gelora Mukti Water");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(0, 6));
        add(Ui.judul("Transaksi Penjualan", "Simpan = commit; bila gagal (mis. stok kurang) otomatis rollback"), BorderLayout.NORTH);

        JPanel atas = new JPanel(new GridBagLayout());
        atas.setBorder(BorderFactory.createTitledBorder("Transaksi baru"));
        GridBagConstraints g = Ui.gbc();
        txtNo.setEditable(false);
        Ui.tambahBaris(atas, g, 0, "No. Transaksi", txtNo);
        Ui.tambahBaris(atas, g, 1, "Pelanggan *", cmbPelanggan);
        JPanel tambah = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        tambah.add(cmbProduk); tambah.add(new JLabel("Jumlah")); tambah.add(txtJumlah);
        JButton btnTambah = new JButton("Tambah item"), btnHapusItem = new JButton("Hapus item");
        tambah.add(btnTambah); tambah.add(btnHapusItem);
        Ui.tambahBaris(atas, g, 2, "Item *", tambah);
        JPanel bayar = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        bayar.add(cmbMetode); bayar.add(new JLabel("Dibayar (Rp)")); bayar.add(txtDibayar);
        Ui.tambahBaris(atas, g, 3, "Pembayaran *", bayar);

        JPanel tengah = new JPanel(new BorderLayout(0, 4));
        tengah.add(new JScrollPane(tblDetail), BorderLayout.CENTER);
        JPanel bawahDetail = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 15f));
        JButton btnSimpan = new JButton("Simpan transaksi"), btnBatal = new JButton("Kosongkan");
        bawahDetail.add(lblTotal); bawahDetail.add(btnBatal); bawahDetail.add(btnSimpan);
        tengah.add(bawahDetail, BorderLayout.SOUTH);
        tengah.setPreferredSize(new Dimension(800, 200));

        JPanel riwayat = new JPanel(new BorderLayout(0, 4));
        riwayat.setBorder(BorderFactory.createTitledBorder("Riwayat transaksi"));
        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cari.add(new JLabel("Cari:")); cari.add(txtCari);
        riwayat.add(cari, BorderLayout.NORTH);
        riwayat.add(new JScrollPane(tblRiwayat), BorderLayout.CENTER);

        JPanel isi = new JPanel(new BorderLayout(0, 6));
        isi.setBorder(BorderFactory.createEmptyBorder(6, 10, 4, 10));
        JPanel blokAtas = new JPanel(new BorderLayout());
        blokAtas.add(atas, BorderLayout.NORTH);
        blokAtas.add(tengah, BorderLayout.CENTER);
        isi.add(blokAtas, BorderLayout.NORTH);
        isi.add(riwayat, BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);
        status.setBorder(BorderFactory.createEmptyBorder(2, 12, 6, 12));
        add(status, BorderLayout.SOUTH);

        Ui.kolomRupiah(tblDetail, 3, 4);
        Ui.kolomRupiah(tblRiwayat, 3, 4);
        btnTambah.addActionListener(e -> tambahItem());
        btnHapusItem.addActionListener(e -> hapusItem());
        btnSimpan.addActionListener(e -> simpan());
        btnBatal.addActionListener(e -> kosongkan());
        txtCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { muatRiwayat(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { muatRiwayat(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { muatRiwayat(); }
        });
        muatPilihan();
        kosongkan();
        muatRiwayat();
        setSize(880, 720);
        setLocationRelativeTo(null);
    }

    private void muatPilihan() {
        try {
            cmbPelanggan.removeAllItems();
            for (Pelanggan p : pelangganDao.semua()) cmbPelanggan.addItem(p);
            cmbProduk.removeAllItems();
            for (Produk p : produkDao.cari("", "Nama A-Z")) cmbProduk.addItem(p);
        } catch (SQLException ex) {
            Ui.kesalahan(this, "Kesalahan basis data", Koneksi.pesan(ex));
        }
    }

    private void kosongkan() {
        trx.getDetail().clear();
        modelDetail.setRowCount(0);
        txtJumlah.setText("1"); txtDibayar.setText("");
        try { txtNo.setText(dao.noBerikutnya(LocalDate.now())); } catch (SQLException ex) { txtNo.setText(""); }
        segarkanTotal();
    }

    private void tambahItem() {
        try {
            Produk p = (Produk) cmbProduk.getSelectedItem();
            if (p == null) throw new IllegalArgumentException("Pilih produk terlebih dahulu.");
            int jml = Validasi.bilanganPositif(txtJumlah.getText(), "Jumlah");
            for (DetailTransaksi d : trx.getDetail()) {
                if (d.getIdProduk().equals(p.getIdProduk())) {
                    d.setJumlah(d.getJumlah() + jml);
                    isiTabelDetail();
                    return;
                }
            }
            trx.getDetail().add(new DetailTransaksi(p.getIdProduk(), p.getNamaProduk(), jml, p.getHarga()));
            isiTabelDetail();
        } catch (IllegalArgumentException ex) {
            Ui.kesalahan(this, "Data belum benar", ex.getMessage());
        }
    }

    private void hapusItem() {
        int r = tblDetail.getSelectedRow();
        if (r < 0) { Ui.kesalahan(this, "Pilih item", "Pilih baris item yang akan dihapus."); return; }
        trx.getDetail().remove(tblDetail.convertRowIndexToModel(r));
        isiTabelDetail();
    }

    private void isiTabelDetail() {
        modelDetail.setRowCount(0);
        for (DetailTransaksi d : trx.getDetail()) {
            modelDetail.addRow(new Object[]{d.getIdProduk(), d.getNamaProduk(), d.getJumlah(),
                    d.getHargaSatuan(), d.getSubtotal()});
        }
        segarkanTotal();
    }

    private void segarkanTotal() { lblTotal.setText("Total: " + Format.rupiah(trx.hitungTotal())); }

    private void simpan() {
        try {
            if (Sesi.getPengguna() == null) throw new IllegalStateException("Belum masuk.");
            Pelanggan pel = (Pelanggan) cmbPelanggan.getSelectedItem();
            if (pel == null) throw new IllegalArgumentException("Pilih pelanggan.");
            if (trx.getDetail().isEmpty()) throw new IllegalArgumentException("Tambahkan minimal satu item.");
            int total = trx.hitungTotal();
            int dibayar = Validasi.bilanganNol(txtDibayar.getText(), "Dibayar");
            if (dibayar > total) throw new IllegalArgumentException("Pembayaran melebihi total.");
            if (dibayar < total && PelangganDao.ID_UMUM.equals(pel.getIdPelanggan())) {
                throw new IllegalArgumentException("Utang hanya untuk pelanggan terdaftar, bukan Pelanggan Umum.");
            }
            trx.setNoTransaksi(dao.noBerikutnya(LocalDate.now()));
            trx.setTanggal(LocalDate.now());
            trx.setIdPelanggan(pel.getIdPelanggan());
            trx.setIdPengguna(Sesi.getPengguna().getIdPengguna());
            trx.setTotal(total);
            trx.setDibayar(dibayar);
            trx.setStatusBayar(dibayar < total ? "Utang" : "Lunas");
            trx.setMetode((String) cmbMetode.getSelectedItem());
            dao.simpan(trx);
            setStatusTeks("Transaksi " + trx.getNoTransaksi() + " tersimpan (" + trx.getStatusBayar() + ").");
            muatPilihan();          // stok berubah
            kosongkan();
            muatRiwayat();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            Ui.kesalahan(this, "Data belum benar", ex.getMessage());
        } catch (SQLException ex) {
            Ui.kesalahan(this, "Transaksi dibatalkan (rollback)", Koneksi.pesan(ex));
            muatPilihan();
        }
    }

    private void setStatusTeks(String s) { status.setText(s); }

    private void muatRiwayat() {
        try {
            List<Transaksi> data = dao.cari(txtCari.getText().trim());
            modelRiwayat.setRowCount(0);
            for (Transaksi t : data) {
                modelRiwayat.addRow(new Object[]{t.getNoTransaksi(), t.getTanggal(), t.getNamaPelanggan(),
                        t.getTotal(), t.getDibayar(), t.getStatusBayar()});
            }
        } catch (SQLException ex) {
            Ui.kesalahan(this, "Kesalahan basis data", Koneksi.pesan(ex));
        }
    }
}