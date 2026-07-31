package com.company.ems.dto;

import com.company.ems.entity.EmployeeStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

public record EmployeeInput(
        @NotBlank @Size(max = 30) String employeeCode,
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Pattern(regexp = "^\\+?[0-9 -]{8,20}$") String phoneNumber,
        @NotNull @Positive BigDecimal salary,
        @NotNull LocalDate joiningDate,
        EmployeeStatus status,
        @NotNull Long departmentId,
        @NotNull @Valid AddressInput address,
        Set<Long> projectIds,
        Set<Long> roleIds
) {
}
