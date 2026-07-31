package com.company.ems.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ProjectInput(
        @NotBlank @Size(max = 30) String projectCode,
        @NotBlank @Size(max = 150) String projectName,
        @NotNull LocalDate startDate,
        LocalDate endDate,
        @NotNull @Positive BigDecimal budget
) {
}
