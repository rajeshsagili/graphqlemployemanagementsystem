package com.company.ems.controller;

import com.company.ems.dto.AuthPayload;
import com.company.ems.dto.LoginInput;
import com.company.ems.dto.RegisterInput;
import com.company.ems.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;

@Controller
@Validated
@RequiredArgsConstructor
public class AuthGraphQlController {

    private static final Logger log = LoggerFactory.getLogger(AuthGraphQlController.class);

    private final AuthService authService;

    @MutationMapping
    public AuthPayload login(@Argument @Valid LoginInput input) {
        log.info("GraphQL login request for {}", input.usernameOrEmail());
        return authService.login(input);
    }

    @MutationMapping
    public AuthPayload register(@Argument @Valid RegisterInput input) {
        log.info("GraphQL registration request for {}", input.username());
        return authService.register(input);
    }
}
