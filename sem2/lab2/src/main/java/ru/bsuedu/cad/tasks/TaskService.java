package ru.bsuedu.cad.tasks;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;

@Service
public class TaskService {
    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public List<Task> search(String query) {
        String needle = query.strip().toLowerCase(Locale.ROOT);
        return repository.findAll().stream().filter(task -> needle.isEmpty()
                || task.title().toLowerCase(Locale.ROOT).contains(needle)
                || task.description().toLowerCase(Locale.ROOT).contains(needle)
                || task.category().toLowerCase(Locale.ROOT).contains(needle)).toList();
    }

    public List<String> categories() { return repository.categories(); }

    public Task task(long id) { return repository.find(id).orElseThrow(TaskService::missing); }

    public void add(String title, String description, String category, LocalDate dueDate) {
        String name = title.strip();
        String detail = description.strip();
        if (name.isEmpty() || name.length() > 120 || detail.length() > 400) {
            throw new IllegalArgumentException("Укажи название от 1 до 120 символов и описание до 400 символов.");
        }
        if (!repository.categories().contains(category)) {
            throw new IllegalArgumentException("Выбери категорию из списка.");
        }
        repository.add(name, detail, category, dueDate);
    }

    public void addCategory(String category) {
        String name = category.strip();
        if (name.isEmpty() || name.length() > 40) {
            throw new IllegalArgumentException("Название категории должно содержать от 1 до 40 символов.");
        }
        if (!repository.addCategory(name)) throw new IllegalArgumentException("Такая категория уже есть.");
    }

    public void changeStatus(long id, boolean completed) {
        if (!repository.update(id, task -> new Task(id, task.title(), task.description(), task.category(),
                task.dueDate(), completed, task.comments()))) throw missing();
    }

    public void comment(long id, String value) {
        String text = value.strip();
        if (text.isEmpty() || text.length() > 300) {
            throw new IllegalArgumentException("Комментарий должен содержать от 1 до 300 символов.");
        }
        if (!repository.update(id, task -> {
            var comments = new ArrayList<>(task.comments());
            comments.add(text);
            return new Task(id, task.title(), task.description(), task.category(), task.dueDate(), task.completed(), comments);
        })) throw missing();
    }

    public void delete(long id) {
        if (!repository.delete(id)) throw missing();
    }

    private static NoSuchElementException missing() { return new NoSuchElementException("Такой задачи уже нет."); }
}
