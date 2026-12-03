package com.example.demo;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
public class MessageController {

    // Внутренний класс для хранения текста сообщения вместе с временем публикации
    public static class MessageItem {
        private String text;
        private LocalDateTime createdAt;

        public MessageItem(String text) {
            this.text = text;
            this.createdAt = LocalDateTime.now();
        }

        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
        public LocalDateTime getCreatedAt() { return createdAt; }
    }

    private List<MessageItem> userMessages = new ArrayList<>();

    // 1. Приветствие
    @GetMapping("/")
    public String helloWorld() {
        return "Hello, World! (Client 2)";
    }

    // 2. Получение всех сообщений (возвращает тексты)
    @GetMapping("/messages")
    public List<String> getAllMessages() {
        List<String> texts = new ArrayList<>();
        for (MessageItem item : userMessages) {
            texts.add(item.getText());
        }
        return texts;
    }

    // 3. Публикация сообщения (запоминает текущее время)
    @PostMapping("/messages")
    public String publishMessage(@RequestBody String message) {
        userMessages.add(new MessageItem(message));
        return "Message published successfully!";
    }

    // 4. Обновление сообщения по индексу
    @PutMapping("/messages/{index}")
    public String updateMessage(@PathVariable int index, @RequestBody String message) {
        if (index >= 0 && index < userMessages.size()) {
            userMessages.get(index).setText(message);
            return "Message updated successfully!";
        }
        return "Message not found at index " + index;
    }

    // 5. Удаление по индексу
    @DeleteMapping("/messages/{index}")
    public String deleteMessage(@PathVariable int index) {
        if (index >= 0 && index < userMessages.size()) {
            userMessages.remove(index);
            return "Message deleted successfully!";
        }
        return "Message not found at index " + index;
    }

    // ========================================================
    // ДОПОЛНИТЕЛЬНОЕ ЗАДАНИЕ (ВАРИАНТ 5)
    // ========================================================

    // 1. Получение сообщений, опубликованных после указанной даты и времени
    // Пример запроса: /messages/after?time=2026-01-01T00:00:00
    @GetMapping("/messages/after")
    public List<String> getMessagesAfter(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime time) {
        
        List<String> filtered = new ArrayList<>();
        for (MessageItem item : userMessages) {
            if (item.getCreatedAt().isAfter(time)) {
                filtered.add(item.getText() + " (опубликовано: " + item.getCreatedAt() + ")");
            }
        }
        return filtered;
    }

    // 2. Второй метод: полная очистка всех сообщений
    @DeleteMapping("/messages/clear")
    public String clearAllMessages() {
        userMessages.clear();
        return "All messages cleared successfully!";
    }
}