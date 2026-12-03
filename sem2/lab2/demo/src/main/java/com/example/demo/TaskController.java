package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class TaskController {

    private final TaskService taskService;

    @Autowired
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // ВАРИАНТ 5: Поиск по названию и описанию задач
    @GetMapping("/")
    public String index(@RequestParam(required = false) String search, Model model) {
        List<Task> tasks = taskService.getAllTasks();

        // Если в строке поиска что-то ввели — фильтруем список
        if (search != null && !search.trim().isEmpty()) {
            String query = search.trim().toLowerCase();
            tasks = tasks.stream()
                    .filter(t -> (t.getTitle() != null && t.getTitle().toLowerCase().contains(query))
                              || (t.getDescription() != null && t.getDescription().toLowerCase().contains(query)))
                    .collect(Collectors.toList());
        }

        model.addAttribute("tasks", tasks);
        model.addAttribute("search", search); // сохраняем текст в строке поиска
        return "index";
    }

    @PostMapping("/addTask")
    public String addTask(@ModelAttribute Task task) {
        taskService.addTask(task);
        return "redirect:/";
    }

    @GetMapping("/deleteTask/{id}")
    public String deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return "redirect:/";
    }

    @PostMapping("/updateTask/{id}")
    public String updateTask(@PathVariable Long id, @RequestParam boolean completed) {
        for (Task task : taskService.getAllTasks()) {
            if (task.getId().equals(id)) {
                task.setCompleted(completed);
                break;
            }
        }
        return "redirect:/";
    }
}