package com.company.ems.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RoleInput(
        @NotBlank @Size(max = 30) String roleCode,
        @NotBlank @Size(max = 100) String roleName,
        @Size(max = 500) String description
) {
}
