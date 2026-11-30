package ru.bsuedu.cad.lab;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class TaskStore {
    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private long nextId = 1;

    public synchronized List<Task> findAll() {
        return List.copyOf(tasks.values());
    }

    public synchronized void add(String title, String description) {
        long id = nextId++;
        tasks.put(id, new Task(id, title, description, false));
    }

    public synchronized boolean update(long id, boolean completed) {
        return tasks.computeIfPresent(id, (key, task) ->
                new Task(task.id(), task.title(), task.description(), completed)) != null;
    }

    public synchronized boolean remove(long id) {
        return tasks.remove(id) != null;
    }
}
