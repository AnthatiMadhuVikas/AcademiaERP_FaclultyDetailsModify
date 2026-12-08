package com.example.erp.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter @Setter
public class FacultyEditForm {
    @NotBlank(message = "Employee id is required")
    @Pattern(regexp = "^EMP[0-9]{4,6}$", message = "Format: EMP followed by 4-6 digits (e.g. EMP1001)")
    private String employeeId;

    @NotBlank @Size(max = 50) @Pattern(regexp = "^[\\p{L} .'-]*$", message = "Letters only")
    private String firstName;

    @NotBlank @Size(max = 50) @Pattern(regexp = "^[\\p{L} .'-]*$", message = "Letters only")
    private String lastName;

    @NotBlank @Email @Size(max = 100)
    private String email;

    @NotBlank @Pattern(regexp = "Professor|Associate Professor|Assistant Professor|Adjunct Faculty", message = "Choose a valid title")
    private String title;

    @NotEmpty(message = "Select at least one course")
    private List<Long> courseIds;
}
