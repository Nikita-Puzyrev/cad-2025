package com.example.demo.client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Base64;

public class LoginForm extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    public LoginForm() {
        setTitle("Login");
        setSize(320, 160);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // По центру экрана
        setLayout(new GridLayout(3, 2, 5, 5));

        usernameField = new JTextField();
        passwordField = new JPasswordField();
        loginButton = new JButton("Login");

        add(new JLabel(" Username:"));
        add(usernameField);
        add(new JLabel(" Password:"));
        add(passwordField);
        add(new JPanel()); // Пустая ячейка для выравнивания
        add(loginButton);

        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = usernameField.getText();
                String password = new String(passwordField.getPassword());
                
                // Кодируем логин:пароль в Base64 для HTTP Basic Auth
                String authString = username + ":" + password;
                String encodedAuth = Base64.getEncoder().encodeToString(authString.getBytes());

                // Открываем окно менеджера задач
                TaskManagerForm taskManagerForm = new TaskManagerForm(encodedAuth);
                taskManagerForm.setVisible(true);
                dispose(); // Закрываем окно логина
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });
    }
}