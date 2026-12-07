package principal;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import view.LoginView;

public class Main {

    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {

        }

        SwingUtilities.invokeLater(() -> new LoginView().setVisible(true));
    }
}
