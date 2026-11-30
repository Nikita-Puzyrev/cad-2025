package com.example.demo;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Repository
public class TaskRepository {

	private final List<Task> taskList = new CopyOnWriteArrayList<>();

	public void addTask(Task task) {
		taskList.add(task);
	}

	public List<Task> getAllTasks() {
		return List.copyOf(taskList);
	}

	public Task getTaskById(Long id) {
		for (Task task : taskList) {
			if (task.getId().equals(id)) {
				return task;
			}
		}
		return null;
	}

	public void deleteTask(Long id) {
		taskList.removeIf(task -> task.getId().equals(id));
	}

}
