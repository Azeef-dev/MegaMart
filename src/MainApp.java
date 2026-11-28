import ui.LoginView;
import utils.Theme;
import javax.swing.*;

public class MainApp {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        Theme.installFonts();
        SwingUtilities.invokeLater(() -> {
            new LoginView().setVisible(true);
        });
    }
}