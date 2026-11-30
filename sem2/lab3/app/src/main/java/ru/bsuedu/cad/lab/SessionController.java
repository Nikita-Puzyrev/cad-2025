package ru.bsuedu.cad.lab;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SessionController {
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String home(HttpServletRequest request) {
        return request.isUserInRole("CATALOG") ? "redirect:/catalog" : "redirect:/tasks";
    }
}
