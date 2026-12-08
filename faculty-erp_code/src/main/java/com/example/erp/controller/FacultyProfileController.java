package com.example.erp.controller;

import com.example.erp.entity.Employee;
import com.example.erp.service.FacultyService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/** Normal-user (faculty) role: read-only view of own profile. */
@Controller
@RequestMapping("/faculty")
public class FacultyProfileController {
    private final FacultyService service;
    public FacultyProfileController(FacultyService service) { this.service = service; }

    @GetMapping("/me")
    public String me(@AuthenticationPrincipal OidcUser user, Model m) {
        Employee e = service.getByEmail(user.getEmail().toLowerCase());
        m.addAttribute("employee", e);
        m.addAttribute("courses", service.coursesOf(e.getEmployeeId()));
        return "faculty/me";
    }
}
