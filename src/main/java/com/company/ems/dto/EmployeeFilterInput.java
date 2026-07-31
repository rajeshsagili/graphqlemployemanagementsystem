package com.company.ems.dto;

import com.company.ems.entity.EmployeeStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeFilterInput(
        String search,
        Long departmentId,
        EmployeeStatus status,
        BigDecimal minSalary,
        BigDecimal maxSalary,
        LocalDate joinedAfter,
        LocalDate joinedBefore
) {
}
