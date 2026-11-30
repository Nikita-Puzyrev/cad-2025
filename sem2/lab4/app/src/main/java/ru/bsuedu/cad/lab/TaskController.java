package ru.bsuedu.cad.lab;

import jakarta.servlet.http.HttpServletRequest;
import java.security.Principal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tasks")
public class TaskController {
    private final TaskService tasks;

    public TaskController(TaskService tasks) {
        this.tasks = tasks;
    }

    @GetMapping
    public String index(Model model, HttpServletRequest request, Principal user) {
        var entries = tasks.findAll();
        model.addAttribute("tasks", entries);
        model.addAttribute("openCount", entries.stream().filter(task -> !task.isCompleted()).count());
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("moderator", request.isUserInRole("MODERATOR"));
        model.addAttribute("username", user.getName());
        return "tasks";
    }

    @PostMapping
    public String add(@RequestParam String title, @RequestParam(defaultValue = "") String description,
                      @RequestParam(defaultValue = "NORMAL") Priority priority,
                      @RequestParam(defaultValue = "Общее") String category, Principal user,
                      RedirectAttributes feedback) {
        String name = title.strip();
        String detail = description.strip();
        String group = category.strip();
        if (name.isEmpty() || name.length() > 120 || detail.length() > 400 || group.isEmpty() || group.length() > 60) {
            feedback.addFlashAttribute("error", "Укажите название до 120 символов, описание до 400 и категорию до 60.");
            return "redirect:/tasks";
        }
        tasks.add(name, detail, priority, group, user.getName());
        feedback.addFlashAttribute("notice", "Задача добавлена.");
        return "redirect:/tasks";
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @PostMapping("/{id}/status")
    public String update(@PathVariable long id, @RequestParam boolean completed, RedirectAttributes feedback) {
        tasks.setStatus(id, completed);
        feedback.addFlashAttribute("notice", "Статус задачи обновлён.");
        return "redirect:/tasks";
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id, RedirectAttributes feedback) {
        tasks.delete(id);
        feedback.addFlashAttribute("notice", "Задача удалена.");
        return "redirect:/tasks";
    }

    @PostMapping("/{id}/subtasks")
    public String addSubTask(@PathVariable long id, @RequestParam String description, RedirectAttributes feedback) {
        String value = description.strip();
        if (value.isEmpty() || value.length() > 200) {
            feedback.addFlashAttribute("error", "Укажите описание подзадачи от 1 до 200 символов.");
            return "redirect:/tasks";
        }
        tasks.addSubTask(id, value);
        feedback.addFlashAttribute("notice", "Подзадача добавлена.");
        return "redirect:/tasks";
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @PostMapping("/{id}/subtasks/{subTaskId}/status")
    public String updateSubTask(@PathVariable long id, @PathVariable long subTaskId,
                                @RequestParam boolean completed, RedirectAttributes feedback) {
        tasks.setSubTaskStatus(id, subTaskId, completed);
        feedback.addFlashAttribute("notice", "Статус подзадачи обновлён.");
        return "redirect:/tasks";
    }
}
