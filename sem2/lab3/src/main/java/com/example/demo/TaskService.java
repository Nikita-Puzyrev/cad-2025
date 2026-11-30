package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class TaskService {

	private final TaskRepository taskRepository;

	@Autowired
	public TaskService(TaskRepository taskRepository) {
		this.taskRepository = taskRepository;
	}

	public void addTask(Task task) {
		taskRepository.addTask(task);
	}

	public List<Task> getAllTasks() {
		return taskRepository.getAllTasks();
	}

	public void deleteTask(Long id) {
		taskRepository.deleteTask(id);
	}

	public void updateStatus(Long id, boolean completed) {
		Task task = taskRepository.getTaskById(id);
		if (task != null) {
			task.setCompleted(completed);
		}
	}

	public List<Task> searchTasks(String query) {
		if (query == null || query.isBlank()) {
			return getAllTasks();
		}
		String text = query.strip().toLowerCase(Locale.ROOT);
		List<Task> result = new ArrayList<>();
		for (Task task : taskRepository.getAllTasks()) {
			if (contains(task.getTitle(), text) || contains(task.getDescription(), text)) {
				result.add(task);
			}
		}
		return result;
	}

	private boolean contains(String value, String text) {
		return value != null && value.toLowerCase(Locale.ROOT).contains(text);
	}

}
