package com.example.demo.client;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class TaskManagerForm extends JFrame {
    private JList<String> taskList;
    private DefaultListModel<String> taskListModel;
    private String authHeader;

    // Компоненты для Варианта 3 (Добавление задачи)
    private JTextField newTaskField;
    private JButton addTaskButton;

    public TaskManagerForm(String authHeader) {
        this.authHeader = authHeader;
        setTitle("Task Manager (Client)");
        setSize(480, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));

        // 1. Центральная часть: Список задач
        taskListModel = new DefaultListModel<>();
        taskList = new JList<>(taskListModel);
        add(new JScrollPane(taskList), BorderLayout.CENTER);

        // 2. Верхняя часть (ВАРИАНТ 3): Форма добавления новой задачи
        JPanel addPanel = new JPanel(new BorderLayout(5, 5));
        addPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        newTaskField = new JTextField();
        addTaskButton = new JButton("Добавить задачу");
        addPanel.add(new JLabel("Новая задача: "), BorderLayout.WEST);
        addPanel.add(newTaskField, BorderLayout.CENTER);
        addPanel.add(addTaskButton, BorderLayout.EAST);
        add(addPanel, BorderLayout.NORTH);

        // 3. Нижняя часть: Кнопка "Обновить задачи"
        JPanel bottomPanel = new JPanel();
        JButton refreshButton = new JButton("Обновить задачи");
        bottomPanel.add(refreshButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // Обработчики событий
        refreshButton.addActionListener(e -> loadTasks());
        addTaskButton.addActionListener(e -> addTask());

        // Первичная загрузка задач при открытии
        loadTasks();
    }

    // Загрузка задач с бэкенда через GET /api
    private void loadTasks() {
        try {
            URL url = new URL("http://localhost:8080/api");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Basic " + authHeader);

            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder jsonResponse = new StringBuilder();
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    jsonResponse.append(inputLine);
                }
                in.close();

                parseJson(jsonResponse.toString());
            } else {
                JOptionPane.showMessageDialog(this, "Ошибка авторизации или загрузки данных (Код: " + responseCode + ")");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Ошибка соединения с сервером");
        }
    }

    // ВАРИАНТ 3: Добавление новой задачи в БД через POST /api/tasks
    private void addTask() {
        String description = newTaskField.getText().trim();
        if (description.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введите текст задачи!");
            return;
        }

        try {
            URL url = new URL("http://localhost:8080/api/tasks");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", "Basic " + authHeader);
            conn.setRequestProperty("Content-Type", "application/json; utf-8");
            conn.setDoOutput(true);

            String jsonInputString = "{\"description\": \"" + description + "\", \"completed\": false}";

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                newTaskField.setText("");
                loadTasks(); // Обновляем список, чтобы сразу увидеть новую задачу
            } else {
                JOptionPane.showMessageDialog(this, "Не удалось добавить задачу (Код: " + responseCode + ")");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Ошибка при отправке задачи");
        }
    }

    // Парсер JSON массива задач
    private void parseJson(String json) {
        taskListModel.clear();
        json = json.trim();
        if (json.startsWith("[") && json.endsWith("]")) {
            json = json.substring(1, json.length() - 1).trim();
        }
        if (json.isEmpty()) return;

        String[] tasksArray = json.split("\\},\\{");
        int taskNumber = 1;
        for (String task : tasksArray) {
            task = task.replace("{", "").replace("}", "").trim();
            String desc = extractField(task, "description");
            String completed = extractField(task, "completed");
            String status = "true".equalsIgnoreCase(completed) ? "[Выполнено]" : "[В процессе]";

            if (desc != null) {
                taskListModel.addElement(taskNumber++ + ". " + desc + "  " + status);
            }
        }
    }

    private String extractField(String task, String fieldName) {
        String[] fields = task.split(",");
        for (String field : fields) {
            String[] keyValue = field.split(":", 2);
            if (keyValue.length == 2) {
                String key = keyValue[0].trim().replace("\"", "");
                String value = keyValue[1].trim().replace("\"", "");
                if (key.equals(fieldName)) {
                    return value;
                }
            }
        }
        return null;
    }
}