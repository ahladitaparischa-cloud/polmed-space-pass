package id.polmed.spacepass;

import id.polmed.spacepass.view.LoginFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            id.polmed.spacepass.view.Tema.pasang();
            new LoginFrame().setVisible(true);
        });
    }
}
