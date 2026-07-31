package com.company.ems.dto;

import java.util.List;

public record EmployeePage(
        List<EmployeeResponse> content,
        PageInfo pageInfo
) {
}
