package sigalon.view;

import java.awt.*;
import java.util.Collection;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Kerangka form data master: isian, tombol CRUD, kolom cari, pilihan urutan, dan JTable.
 * Subclass hanya mengisi bagian yang khas (isian dan pemanggilan DAO).
 */
public abstract class FrmMaster extends JFrame {

    protected JButton btnSimpan = new JButton("Simpan");
    protected JButton btnBaru = new JButton("Baru");
    protected JButton btnHapus = new JButton("Hapus");
    protected JTextField txtCari = new JTextField(16);
    protected JComboBox<String> cmbUrut;
    protected DefaultTableModel model;
    protected JTable tabel;
    protected JLabel status = new JLabel(" ");
    private boolean memuat = false;

    protected abstract String judulForm();
    protected abstract String subJudul();
    protected abstract JPanel buatIsian();
    protected abstract String[] kolom();
    protected abstract Collection<String> daftarUrutan();
    protected abstract void muatTabel();
    protected abstract void kosongkan();
    protected abstract void aksiSimpan();
    protected abstract void aksiHapus();
    protected abstract void isiDariBaris(int barisModel);

    /** Subclass dapat menimpa untuk memformat kolom uang. */
    protected void kolomUang(JTable t) { }

    /** Dipanggil subclass di akhir konstruktor. */
    protected void susun() {
        setTitle(judulForm() + " - Gelora Mukti Water");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(0, 6));
        add(Ui.judul(judulForm(), subJudul()), BorderLayout.NORTH);

        JPanel tengah = new JPanel(new BorderLayout(0, 6));
        tengah.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 10));
        JPanel isian = buatIsian();
        isian.setBorder(BorderFactory.createTitledBorder("Data (tanda * wajib diisi)"));
        tengah.add(isian, BorderLayout.NORTH);

        JPanel tengahBawah = new JPanel(new BorderLayout(0, 6));
        JPanel baris = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        baris.add(btnSimpan); baris.add(btnBaru); baris.add(btnHapus);
        baris.add(Box.createHorizontalStrut(14));
        baris.add(new JLabel("Cari:")); baris.add(txtCari);
        baris.add(new JLabel("Urut:"));
        cmbUrut = new JComboBox<>(daftarUrutan().toArray(new String[0]));
        baris.add(cmbUrut);
        tengahBawah.add(baris, BorderLayout.NORTH);

        model = Ui.modelTabel(kolom());
        tabel = Ui.tabel(model);
        kolomUang(tabel);
        tengahBawah.add(new JScrollPane(tabel), BorderLayout.CENTER);
        tengah.add(tengahBawah, BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);

        status.setBorder(BorderFactory.createEmptyBorder(2, 12, 6, 12));
        add(status, BorderLayout.SOUTH);

        btnHapus.setEnabled(false);
        btnSimpan.addActionListener(e -> aksiSimpan());
        btnBaru.addActionListener(e -> kosongkan());
        btnHapus.addActionListener(e -> aksiHapus());
        cmbUrut.addActionListener(e -> muatTabel());
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { muatTabel(); }
            public void removeUpdate(DocumentEvent e) { muatTabel(); }
            public void changedUpdate(DocumentEvent e) { muatTabel(); }
        });
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || memuat) return;
            int v = tabel.getSelectedRow();
            if (v >= 0) {
                isiDariBaris(tabel.convertRowIndexToModel(v));
            }
        });
        setSize(820, 600);
        setLocationRelativeTo(null);
        kosongkan();
        muatTabel();
    }

    /** Pembungkus agar pemilihan baris otomatis saat memuat ulang tabel tidak memicu isi form. */
    protected void mulaiMuat() { memuat = true; model.setRowCount(0); }
    protected void selesaiMuat() { memuat = false; }

    protected String urutanDipilih() { return (String) cmbUrut.getSelectedItem(); }
    protected void setStatus(String teks) { status.setText(teks); }
    protected boolean konfirmasi(String pesan, String judul) {
        int j = JOptionPane.showConfirmDialog(this, pesan, judul,
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return j == JOptionPane.YES_OPTION;
    }
}