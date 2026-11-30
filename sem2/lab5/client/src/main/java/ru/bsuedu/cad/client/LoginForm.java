package ru.bsuedu.cad.client;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.net.URI;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

final class LoginForm extends JFrame {
    private final URI server;
    private final JTextField username = new JTextField(20);
    private final JPasswordField password = new JPasswordField(20);
    private final JButton login = Ui.button("Войти");
    private final JLabel status = new JLabel(" ");

    LoginForm(URI server) {
        super("Зоомагазин — Вход");
        this.server = server;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        var content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(Ui.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));

        var heading = new JPanel(new GridLayout(0, 1, 0, 4));
        heading.setOpaque(false);
        heading.add(Ui.heading("Задачи магазина", 26));
        var address = new JLabel("Сервер " + server);
        address.setForeground(Ui.MUTED);
        heading.add(address);
        content.add(heading, BorderLayout.NORTH);

        var fields = new JPanel(new GridLayout(0, 1, 0, 5));
        fields.setOpaque(false);
        var userLabel = new JLabel("Логин");
        userLabel.setLabelFor(username);
        var passwordLabel = new JLabel("Пароль");
        passwordLabel.setLabelFor(password);
        fields.add(userLabel);
        fields.add(username);
        fields.add(passwordLabel);
        fields.add(password);
        content.add(fields, BorderLayout.CENTER);

        var footer = new JPanel(new BorderLayout(0, 7));
        footer.setOpaque(false);
        status.setForeground(Ui.ERROR);
        footer.add(status, BorderLayout.NORTH);
        footer.add(login, BorderLayout.EAST);
        content.add(footer, BorderLayout.SOUTH);
        login.addActionListener(event -> authenticate());
        getRootPane().setDefaultButton(login);
        setContentPane(content);
        setMinimumSize(new Dimension(475, 320));
        pack();
        setLocationRelativeTo(null);
    }

    private void authenticate() {
        String name = username.getText().strip();
        char[] secret = password.getPassword();
        if (name.isEmpty() || name.indexOf(':') >= 0 || secret.length == 0) {
            Arrays.fill(secret, '\0');
            status.setText("Введите логин и пароль.");
            return;
        }
        var api = new ApiClient(server, name, secret);
        Arrays.fill(secret, '\0');
        password.setText("");
        login.setEnabled(false);
        username.setEnabled(false);
        password.setEnabled(false);
        status.setText("Подключение…");
        Ui.background(api::signIn, account -> {
            if (isDisplayable()) {
                new TaskManagerForm(api, account, server).setVisible(true);
                dispose();
            }
        }, error -> {
            if (isDisplayable()) {
                status.setText(Ui.message(error));
                login.setEnabled(true);
                username.setEnabled(true);
                password.setEnabled(true);
                password.requestFocusInWindow();
            }
        });
    }
}
