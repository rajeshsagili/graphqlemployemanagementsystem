package com.company.ems.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DepartmentInput(
        @NotBlank @Size(max = 30) String departmentCode,
        @NotBlank @Size(max = 150) String departmentName,
        @NotBlank @Size(max = 150) String location
) {
}
