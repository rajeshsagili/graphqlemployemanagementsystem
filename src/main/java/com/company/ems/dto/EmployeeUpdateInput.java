package com.company.ems.dto;

import com.company.ems.entity.EmployeeStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

public record EmployeeUpdateInput(
        @Size(max = 30) String employeeCode,
        @Size(max = 100) String firstName,
        @Size(max = 100) String lastName,
        @Email @Size(max = 150) String email,
        @Pattern(regexp = "^\\+?[0-9 -]{8,20}$") String phoneNumber,
        @Positive BigDecimal salary,
        LocalDate joiningDate,
        EmployeeStatus status,
        Long departmentId,
        @Valid AddressInput address,
        Set<Long> projectIds,
        Set<Long> roleIds
) {
}
