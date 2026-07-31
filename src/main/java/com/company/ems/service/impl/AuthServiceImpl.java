package com.company.ems.service.impl;

import com.company.ems.dto.AuthPayload;
import com.company.ems.dto.LoginInput;
import com.company.ems.dto.RegisterInput;
import com.company.ems.dto.UserResponse;
import com.company.ems.exception.DuplicateEmailException;
import com.company.ems.exception.ValidationException;
import com.company.ems.repository.AuthUserRepository;
import com.company.ems.security.AuthUser;
import com.company.ems.security.JwtService;
import com.company.ems.security.SecurityRole;
import com.company.ems.service.AuthService;
import java.util.EnumSet;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final AuthUserRepository authUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Override
    @Transactional
    public AuthPayload register(RegisterInput input) {
        if (authUserRepository.existsByEmail(input.email())) {
            throw new DuplicateEmailException(input.email());
        }
        if (authUserRepository.existsByUsername(input.username())) {
            throw new ValidationException("Username is already registered: " + input.username());
        }

        AuthUser user = new AuthUser();
        user.setUsername(input.username());
        user.setEmail(input.email());
        user.setPassword(passwordEncoder.encode(input.password()));
        user.setEnabled(true);
        user.setRoles(resolveRegistrationRoles(input.roles()));

        AuthUser saved = authUserRepository.save(user);
        log.info("Registered application user {}", saved.getUsername());

        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(saved.getUsername())
                .password(saved.getPassword())
                .authorities(saved.getRoles().stream().map(role -> "ROLE_" + role.name()).toArray(String[]::new))
                .build();

        String token = jwtService.generateToken(userDetails);
        return new AuthPayload(token, "Bearer", jwtService.expiresInSeconds(), toResponse(saved));
    }

    @Override
    @Transactional(readOnly = true)
    public AuthPayload login(LoginInput input) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(input.usernameOrEmail(), input.password())
        );
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        AuthUser user = authUserRepository.findByUsernameOrEmail(userDetails.getUsername(), userDetails.getUsername())
                .orElseThrow(() -> new ValidationException("Authenticated user could not be loaded"));

        String token = jwtService.generateToken(userDetails);
        log.info("User {} logged in", user.getUsername());
        return new AuthPayload(token, "Bearer", jwtService.expiresInSeconds(), toResponse(user));
    }

    private Set<SecurityRole> resolveRegistrationRoles(Set<SecurityRole> requestedRoles) {
        if (requestedRoles == null || requestedRoles.isEmpty()) {
            return EnumSet.of(SecurityRole.EMPLOYEE);
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean admin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        if (!admin && requestedRoles.stream().anyMatch(role -> role != SecurityRole.EMPLOYEE)) {
            throw new ValidationException("Only administrators can register MANAGER or ADMIN users");
        }
        return EnumSet.copyOf(requestedRoles);
    }

    private UserResponse toResponse(AuthUser user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), Set.copyOf(user.getRoles()));
    }
}
