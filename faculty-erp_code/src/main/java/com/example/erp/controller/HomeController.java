package com.example.erp.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    @GetMapping("/") public String root() { return "redirect:/home"; }
    @GetMapping("/login") public String login() { return "login"; }
    @GetMapping("/denied") public String denied() { return "denied"; }

    @GetMapping("/home")
    public String home(Authentication auth) {
        if (auth == null) return "redirect:/login";
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return admin ? "redirect:/admin/faculty" : "redirect:/faculty/me";
    }
}
