package com.example.demo;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
public class MessageController {

	private final List<Message> userMessages = new ArrayList<>();

	@GetMapping("/")
	public String helloWorld() {
		return "Hello, World!";
	}

	@GetMapping("/messages")
	public synchronized List<Message> getAllMessages() {
		return List.copyOf(userMessages);
	}

	@GetMapping("/messages/after")
	public synchronized List<Message> getMessagesAfter(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateTime) {
		List<Message> result = new ArrayList<>();
		for (Message message : userMessages) {
			if (message.wasPublishedAfter(dateTime)) {
				result.add(message);
			}
		}
		return result;
	}

	@PostMapping("/messages")
	public synchronized String publishMessage(@RequestBody String message) {
		userMessages.add(new Message(message, LocalDateTime.now()));
		return "Message published successfully!";
	}

	@PutMapping("/messages/{index}")
	public synchronized String updateMessage(@PathVariable int index, @RequestBody String message) {
		if (index >= 0 && index < userMessages.size()) {
			userMessages.set(index, new Message(message, userMessages.get(index).getPublishedAt()));
			return "Message updated successfully!";
		}
		return "Message not found at index " + index;
	}

	@DeleteMapping("/messages/{index}")
	public synchronized String deleteMessage(@PathVariable int index) {
		if (index >= 0 && index < userMessages.size()) {
			userMessages.remove(index);
			return "Message deleted successfully!";
		}
		return "Message not found at index " + index;
	}

}
