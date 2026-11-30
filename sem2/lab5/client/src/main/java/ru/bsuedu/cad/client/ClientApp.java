package ru.bsuedu.cad.client;

import java.net.URI;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class ClientApp {
    public static void main(String[] args) {
        int port = args.length == 0 ? 8085 : Integer.parseInt(args[0]);
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Порт должен быть от 1 до 65535.");
        }
        URI server = URI.create("http://127.0.0.1:" + port);
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ignored) {
                // The default Swing look and feel remains usable.
            }
            new LoginForm(server).setVisible(true);
        });
    }
}
