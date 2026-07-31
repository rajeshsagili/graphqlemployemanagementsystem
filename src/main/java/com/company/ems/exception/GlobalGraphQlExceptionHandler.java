package com.company.ems.exception;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;

@ControllerAdvice
public class GlobalGraphQlExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalGraphQlExceptionHandler.class);

    @GraphQlExceptionHandler({
            EmployeeNotFoundException.class,
            DepartmentNotFoundException.class,
            ProjectNotFoundException.class,
            RoleNotFoundException.class
    })
    public GraphQLError handleNotFound(RuntimeException ex) {
        log.warn("GraphQL resource not found: {}", ex.getMessage());
        return error(ex, ErrorType.NOT_FOUND);
    }

    @GraphQlExceptionHandler({DuplicateEmailException.class, ValidationException.class})
    public GraphQLError handleBusiness(RuntimeException ex) {
        log.warn("GraphQL business validation failed: {}", ex.getMessage());
        return error(ex, ErrorType.BAD_REQUEST);
    }

    @GraphQlExceptionHandler({ConstraintViolationException.class, MethodArgumentNotValidException.class})
    public GraphQLError handleValidation(Exception ex) {
        log.warn("GraphQL bean validation failed: {}", ex.getMessage());
        return error(ex, ErrorType.BAD_REQUEST);
    }

    @GraphQlExceptionHandler(BadCredentialsException.class)
    public GraphQLError handleBadCredentials(BadCredentialsException ex) {
        log.warn("Invalid login attempt");
        return error(ex, ErrorType.UNAUTHORIZED);
    }

    @GraphQlExceptionHandler(AccessDeniedException.class)
    public GraphQLError handleAccessDenied(AccessDeniedException ex) {
        log.warn("GraphQL access denied: {}", ex.getMessage());
        return error(ex, ErrorType.FORBIDDEN);
    }

    @GraphQlExceptionHandler(Exception.class)
    public GraphQLError handleUnexpected(Exception ex) {
        log.error("Unhandled GraphQL exception", ex);
        return error(new RuntimeException("Internal server error"), ErrorType.INTERNAL_ERROR);
    }

    private GraphQLError error(Exception ex, ErrorType errorType) {
        return GraphqlErrorBuilder.newError()
                .message(ex.getMessage())
                .errorType(errorType)
                .build();
    }
}
