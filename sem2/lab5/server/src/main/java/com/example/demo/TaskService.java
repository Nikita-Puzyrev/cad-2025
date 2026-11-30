package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {

	private final TaskRepository taskRepository;
	private final TaskHistoryRepository historyRepository;

	@Autowired
	public TaskService(TaskRepository taskRepository, TaskHistoryRepository historyRepository) {
		this.taskRepository = taskRepository;
		this.historyRepository = historyRepository;
	}

	public List<Task> getAllTasks() {
		return taskRepository.findAllByOrderByIdAsc();
	}

	public Task getTask(Long id) {
		return taskRepository.findById(id).orElseThrow();
	}

	public List<Task> searchTasks(String query) {
		if (query == null || query.isBlank()) {
			return getAllTasks();
		}
		String text = query.strip();
		return taskRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrderByIdAsc(text, text);
	}

	public List<TaskHistory> getHistory(Long taskId) {
		return historyRepository.findByTaskIdOrderByChangedAtDesc(taskId);
	}

	@Transactional
	public void addTask(Task task) {
		Task saved = taskRepository.save(task);
		historyRepository.save(new TaskHistory(saved, null, saved.getState()));
	}

	@Transactional
	public void updateStatus(Long id, boolean completed) {
		Task task = getTask(id);
		if (task.isCompleted() != completed) {
			String oldState = task.getState();
			task.setCompleted(completed);
			historyRepository.save(new TaskHistory(task, oldState, task.getState()));
		}
	}

	@Transactional
	public void deleteTask(Long id) {
		historyRepository.deleteByTaskId(id);
		taskRepository.deleteById(id);
	}

}
