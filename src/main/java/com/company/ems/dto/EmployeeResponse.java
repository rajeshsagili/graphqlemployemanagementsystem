package com.company.ems.dto;

import com.company.ems.entity.EmployeeStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;

public record EmployeeResponse(
        Long id,
        String employeeCode,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        BigDecimal salary,
        LocalDate joiningDate,
        EmployeeStatus status,
        DepartmentResponse department,
        AddressResponse address,
        Set<ProjectResponse> projects,
        Set<RoleResponse> roles,
        String createdBy,
        Instant createdDate,
        String updatedBy,
        Instant updatedDate
) {
}
