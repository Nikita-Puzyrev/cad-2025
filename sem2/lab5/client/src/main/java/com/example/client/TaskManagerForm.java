package com.example.client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TaskManagerForm extends JFrame {

	private static final Color DONE_COLOR = new Color(30, 130, 60);
	private static final Color PENDING_COLOR = new Color(200, 120, 0);

	private final TaskApiClient client;
	private final TaskTableModel tableModel = new TaskTableModel();
	private final JTable table = new JTable(tableModel);
	private final JLabel statusLabel = new JLabel(" ");
	private final JButton refreshButton = new JButton("Обновить");

	public TaskManagerForm(TaskApiClient client, List<Task> tasks) {
		this.client = client;
		setTitle("ToDo Tracker");
		setSize(720, 420);
		setMinimumSize(new Dimension(500, 300));
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);

		add(createHeader(), BorderLayout.NORTH);
		add(createTable(), BorderLayout.CENTER);
		add(createFooter(), BorderLayout.SOUTH);

		showTasks(tasks);
	}

	private JPanel createHeader() {
		JPanel header = new JPanel(new BorderLayout());
		header.setBorder(new EmptyBorder(10, 12, 10, 12));

		JLabel title = new JLabel("Список задач");
		title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
		header.add(title, BorderLayout.WEST);

		JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		right.add(new JLabel("Пользователь: " + client.getUsername()));
		JButton logoutButton = new JButton("Выйти");
		logoutButton.addActionListener(e -> logout());
		right.add(refreshButton);
		right.add(logoutButton);
		header.add(right, BorderLayout.EAST);

		refreshButton.addActionListener(e -> loadTasks());
		return header;
	}

	private JScrollPane createTable() {
		table.setRowHeight(26);
		table.setFillsViewportHeight(true);
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		table.getTableHeader().setReorderingAllowed(false);

		table.getColumnModel().getColumn(0).setMaxWidth(50);
		table.getColumnModel().getColumn(1).setPreferredWidth(160);
		table.getColumnModel().getColumn(2).setPreferredWidth(340);
		table.getColumnModel().getColumn(3).setPreferredWidth(100);

		DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
		centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
		table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);

		table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
														   boolean hasFocus, int row, int column) {
				super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
				setHorizontalAlignment(SwingConstants.CENTER);
				if (!isSelected) {
					setForeground("Выполнена".equals(value) ? DONE_COLOR : PENDING_COLOR);
				}
				setFont(getFont().deriveFont(Font.BOLD));
				return this;
			}
		});

		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setBorder(new EmptyBorder(0, 12, 0, 12));
		return scrollPane;
	}

	private JPanel createFooter() {
		JPanel footer = new JPanel(new BorderLayout());
		footer.setBorder(new EmptyBorder(6, 12, 8, 12));
		footer.add(statusLabel, BorderLayout.WEST);
		return footer;
	}

	private void showTasks(List<Task> tasks) {
		tableModel.setTasks(tasks);
		long done = tasks.stream().filter(Task::isCompleted).count();
		String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
		statusLabel.setText("Всего задач: " + tasks.size()
				+ "   Выполнено: " + done
				+ "   В работе: " + (tasks.size() - done)
				+ "   Обновлено в " + time);
	}

	private void loadTasks() {
		refreshButton.setEnabled(false);
		statusLabel.setText("Загрузка...");

		new SwingWorker<List<Task>, Void>() {
			@Override
			protected List<Task> doInBackground() throws Exception {
				return client.getTasks();
			}

			@Override
			protected void done() {
				refreshButton.setEnabled(true);
				try {
					showTasks(get());
				} catch (Exception ex) {
					Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
					statusLabel.setText("Ошибка загрузки задач");
					JOptionPane.showMessageDialog(TaskManagerForm.this, cause.getMessage(),
							"Ошибка", JOptionPane.ERROR_MESSAGE);
				}
			}
		}.execute();
	}

	private void logout() {
		dispose();
		new LoginForm().setVisible(true);
	}

}
