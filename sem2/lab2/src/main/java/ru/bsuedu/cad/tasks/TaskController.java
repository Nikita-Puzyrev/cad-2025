package ru.bsuedu.cad.tasks;

import java.time.LocalDate;
import java.util.NoSuchElementException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TaskController {
    private final TaskService tasks;

    public TaskController(TaskService tasks) { this.tasks = tasks; }

    @GetMapping("/")
    public String index(@RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("tasks", tasks.search(q));
        model.addAttribute("categories", tasks.categories());
        model.addAttribute("query", q);
        return "index";
    }

    @PostMapping("/addTask")
    public String add(@RequestParam String title, @RequestParam(defaultValue = "") String description,
                      @RequestParam String category,
                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
                      RedirectAttributes feedback) {
        return redirect(feedback, "Задача добавлена.", () -> tasks.add(title, description, category, dueDate));
    }

    @PostMapping("/categories")
    public String category(@RequestParam String name, RedirectAttributes feedback) {
        return redirect(feedback, "Категория добавлена.", () -> tasks.addCategory(name));
    }

    @PostMapping("/updateTask/{id}")
    public String update(@PathVariable long id, @RequestParam boolean completed, RedirectAttributes feedback) {
        return redirect(feedback, "Статус обновлён.", () -> tasks.changeStatus(id, completed));
    }

    @PostMapping("/tasks/{id}/comments")
    public String comment(@PathVariable long id, @RequestParam String text, RedirectAttributes feedback) {
        return redirect(feedback, "Комментарий добавлен.", () -> tasks.comment(id, text));
    }

    @GetMapping("/deleteTask/{id}")
    public String confirmDelete(@PathVariable long id, Model model) {
        model.addAttribute("task", tasks.task(id));
        return "confirm-delete";
    }

    @PostMapping("/deleteTask/{id}")
    public String delete(@PathVariable long id, RedirectAttributes feedback) {
        return redirect(feedback, "Задача удалена.", () -> tasks.delete(id));
    }

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound(NoSuchElementException error, Model model) {
        model.addAttribute("message", error.getMessage());
        return "not-found";
    }

    private String redirect(RedirectAttributes feedback, String notice, Runnable action) {
        try {
            action.run();
            feedback.addFlashAttribute("notice", notice);
        } catch (IllegalArgumentException error) {
            feedback.addFlashAttribute("error", error.getMessage());
        }
        return "redirect:/";
    }
}
