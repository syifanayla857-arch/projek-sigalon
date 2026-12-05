package sigalon;

import javax.swing.SwingUtilities;
import sigalon.view.FrmLogin;
import sigalon.view.Ui;

/** Titik masuk aplikasi Tahap 2 (Model-DAO-View). Form Tahap 1 tetap utuh di package ini. */
public class MainApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Ui.pasangTema();
            new FrmLogin().setVisible(true);
        });
    }
}