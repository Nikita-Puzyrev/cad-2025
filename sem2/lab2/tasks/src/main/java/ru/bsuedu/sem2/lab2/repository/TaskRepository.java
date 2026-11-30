package ru.bsuedu.sem2.lab2.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import ru.bsuedu.sem2.lab2.model.Task;

@Repository
public class TaskRepository {

    private final AtomicLong sequence = new AtomicLong();
    private final List<Task> tasks = new ArrayList<>();

    public TaskRepository() {
        save(new Task(null, "Изучить Spring MVC", "Разобраться с контроллерами и представлениями"));
    }

    public synchronized Task save(Task task) {
        if (task.getId() == null) {
            task.setId(sequence.incrementAndGet());
            tasks.add(task);
            return task;
        }

        tasks.removeIf(existing -> existing.getId().equals(task.getId()));
        tasks.add(task);
        return task;
    }

    public synchronized List<Task> findAll() {
        return new ArrayList<>(tasks);
    }

    public synchronized void deleteById(Long id) {
        tasks.removeIf(task -> task.getId().equals(id));
    }

    public synchronized Task findById(Long id) {
        return tasks.stream()
                .filter(task -> task.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
}
