package ru.bsuedu.cad.tasks;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.UnaryOperator;
import org.springframework.stereotype.Repository;

@Repository
public class TaskRepository {
    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private final List<String> categories = new ArrayList<>(List.of("Учёба", "Личные дела", "Работа"));
    private long nextId = 1;

    public synchronized List<Task> findAll() { return List.copyOf(tasks.values()); }
    public synchronized Optional<Task> find(long id) { return Optional.ofNullable(tasks.get(id)); }
    public synchronized List<String> categories() { return List.copyOf(categories); }

    public synchronized boolean addCategory(String name) {
        if (categories.stream().anyMatch(name::equalsIgnoreCase)) return false;
        return categories.add(name);
    }

    public synchronized void add(String title, String description, String category, LocalDate dueDate) {
        long id = nextId++;
        tasks.put(id, new Task(id, title, description, category, dueDate, false, List.of()));
    }

    public synchronized boolean update(long id, UnaryOperator<Task> change) {
        return tasks.computeIfPresent(id, (key, task) -> change.apply(task)) != null;
    }

    public synchronized boolean delete(long id) { return tasks.remove(id) != null; }
}
