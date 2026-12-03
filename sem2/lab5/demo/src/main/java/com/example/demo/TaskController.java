package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/")
public class TaskController {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TaskHistoryRepository taskHistoryRepository;

    // Главная страница с поиском
    @GetMapping("/")
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public String index(@RequestParam(required = false) String search, Model model) {
        List<Task> tasks = taskRepository.findAll();

        if (search != null && !search.trim().isEmpty()) {
            String query = search.trim().toLowerCase();
            tasks = tasks.stream()
                    .filter(t -> (t.getTitle() != null && t.getTitle().toLowerCase().contains(query))
                              || (t.getDescription() != null && t.getDescription().toLowerCase().contains(query)))
                    .collect(Collectors.toList());
        }

        model.addAttribute("tasks", tasks);
        model.addAttribute("search", search);
        return "index";
    }

    // Добавление задачи в БД
    @PostMapping("/addTask")
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public String addTask(@ModelAttribute Task task) {
        taskRepository.save(task);
        return "redirect:/";
    }

    // Обновление статуса + ВАРИАНТ 5: Запись факта изменения в task_history
    @PostMapping("/updateTask/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public String updateTask(@PathVariable Long id, @RequestParam boolean completed) {
        Task task = taskRepository.findById(id).orElseThrow();
        
        String oldState = task.isCompleted() ? "Completed" : "Pending";
        String newState = completed ? "Completed" : "Pending";

        // Меняем статус задачи и сохраняем в БД
        task.setCompleted(completed);
        taskRepository.save(task);

        // ВАРИАНТ 5: Фиксируем изменение в истории
        TaskHistory history = new TaskHistory(LocalDateTime.now(), oldState, newState, task.getId());
        taskHistoryRepository.save(history);

        return "redirect:/";
    }

    // Удаление задачи (только ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/deleteTask/{id}")
    public String deleteTask(@PathVariable Long id) {
        taskRepository.deleteById(id);
        return "redirect:/";
    }

    // REST API для клиентов (Swing и Android)
    @GetMapping("/api")
    @ResponseBody
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public ResponseEntity<List<Task>> getAllTasks() {
        return ResponseEntity.ok(taskRepository.findAll());
    }
}