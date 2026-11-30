package com.example.client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.net.ConnectException;
import java.util.List;

public class LoginForm extends JFrame {

	private final JTextField usernameField = new JTextField(16);
	private final JPasswordField passwordField = new JPasswordField(16);
	private final JButton loginButton = new JButton("Войти");
	private final JLabel errorLabel = new JLabel(" ");

	public LoginForm() {
		setTitle("ToDo Tracker — вход");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setResizable(false);

		JPanel panel = new JPanel(new GridBagLayout());
		panel.setBorder(new EmptyBorder(16, 20, 16, 20));
		GridBagConstraints c = new GridBagConstraints();
		c.insets = new Insets(4, 4, 4, 4);
		c.fill = GridBagConstraints.HORIZONTAL;

		JLabel title = new JLabel("Вход в систему");
		title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
		c.gridx = 0;
		c.gridy = 0;
		c.gridwidth = 2;
		panel.add(title, c);

		c.gridwidth = 1;
		c.gridy = 1;
		panel.add(new JLabel("Логин:"), c);
		c.gridx = 1;
		panel.add(usernameField, c);

		c.gridx = 0;
		c.gridy = 2;
		panel.add(new JLabel("Пароль:"), c);
		c.gridx = 1;
		panel.add(passwordField, c);

		errorLabel.setForeground(new Color(180, 30, 30));
		c.gridx = 0;
		c.gridy = 3;
		c.gridwidth = 2;
		panel.add(errorLabel, c);

		c.gridy = 4;
		panel.add(loginButton, c);

		add(panel);
		getRootPane().setDefaultButton(loginButton);
		loginButton.addActionListener(e -> login());

		pack();
		setLocationRelativeTo(null);
	}

	private void login() {
		String username = usernameField.getText().trim();
		String password = new String(passwordField.getPassword());
		if (username.isEmpty() || password.isEmpty()) {
			errorLabel.setText("Введите логин и пароль");
			return;
		}

		TaskApiClient client = new TaskApiClient(username, password);
		loginButton.setEnabled(false);
		errorLabel.setText("Подключение...");

		new SwingWorker<List<Task>, Void>() {
			@Override
			protected List<Task> doInBackground() throws Exception {
				return client.getTasks();
			}

			@Override
			protected void done() {
				loginButton.setEnabled(true);
				try {
					List<Task> tasks = get();
					new TaskManagerForm(client, tasks).setVisible(true);
					dispose();
				} catch (Exception ex) {
					Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
					if (cause instanceof ConnectException) {
						errorLabel.setText("Сервер недоступен");
					} else {
						errorLabel.setText(cause.getMessage());
					}
				}
			}
		}.execute();
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			try {
				UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
			} catch (Exception ignored) {
			}
			new LoginForm().setVisible(true);
		});
	}

}
