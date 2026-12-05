package sigalon.view;

import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import sigalon.dao.PesananDao;
import sigalon.model.Pesanan;
import sigalon.util.Koneksi;

/** Pemilik/Karyawan mengelola pesanan pelanggan: Baru -> Diproses -> Selesai, atau Batal. */
public class FrmPesanan extends JFrame {
    private final PesananDao dao = new PesananDao();
    private final DefaultTableModel model = Ui.modelTabel("ID", "Tanggal", "Pelanggan", "Jumlah", "Alamat antar", "Catatan", "Status");
    private final JTable tabel = Ui.tabel(model);
    private final JTextField txtCari = new JTextField(14);
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Semua", "Baru", "Diproses", "Selesai", "Batal"});
    private final JLabel status = new JLabel(" ");

    public FrmPesanan() {
        setTitle("Kelola Pesanan - Gelora Mukti Water");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(0, 6));
        add(Ui.judul("Kelola Pesanan", "Pesanan dari pelanggan: proses, selesaikan, atau batalkan"), BorderLayout.NORTH);
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton proses = new JButton("Proses"), selesai = new JButton("Selesai"), batal = new JButton("Batalkan");
        atas.add(proses); atas.add(selesai); atas.add(batal);
        atas.add(Box.createHorizontalStrut(14));
        atas.add(new JLabel("Cari:")); atas.add(txtCari);
        atas.add(new JLabel("Status:")); atas.add(cmbStatus);
        JPanel isi = new JPanel(new BorderLayout(0, 6));
        isi.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 10));
        isi.add(atas, BorderLayout.NORTH);
        isi.add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);
        status.setBorder(BorderFactory.createEmptyBorder(2, 12, 6, 12));
        add(status, BorderLayout.SOUTH);
        proses.addActionListener(e -> ubah("Diproses"));
        selesai.addActionListener(e -> ubah("Selesai"));
        batal.addActionListener(e -> ubah("Batal"));
        cmbStatus.addActionListener(e -> muat());
        txtCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { muat(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { muat(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { muat(); }
        });
        muat();
        setSize(900, 500);
        setLocationRelativeTo(null);
    }

    private void ubah(String baru) {
        int v = tabel.getSelectedRow();
        if (v < 0) { Ui.kesalahan(this, "Pilih pesanan", "Pilih baris pesanan terlebih dahulu."); return; }
        int id = (Integer) model.getValueAt(tabel.convertRowIndexToModel(v), 0);
        try {
            dao.ubahStatus(id, baru);
            status.setText("Pesanan " + id + " menjadi " + baru + ".");
            muat();
        } catch (SQLException ex) {
            Ui.kesalahan(this, "Status tidak diubah", Koneksi.pesan(ex));
        }
    }

    private void muat() {
        try {
            List<Pesanan> data = dao.cari(txtCari.getText().trim(), (String) cmbStatus.getSelectedItem());
            model.setRowCount(0);
            DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            for (Pesanan p : data) {
                model.addRow(new Object[]{p.getIdPesanan(), p.getTanggal().format(f), p.getNamaPelanggan(),
                        p.getJumlah(), p.getAlamatAntar(), p.getCatatan(), p.getStatus()});
            }
            status.setText(data.size() + " pesanan ditampilkan");
        } catch (SQLException ex) {
            Ui.kesalahan(this, "Kesalahan basis data", Koneksi.pesan(ex));
        }
    }
}