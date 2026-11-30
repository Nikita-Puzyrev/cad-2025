package ru.bsuedu.sem2.lab4.service;

import java.util.List;
import org.springframework.stereotype.Service;
import ru.bsuedu.sem2.lab4.model.Task;
import ru.bsuedu.sem2.lab4.repository.TaskRepository;

@Service
public class TaskService {
    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public List<Task> getAllTasks() { return repository.findAll(); }
    public Task addTask(Task task) { return repository.save(task); }
    public void updateTaskStatus(Long id, boolean completed) {
        repository.findById(id).ifPresent(task -> {
            task.setCompleted(completed);
            repository.save(task);
        });
    }
    public void deleteTask(Long id) { repository.deleteById(id); }
}
