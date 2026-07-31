package com.company.ems.dto;

public record AddressResponse(
        Long id,
        String houseNumber,
        String street,
        String city,
        String state,
        String country,
        String zipCode
) {
}
