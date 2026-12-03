package com.example.demo.client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class TaskManagerForm extends JFrame {
    private DefaultListModel<String> listModel;
    private JList<String> taskList;
    private JLabel statusLabel;
    private String authHeader;

    public TaskManagerForm(String authHeader) {
        this.authHeader = authHeader;
        setTitle("Менеджер задач — Панель управления");
        setSize(520, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 1. Верхний заголовок
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(44, 62, 80));
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        JLabel titleLabel = new JLabel("Список текущих задач");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        // 2. Список задач с улучшенным оформлением элементов
        listModel = new DefaultListModel<>();
        taskList = new JList<>(listModel);
        taskList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        taskList.setFixedCellHeight(38);
        taskList.setBackground(new Color(250, 250, 250));
        taskList.setSelectionBackground(new Color(220, 235, 252));
        taskList.setSelectionForeground(Color.BLACK);

        JScrollPane scrollPane = new JScrollPane(taskList);
        scrollPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);

        // 3. Нижняя панель (Кнопка обновления + Статус-бар)
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBorder(new EmptyBorder(8, 15, 12, 15));

        JButton refreshButton = new JButton("⟳ Обновить список");
        refreshButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        refreshButton.setBackground(new Color(39, 174, 96));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.addActionListener(e -> loadTasks());

        statusLabel = new JLabel("Загрузка данных...");
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        statusLabel.setForeground(Color.DARK_GRAY);

        footerPanel.add(refreshButton, BorderLayout.EAST);
        footerPanel.add(statusLabel, BorderLayout.WEST);
        add(footerPanel, BorderLayout.SOUTH);

        loadTasks();
    }

    private void loadTasks() {
        try {
            URL url = new URL("http://localhost:8080/api");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Basic " + authHeader);

            int code = conn.getResponseCode();
            if (code == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) response.append(line);
                in.close();

                parseTasks(response.toString());
            } else {
                statusLabel.setText("Ошибка авторизации (" + code + ")");
            }
        } catch (Exception ex) {
            statusLabel.setText("Ошибка соединения с сервером");
        }
    }

    private void parseTasks(String json) {
        listModel.clear();
        json = json.trim();
        if (json.startsWith("[") && json.endsWith("]")) {
            json = json.substring(1, json.length() - 1).trim();
        }
        if (json.isEmpty()) {
            statusLabel.setText("Всего задач: 0");
            return;
        }

        String[] items = json.split("\\},\\{");
        int count = 0;
        for (String item : items) {
            item = item.replace("{", "").replace("}", "").trim();
            String title = extractValue(item, "title");
            String desc = extractValue(item, "description");
            String comp = extractValue(item, "completed");

            String statusTag = "true".equalsIgnoreCase(comp) ? " [✔ ВЫПОЛНЕНО]" : " [⏳ В ПРОЦЕССЕ]";
            String name = (title != null && !title.isEmpty()) ? title : "Задача";

            listModel.addElement(name + ": " + desc + "  " + statusTag);
            count++;
        }
        statusLabel.setText("Всего задач в БД: " + count);
    }

    private String extractValue(String block, String key) {
        for (String pair : block.split(",")) {
            String[] kv = pair.split(":", 2);
            if (kv.length == 2 && kv[0].trim().replace("\"", "").equals(key)) {
                return kv[1].trim().replace("\"", "");
            }
        }
        return "";
    }
}