package ru.bsuedu.cad.client;

import java.awt.Color;
import java.awt.Font;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingWorker;

final class Ui {
    static final Color BACKGROUND = new Color(237, 243, 238);
    static final Color INK = new Color(24, 47, 39);
    static final Color MUTED = new Color(74, 100, 88);
    static final Color GREEN = new Color(25, 85, 62);
    static final Color LINE = new Color(215, 225, 218);
    static final Color ERROR = new Color(139, 45, 38);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")
            .withZone(ZoneId.systemDefault());

    private Ui() { }

    static JLabel heading(String text, int size) {
        var label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, (float) size));
        label.setForeground(INK);
        return label;
    }

    static JButton button(String text) {
        var button = new JButton(text);
        button.setMargin(new java.awt.Insets(5, 10, 5, 10));
        return button;
    }

    static String date(String text) {
        return DATE.format(Instant.parse(text));
    }

    static String message(Throwable error) {
        if (error instanceof ApiClient.RequestException) {
            return error.getMessage();
        }
        if (error instanceof IOException) {
            return "Не удалось получить данные. Проверьте, что сервер запущен.";
        }
        return "Не удалось завершить операцию.";
    }

    static <T> void background(Callable<T> request, Consumer<T> success, Consumer<Throwable> failure) {
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return request.call(); }

            @Override protected void done() {
                try {
                    success.accept(get());
                } catch (ExecutionException exception) {
                    failure.accept(exception.getCause());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    failure.accept(exception);
                }
            }
        }.execute();
    }
}
