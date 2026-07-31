package com.company.ems.dto;

public record AuthPayload(
        String token,
        String tokenType,
        Long expiresIn,
        UserResponse user
) {
}
