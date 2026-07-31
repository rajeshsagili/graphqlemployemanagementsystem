package com.company.ems.dto;

import com.company.ems.security.SecurityRole;
import java.util.Set;

public record UserResponse(
        Long id,
        String username,
        String email,
        Set<SecurityRole> roles
) {
}
