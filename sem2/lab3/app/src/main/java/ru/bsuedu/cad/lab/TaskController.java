package ru.bsuedu.cad.lab;

import jakarta.servlet.http.HttpServletRequest;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tasks")
public class TaskController {
    private final TaskStore tasks;

    public TaskController(TaskStore tasks) {
        this.tasks = tasks;
    }

    @GetMapping
    public String index(Model model, HttpServletRequest request, Principal user) {
        var entries = tasks.findAll();
        model.addAttribute("tasks", entries);
        model.addAttribute("openCount", entries.stream().filter(task -> !task.completed()).count());
        model.addAttribute("moderator", request.isUserInRole("MODERATOR"));
        model.addAttribute("username", user.getName());
        return "tasks";
    }

    @PostMapping
    public String add(@RequestParam String title, @RequestParam(defaultValue = "") String description,
                      RedirectAttributes feedback) {
        String name = title.strip();
        String detail = description.strip();
        if (name.isEmpty() || name.length() > 120 || detail.length() > 400) {
            feedback.addFlashAttribute("error", "Укажите название от 1 до 120 символов и описание до 400 символов.");
            return "redirect:/tasks";
        }
        tasks.add(name, detail);
        feedback.addFlashAttribute("notice", "Задача добавлена.");
        return "redirect:/tasks";
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @PostMapping("/{id}/status")
    public String update(@PathVariable long id, @RequestParam boolean completed, RedirectAttributes feedback) {
        if (!tasks.update(id, completed)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        feedback.addFlashAttribute("notice", "Статус задачи обновлён.");
        return "redirect:/tasks";
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id, RedirectAttributes feedback) {
        if (!tasks.remove(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        feedback.addFlashAttribute("notice", "Задача удалена.");
        return "redirect:/tasks";
    }
}
