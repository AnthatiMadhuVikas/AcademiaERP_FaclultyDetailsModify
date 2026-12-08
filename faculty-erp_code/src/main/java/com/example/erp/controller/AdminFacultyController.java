package com.example.erp.controller;

import com.example.erp.dto.FacultyEditForm;
import com.example.erp.entity.Employee;
import com.example.erp.exception.BusinessException;
import com.example.erp.service.FacultyService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

@Controller
@RequestMapping("/admin/faculty")
public class AdminFacultyController {
    private static final List<String> TITLES =
            List.of("Professor", "Associate Professor", "Assistant Professor", "Adjunct Faculty");

    private final FacultyService service;
    public AdminFacultyController(FacultyService service) { this.service = service; }

    @GetMapping
    public String list(Model m) {
        m.addAttribute("faculty", service.listFaculty());
        return "admin/faculty-list";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable String id, Model m) {
        Employee e = service.get(id);
        m.addAttribute("form", service.toForm(e));
        populate(m, e);
        return "admin/faculty-edit";
    }

    @PostMapping("/{id}/edit")
    public String save(@PathVariable String id,
                       @Valid @ModelAttribute("form") FacultyEditForm form, BindingResult br,
                       @RequestParam(value = "photo", required = false) MultipartFile photo,
                       Model m, RedirectAttributes ra) {
        if (!br.hasErrors()) {
            try {
                Employee saved = service.update(id, form, photo);
                ra.addFlashAttribute("success", "Updated " + saved.getFirstName() + " " + saved.getLastName()
                        + " (" + saved.getEmployeeId() + "). All referenced records were updated.");
                return "redirect:/admin/faculty";
            } catch (BusinessException ex) {
                br.reject("business", ex.getMessage());
            }
        }
        populate(m, service.get(id));          // re-show the form with errors: HTTP 200, never 500
        return "admin/faculty-edit";
    }

    private void populate(Model m, Employee e) {
        m.addAttribute("employee", e);
        m.addAttribute("allCourses", service.allCourses());
        m.addAttribute("titles", TITLES);
        m.addAttribute("assigned", service.coursesOf(e.getEmployeeId()));
        m.addAttribute("salaries", service.salariesOf(e.getEmployeeId()));
    }
}
