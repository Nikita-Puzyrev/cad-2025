package ru.bsuedu.cad.messages;

import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class MessageController {
    private final List<String> messages = new ArrayList<>();

    @GetMapping(path = "/", produces = MediaType.TEXT_PLAIN_VALUE)
    public String helloWorld() {
        return "Hello, World!";
    }

    @GetMapping("/messages")
    public synchronized List<String> getAllMessages() {
        return List.copyOf(messages);
    }

    @GetMapping(path = "/messages/{index}", produces = MediaType.TEXT_PLAIN_VALUE)
    public synchronized String getMessageByIndex(@PathVariable int index) {
        checkIndex(index);
        return messages.get(index);
    }

    @GetMapping(path = "/messages/count", produces = MediaType.APPLICATION_JSON_VALUE)
    public synchronized int countMessages() {
        return messages.size();
    }

    @PostMapping(path = "/messages", produces = MediaType.TEXT_PLAIN_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public synchronized String publishMessage(@RequestBody String message) {
        messages.add(message);
        return "Message published successfully!";
    }

    @PutMapping(path = "/messages/{index}", produces = MediaType.TEXT_PLAIN_VALUE)
    public synchronized String updateMessage(@PathVariable int index, @RequestBody String message) {
        checkIndex(index);
        messages.set(index, message);
        return "Message updated successfully!";
    }

    @DeleteMapping(path = "/messages/{index}", produces = MediaType.TEXT_PLAIN_VALUE)
    public synchronized String deleteMessage(@PathVariable int index) {
        checkIndex(index);
        messages.remove(index);
        return "Message deleted successfully!";
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= messages.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Сообщение с таким индексом отсутствует.");
        }
    }
}
