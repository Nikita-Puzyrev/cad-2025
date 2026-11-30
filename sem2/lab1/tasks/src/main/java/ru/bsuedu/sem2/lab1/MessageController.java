package ru.bsuedu.sem2.lab1;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/messages")
public class MessageController {

    private final List<String> userMessages = new ArrayList<>();

    @GetMapping
    public List<String> getAllMessages() {
        return List.copyOf(userMessages);
    }

    @PostMapping
    public ResponseEntity<String> publishMessage(@RequestBody String message) {
        if (message == null || message.isBlank()) {
            return ResponseEntity.badRequest().body("Сообщение не должно быть пустым");
        }

        userMessages.add(message);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Message published successfully!");
    }

    @GetMapping("/{index}")
    public ResponseEntity<String> getMessageByIndex(@PathVariable int index) {
        if (index < 0 || index >= userMessages.size()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(userMessages.get(index));
    }

    @PutMapping("/{index}")
    public ResponseEntity<String> updateMessage(@PathVariable int index,
                                                @RequestBody String message) {
        if (index < 0 || index >= userMessages.size()) {
            return ResponseEntity.notFound().build();
        }
        if (message == null || message.isBlank()) {
            return ResponseEntity.badRequest().body("Сообщение не должно быть пустым");
        }

        userMessages.set(index, message);
        return ResponseEntity.ok("Message updated successfully!");
    }

    @DeleteMapping("/{index}")
    public ResponseEntity<String> deleteMessage(@PathVariable int index) {
        if (index < 0 || index >= userMessages.size()) {
            return ResponseEntity.notFound().build();
        }

        userMessages.remove(index);
        return ResponseEntity.ok("Message deleted successfully!");
    }
}
