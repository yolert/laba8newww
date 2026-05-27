package client;

import client.gui.AppContext;
import client.gui.LocaleManager;
import client.gui.LoginDialog;
import client.gui.MainWindow;

import javax.swing.*;

public class ClientApp {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        try {
            AppContext.getNetworkClient().connect();
        } catch (Exception e) {
        }

        SwingUtilities.invokeLater(() -> {
            LoginDialog login = new LoginDialog(null);
            login.setVisible(true);

            if (!login.isAuthenticated()) {
                System.exit(0);
            }

            MainWindow main = new MainWindow();
            main.setVisible(true);
        });
    }
}
