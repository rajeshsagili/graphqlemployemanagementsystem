package com.company.ems.dto;

public record RoleResponse(
        Long id,
        String roleCode,
        String roleName,
        String description
) {
}
