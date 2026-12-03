package com.example.demo;

import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@RestController
public class MessageController {

    private List<String> userMessages = new ArrayList<>();

    // 1. Приветствие
    @GetMapping("/hello")
    public String helloWorld() {
        return "Hello, World!";
    }

    // 2. Получить все сообщения
    @GetMapping("/messages")
    public List<String> getAllMessages() {
        return userMessages;
    }

    // 3. Добавить сообщение
    @PostMapping("/messages")
    public String publishMessage(@RequestBody String message) {
        userMessages.add(message);
        return "Message published successfully!";
    }

    // 4. Обновить сообщение по индексу
    @PutMapping("/messages/{index}")
    public String updateMessage(@PathVariable int index, @RequestBody String message) {
        if (index >= 0 && index < userMessages.size()) {
            userMessages.set(index, message);
            return "Message updated successfully!";
        }
        return "Message not found at index " + index;
    }

    // 5. Удалить сообщение по индексу
    @DeleteMapping("/messages/{index}")
    public String deleteMessage(@PathVariable int index) {
        if (index >= 0 && index < userMessages.size()) {
            userMessages.remove(index);
            return "Message deleted successfully!";
        }
        return "Message not found at index " + index;
    }

    // ==========================================
    // ДОПОЛНИТЕЛЬНОЕ ЗАДАНИЕ (ВАРИАНТ 3)
    // ==========================================

    // Основной метод по Варианту 3: Получить сообщение по указанному индексу
    @GetMapping("/messages/{index}")
    public String getMessageByIndex(@PathVariable int index) {
        if (index >= 0 && index < userMessages.size()) {
            return userMessages.get(index);
        }
        return "Ошибка: сообщение с индексом " + index + " не найдено!";
    }

    // Второй дополнительный метод: Получить общее количество сообщений
    @GetMapping("/messages/count")
    public String countMessages() {
        return "Total messages: " + userMessages.size();
    }
}