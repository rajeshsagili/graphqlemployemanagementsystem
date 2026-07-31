package com.company.ems.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AddressInput(
        @NotBlank @Size(max = 50) String houseNumber,
        @NotBlank @Size(max = 150) String street,
        @NotBlank @Size(max = 100) String city,
        @NotBlank @Size(max = 100) String state,
        @NotBlank @Size(max = 100) String country,
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9 -]{4,20}$") String zipCode
) {
}
