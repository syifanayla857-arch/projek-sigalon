package sigalon.view;

import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import sigalon.dao.PiutangDao;
import sigalon.model.Piutang;
import sigalon.util.Format;
import sigalon.util.Koneksi;
import sigalon.util.Validasi;

public class FrmPelunasan extends JFrame {
    private final PiutangDao dao = new PiutangDao();
    private final javax.swing.table.DefaultTableModel model =
            Ui.modelTabel("ID", "No. Transaksi", "Pelanggan", "Piutang", "Terbayar", "Sisa", "Status");
    private final JTable tabel = Ui.tabel(model);
    private final JTextField txtCari = new JTextField(14), txtBayar = new JTextField(10);
    private final JCheckBox chkBelum = new JCheckBox("Hanya belum lunas", true);
    private final JLabel status = new JLabel(" ");
    private int idDipilih = -1;

    public FrmPelunasan() {
        setTitle("Pelunasan Piutang - Gelora Mukti Water");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(0, 6));
        add(Ui.judul("Pelunasan Piutang", "Bayar sebagian atau lunas; piutang dan transaksi diperbarui bersamaan"), BorderLayout.NORTH);
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton bayar = new JButton("Bayar");
        atas.add(new JLabel("Cari:")); atas.add(txtCari); atas.add(chkBelum);
        atas.add(Box.createHorizontalStrut(12));
        atas.add(new JLabel("Jumlah bayar (Rp):")); atas.add(txtBayar); atas.add(bayar);
        JPanel isi = new JPanel(new BorderLayout(0, 6));
        isi.setBorder(BorderFactory.createEmptyBorder(6, 10, 4, 10));
        isi.add(atas, BorderLayout.NORTH);
        isi.add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);
        status.setBorder(BorderFactory.createEmptyBorder(2, 12, 6, 12));
        add(status, BorderLayout.SOUTH);
        Ui.kolomRupiah(tabel, 3, 4, 5);
        bayar.addActionListener(e -> bayar());
        chkBelum.addActionListener(e -> muat());
        txtCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { muat(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { muat(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { muat(); }
        });
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int v = tabel.getSelectedRow();
            if (e.getValueIsAdjusting() || v < 0) return;
            int r = tabel.convertRowIndexToModel(v);
            idDipilih = (Integer) model.getValueAt(r, 0);
            txtBayar.setText(String.valueOf(model.getValueAt(r, 5)));
        });
        muat();
        setSize(820, 480);
        setLocationRelativeTo(null);
    }

    private void bayar() {
        try {
            if (idDipilih < 0) throw new IllegalArgumentException("Pilih piutang pada tabel terlebih dahulu.");
            int jml = Validasi.bilanganPositif(txtBayar.getText(), "Jumlah bayar");
            dao.bayar(idDipilih, jml);
            status.setText("Pembayaran " + Format.rupiah(jml) + " tercatat.");
            idDipilih = -1;
            txtBayar.setText("");
            muat();
        } catch (IllegalArgumentException ex) {
            Ui.kesalahan(this, "Data belum benar", ex.getMessage());
        } catch (SQLException ex) {
            Ui.kesalahan(this, "Pembayaran dibatalkan (rollback)", Koneksi.pesan(ex));
        }
    }

    private void muat() {
        try {
            List<Piutang> data = dao.cari(txtCari.getText().trim(), chkBelum.isSelected());
            model.setRowCount(0);
            for (Piutang u : data) {
                model.addRow(new Object[]{u.getIdPiutang(), u.getNoTransaksi(), u.getNamaPelanggan(),
                        u.getJumlahPiutang(), u.getTerbayar(), u.getSisa(), u.getStatus()});
            }
        } catch (SQLException ex) {
            Ui.kesalahan(this, "Kesalahan basis data", Koneksi.pesan(ex));
        }
    }
}