package ru.bsuedu.cad.lab;

import java.security.Principal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuditController {
    private final TaskHistoryRepository changes;
    private final LoginHistoryRepository logins;

    public AuditController(TaskHistoryRepository changes, LoginHistoryRepository logins) {
        this.changes = changes;
        this.logins = logins;
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @GetMapping("/tasks/history")
    public String index(Model model, Principal user) {
        model.addAttribute("username", user.getName());
        model.addAttribute("changes", changes.findTop50ByOrderByIdDesc());
        model.addAttribute("logins", logins.findTop50ByOrderByIdDesc());
        return "history";
    }
}
