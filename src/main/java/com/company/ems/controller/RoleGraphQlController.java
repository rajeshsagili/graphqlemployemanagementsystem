package com.company.ems.controller;

import com.company.ems.dto.EmployeeResponse;
import com.company.ems.dto.RoleInput;
import com.company.ems.dto.RoleResponse;
import com.company.ems.service.EmployeeService;
import com.company.ems.service.RoleService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;

@Controller
@Validated
@RequiredArgsConstructor
public class RoleGraphQlController {

    private static final Logger log = LoggerFactory.getLogger(RoleGraphQlController.class);

    private final RoleService roleService;
    private final EmployeeService employeeService;

    @QueryMapping
    public List<RoleResponse> getAllRoles() {
        log.debug("GraphQL getAllRoles request");
        return roleService.getAllRoles();
    }

    @QueryMapping
    public RoleResponse getRoleById(@Argument Long id) {
        return roleService.getRoleById(id);
    }

    @MutationMapping
    @PreAuthorize("isAuthenticated()")
    public RoleResponse createRole(@Argument @Valid RoleInput input) {
        return roleService.createRole(input);
    }

    @MutationMapping
    @PreAuthorize("isAuthenticated()")
    public RoleResponse updateRole(@Argument Long id, @Argument @Valid RoleInput input) {
        return roleService.updateRole(id, input);
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Boolean deleteRole(@Argument Long id) {
        return roleService.deleteRole(id);
    }

    @BatchMapping(typeName = "Role", field = "employees")
    public Map<RoleResponse, List<EmployeeResponse>> employees(List<RoleResponse> roles) {
        Map<Long, List<EmployeeResponse>> employeesByRole =
                employeeService.getEmployeesGroupedByRoleIds(roles.stream().map(RoleResponse::id).toList());
        return roles.stream()
                .collect(Collectors.toMap(role -> role, role -> employeesByRole.getOrDefault(role.id(), List.of())));
    }
}
