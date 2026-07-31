package com.company.ems.controller;

import com.company.ems.dto.EmployeeFilterInput;
import com.company.ems.dto.EmployeeInput;
import com.company.ems.dto.EmployeePage;
import com.company.ems.dto.EmployeeResponse;
import com.company.ems.dto.EmployeeUpdateInput;
import com.company.ems.dto.SortInput;
import com.company.ems.entity.EmployeeStatus;
import com.company.ems.graphql.EmployeeEventPublisher;
import com.company.ems.service.EmployeeService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.graphql.data.method.annotation.SubscriptionMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import reactor.core.publisher.Flux;

@Controller
@Validated
@RequiredArgsConstructor
public class EmployeeGraphQlController {

    private static final Logger log = LoggerFactory.getLogger(EmployeeGraphQlController.class);

    private final EmployeeService employeeService;
    private final EmployeeEventPublisher employeeEventPublisher;

    @QueryMapping
    public EmployeePage getAllEmployees(
            @Argument Integer page,
            @Argument Integer size,
            @Argument EmployeeFilterInput filter,
            @Argument SortInput sort
    ) {
        log.debug("GraphQL getAllEmployees request page={} size={}", page, size);
        return employeeService.getAllEmployees(page, size, filter, sort);
    }

    @QueryMapping
    public EmployeeResponse getEmployeeById(@Argument Long id) {
        log.debug("GraphQL getEmployeeById request id={}", id);
        return employeeService.getEmployeeById(id);
    }

    @QueryMapping
    public EmployeeResponse getEmployeeByEmail(@Argument String email) {
        log.debug("GraphQL getEmployeeByEmail request email={}", email);
        return employeeService.getEmployeeByEmail(email);
    }

    @QueryMapping
    public List<EmployeeResponse> getEmployeesByDepartment(@Argument Long departmentId) {
        return employeeService.getEmployeesByDepartment(departmentId);
    }

    @QueryMapping
    public List<EmployeeResponse> getEmployeesByStatus(@Argument EmployeeStatus status) {
        return employeeService.getEmployeesByStatus(status);
    }

    @MutationMapping
    @PreAuthorize("isAuthenticated()")
    public EmployeeResponse createEmployee(@Argument @Valid EmployeeInput input) {
        EmployeeResponse response = employeeService.createEmployee(input);
        employeeEventPublisher.publish(response);
        return response;
    }

    @MutationMapping
    @PreAuthorize("isAuthenticated()")
    public EmployeeResponse updateEmployee(@Argument Long id, @Argument @Valid EmployeeUpdateInput input) {
        EmployeeResponse response = employeeService.updateEmployee(id, input);
        employeeEventPublisher.publish(response);
        return response;
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Boolean deleteEmployee(@Argument Long id) {
        return employeeService.deleteEmployee(id);
    }

    @MutationMapping
    @PreAuthorize("isAuthenticated()")
    public EmployeeResponse assignProjectToEmployee(@Argument Long employeeId, @Argument Long projectId) {
        EmployeeResponse response = employeeService.assignProjectToEmployee(employeeId, projectId);
        employeeEventPublisher.publish(response);
        return response;
    }

    @MutationMapping
    @PreAuthorize("isAuthenticated()")
    public EmployeeResponse removeProjectFromEmployee(@Argument Long employeeId, @Argument Long projectId) {
        EmployeeResponse response = employeeService.removeProjectFromEmployee(employeeId, projectId);
        employeeEventPublisher.publish(response);
        return response;
    }

    @MutationMapping
    @PreAuthorize("isAuthenticated()")
    public EmployeeResponse assignRoleToEmployee(@Argument Long employeeId, @Argument Long roleId) {
        EmployeeResponse response = employeeService.assignRoleToEmployee(employeeId, roleId);
        employeeEventPublisher.publish(response);
        return response;
    }

    @MutationMapping
    @PreAuthorize("isAuthenticated()")
    public EmployeeResponse removeRoleFromEmployee(@Argument Long employeeId, @Argument Long roleId) {
        EmployeeResponse response = employeeService.removeRoleFromEmployee(employeeId, roleId);
        employeeEventPublisher.publish(response);
        return response;
    }

    @MutationMapping
    @PreAuthorize("isAuthenticated()")
    public EmployeeResponse changeEmployeeStatus(@Argument Long employeeId, @Argument EmployeeStatus status) {
        EmployeeResponse response = employeeService.changeEmployeeStatus(employeeId, status);
        employeeEventPublisher.publish(response);
        return response;
    }

    @MutationMapping
    @PreAuthorize("isAuthenticated()")
    public EmployeeResponse updateEmployeeSalary(@Argument Long employeeId, @Argument BigDecimal salary) {
        EmployeeResponse response = employeeService.updateEmployeeSalary(employeeId, salary);
        employeeEventPublisher.publish(response);
        return response;
    }

    @SchemaMapping(typeName = "Employee", field = "fullName")
    public String fullName(EmployeeResponse employee) {
        return employee.firstName() + " " + employee.lastName();
    }

    @SubscriptionMapping
    public Flux<EmployeeResponse> employeeEvents() {
        return employeeEventPublisher.events();
    }
}
