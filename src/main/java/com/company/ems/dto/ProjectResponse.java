package com.company.ems.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProjectResponse(
        Long id,
        String projectCode,
        String projectName,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal budget
) {
}
