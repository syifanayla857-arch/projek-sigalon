package sigalon.view;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Pembantu tampilan: warna, judul, tabel. Tidak berisi SQL. */
public class Ui {
    public static final Color BIRU = new Color(0x16, 0x2F, 0x5B);
    public static final Color TOSCA = new Color(0x1D, 0x8C, 0x79);
    public static final Color ABU = new Color(0xF0, 0xF4, 0xF9);

    public static void pasangTema() {
        try {
            for (UIManager.LookAndFeelInfo i : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(i.getName())) { UIManager.setLookAndFeel(i.getClassName()); break; }
            }
        } catch (Exception ignored) { }
        UIManager.put("OptionPane.yesButtonText", "Ya");
        UIManager.put("OptionPane.noButtonText", "Tidak");
        UIManager.put("OptionPane.cancelButtonText", "Batal");
        UIManager.put("OptionPane.okButtonText", "OK");
    }

    public static JPanel judul(String teks, String sub) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setBackground(BIRU);
        p.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        JLabel a = new JLabel(teks);
        a.setForeground(Color.WHITE);
        a.setFont(a.getFont().deriveFont(Font.BOLD, 17f));
        JLabel b = new JLabel(sub);
        b.setForeground(new Color(0xC9, 0xD6, 0xEA));
        p.add(a); p.add(b);
        return p;
    }

    public static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    public static JTable tabel(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setRowHeight(22);
        t.setAutoCreateRowSorter(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setFillsViewportHeight(true);
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    /** Menampilkan kolom bilangan sebagai rupiah (rata kanan); nilai di model tetap angka. */
    public static void kolomRupiah(JTable t, int... kolom) {
        javax.swing.table.DefaultTableCellRenderer r = new javax.swing.table.DefaultTableCellRenderer() {
            @Override protected void setValue(Object v) {
                setText(v instanceof Number ? sigalon.util.Format.rupiah(((Number) v).longValue()) : String.valueOf(v));
            }
        };
        r.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int k : kolom) t.getColumnModel().getColumn(k).setCellRenderer(r);
    }

    public static void tambahBaris(JPanel p, GridBagConstraints g, int baris, String label, JComponent isi) {
        g.gridy = baris; g.gridx = 0; g.weightx = 0; g.anchor = GridBagConstraints.WEST;
        p.add(new JLabel(label), g);
        g.gridx = 1; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
        p.add(isi, g);
    }

    public static GridBagConstraints gbc() {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        return g;
    }

    public static void kesalahan(Component induk, String judul, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, judul, JOptionPane.ERROR_MESSAGE);
    }

    public static void informasi(Component induk, String judul, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, judul, JOptionPane.INFORMATION_MESSAGE);
    }
}