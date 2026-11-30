package ru.bsuedu.sem2.lab3.service;

import java.util.List;

import org.springframework.stereotype.Service;

import ru.bsuedu.sem2.lab3.model.Task;
import ru.bsuedu.sem2.lab3.repository.TaskRepository;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public void addTask(Task task) {
        taskRepository.save(task);
    }

    public void updateTaskStatus(Long id, boolean completed) {
        Task task = taskRepository.findById(id);
        if (task != null) {
            task.setCompleted(completed);
            taskRepository.save(task);
        }
    }

    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }
}
