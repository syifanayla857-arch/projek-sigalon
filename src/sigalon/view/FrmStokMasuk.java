package sigalon.view;

import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import sigalon.dao.StokMasukDao;
import sigalon.model.StokMasuk;
import sigalon.util.Koneksi;
import sigalon.util.Sesi;
import sigalon.util.Validasi;

public class FrmStokMasuk extends JFrame {
    private final StokMasukDao dao = new StokMasukDao();
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"Air", "Galon"});
    private final JTextField txtKet = new JTextField(26),
            txtJumlah = new JTextField(8), txtBiaya = new JTextField(10), txtCari = new JTextField(14);
    private final javax.swing.table.DefaultTableModel model =
            Ui.modelTabel("ID", "Tanggal", "Jenis", "Keterangan", "Jumlah", "Biaya");
    private final JTable tabel = Ui.tabel(model);
    private final JLabel status = new JLabel(" ");

    public FrmStokMasuk() {
        setTitle("Stok Masuk - Gelora Mukti Water");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(0, 6));
        add(Ui.judul("Stok Masuk", "Pencatatan pembelian air baku (liter) dan galon (buah)"), BorderLayout.NORTH);
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Data (tanda * wajib diisi)"));
        GridBagConstraints g = Ui.gbc();
        Ui.tambahBaris(p, g, 0, "Jenis *", cmbJenis);
        Ui.tambahBaris(p, g, 1, "Keterangan", txtKet);
        Ui.tambahBaris(p, g, 2, "Jumlah *", txtJumlah);
        Ui.tambahBaris(p, g, 3, "Biaya (Rp)", txtBiaya);
        JButton simpan = new JButton("Simpan");
        JPanel baris = new JPanel(new FlowLayout(FlowLayout.LEFT));
        baris.add(simpan); baris.add(new JLabel("Cari:")); baris.add(txtCari);
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(p, BorderLayout.NORTH); atas.add(baris, BorderLayout.SOUTH);
        JPanel isi = new JPanel(new BorderLayout(0, 6));
        isi.setBorder(BorderFactory.createEmptyBorder(6, 10, 4, 10));
        isi.add(atas, BorderLayout.NORTH);
        isi.add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);
        status.setBorder(BorderFactory.createEmptyBorder(2, 12, 6, 12));
        add(status, BorderLayout.SOUTH);
        Ui.kolomRupiah(tabel, 5);
        simpan.addActionListener(e -> simpan());
        txtCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { muat(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { muat(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { muat(); }
        });
        muat();
        setSize(820, 540);
        setLocationRelativeTo(null);
    }

    private void simpan() {
        try {
            StokMasuk s = new StokMasuk();
            s.setTanggal(LocalDate.now());
            s.setJenis((String) cmbJenis.getSelectedItem());
            s.setKeterangan(Validasi.panjangMaks(txtKet.getText().trim(), 120, "Keterangan"));
            s.setJumlah(Validasi.desimalPositif(txtJumlah.getText(), "Jumlah"));
            s.setBiaya(txtBiaya.getText().trim().isEmpty() ? java.math.BigDecimal.ZERO
                    : Validasi.desimalNol(txtBiaya.getText(), "Biaya"));
            s.setIdPengguna(Sesi.getPengguna().getIdPengguna());
            dao.tambah(s);
            status.setText("Stok masuk " + s.getJenis() + " tersimpan.");
            txtKet.setText(""); txtJumlah.setText(""); txtBiaya.setText("");
            muat();
        } catch (IllegalArgumentException ex) {
            Ui.kesalahan(this, "Data belum benar", ex.getMessage());
        } catch (SQLException ex) {
            Ui.kesalahan(this, "Gagal menyimpan", Koneksi.pesan(ex));
        }
    }

    private void muat() {
        try {
            List<StokMasuk> data = dao.cari(txtCari.getText().trim());
            model.setRowCount(0);
            for (StokMasuk s : data) {
                model.addRow(new Object[]{s.getIdStok(), s.getTanggal(), s.getJenis(), s.getKeterangan(),
                        s.getJumlah().stripTrailingZeros().toPlainString(), s.getBiaya().intValue()});
            }
        } catch (SQLException ex) {
            Ui.kesalahan(this, "Kesalahan basis data", Koneksi.pesan(ex));
        }
    }
}