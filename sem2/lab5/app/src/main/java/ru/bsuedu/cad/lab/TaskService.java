package ru.bsuedu.cad.lab;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TaskService {
    private final TaskRepository tasks;
    private final AppUserRepository users;
    private final TaskHistoryRepository history;

    public TaskService(TaskRepository tasks, AppUserRepository users, TaskHistoryRepository history) {
        this.tasks = tasks;
        this.users = users;
        this.history = history;
    }

    @Transactional(readOnly = true)
    public List<Task> findAll() {
        return tasks.findAllByOrderByIdAsc();
    }

    @Transactional
    public Task add(String title, String description, Priority priority, String category, String username) {
        AppUser author = users.findByUsername(username).orElseThrow();
        Task task = tasks.save(new Task(title, description, priority, category, author));
        history.save(new TaskHistory(task, null, snapshot(task)));
        return task;
    }

    @Transactional
    public void setStatus(long id, boolean completed) {
        Task task = activeForUpdate(id);
        if (task.isCompleted() != completed) {
            String previous = snapshot(task);
            task.setCompleted(completed);
            history.save(new TaskHistory(task, previous, snapshot(task)));
        }
    }

    @Transactional
    public void addSubTask(long id, String description) {
        Task task = activeForUpdate(id);
        String previous = snapshot(task);
        task.addSubTask(description);
        history.save(new TaskHistory(task, previous, snapshot(task)));
    }

    @Transactional
    public void setSubTaskStatus(long id, long subTaskId, boolean completed) {
        Task task = activeForUpdate(id);
        SubTask subTask = task.getSubTasks().stream()
                .filter(entry -> entry.getId() == subTaskId)
                .findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (subTask.isCompleted() != completed) {
            String previous = snapshot(task);
            subTask.setCompleted(completed);
            history.save(new TaskHistory(task, previous, snapshot(task)));
        }
    }

    @Transactional
    public void delete(long id) {
        Task task = activeForUpdate(id);
        history.save(new TaskHistory(task, snapshot(task), null));
        tasks.delete(task);
    }

    private Task activeForUpdate(long id) {
        return tasks.findForUpdate(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private String snapshot(Task task) {
        String steps = task.getSubTasks().stream()
                .map(step -> (step.isCompleted() ? "[выполнена] " : "[открыта] ") + step.getDescription())
                .collect(Collectors.joining("\n"));
        return """
                Название: %s
                Описание: %s
                Статус: %s
                Приоритет: %s
                Категория: %s
                Подзадачи: %s""".formatted(task.getTitle(), task.getDescription(),
                task.isCompleted() ? "Выполнена" : "Открыта", task.getPriority().getLabel(), task.getCategory(),
                steps.isEmpty() ? "—" : "\n" + steps);
    }
}
