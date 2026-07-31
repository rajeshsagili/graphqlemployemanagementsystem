package com.company.ems.dto;

public record DepartmentResponse(
        Long id,
        String departmentCode,
        String departmentName,
        String location
) {
}
