package be.kdg.prog5.presentation.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {
    @GetMapping("/")
    public String home() {
        return "redirect:/astronauts";
    }

    @GetMapping("/login")
    public String showLogin() {
        return "login";
    }
}
