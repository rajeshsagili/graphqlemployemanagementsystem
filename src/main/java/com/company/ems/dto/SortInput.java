package com.company.ems.dto;

public record SortInput(
        String field,
        SortDirection direction
) {
}
