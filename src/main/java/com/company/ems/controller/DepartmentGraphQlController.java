package com.company.ems.controller;

import com.company.ems.dto.DepartmentInput;
import com.company.ems.dto.DepartmentResponse;
import com.company.ems.dto.EmployeeResponse;
import com.company.ems.service.DepartmentService;
import com.company.ems.service.EmployeeService;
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
public class DepartmentGraphQlController {

    private static final Logger log = LoggerFactory.getLogger(DepartmentGraphQlController.class);

    private final DepartmentService departmentService;
    private final EmployeeService employeeService;

    @QueryMapping
    public List<DepartmentResponse> getAllDepartments() {
        log.debug("GraphQL getAllDepartments request");
        return departmentService.getAllDepartments();
    }

    @QueryMapping
    public DepartmentResponse getDepartmentById(@Argument Long id) {
        log.debug("GraphQL getDepartmentById request id={}", id);
        return departmentService.getDepartmentById(id);
    }

    @MutationMapping
    @PreAuthorize("isAuthenticated()")
    public DepartmentResponse createDepartment(@Argument @Valid DepartmentInput input) {
        return departmentService.createDepartment(input);
    }

    @MutationMapping
    @PreAuthorize("isAuthenticated()")
    public DepartmentResponse updateDepartment(@Argument Long id, @Argument @Valid DepartmentInput input) {
        return departmentService.updateDepartment(id, input);
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Boolean deleteDepartment(@Argument Long id) {
        return departmentService.deleteDepartment(id);
    }

    @BatchMapping(typeName = "Department", field = "employees")
    public Map<DepartmentResponse, List<EmployeeResponse>> employees(List<DepartmentResponse> departments) {
        Map<Long, List<EmployeeResponse>> employeesByDepartment =
                employeeService.getEmployeesGroupedByDepartmentIds(departments.stream().map(DepartmentResponse::id).toList());
        return departments.stream()
                .collect(Collectors.toMap(department -> department, department -> employeesByDepartment.getOrDefault(department.id(), List.of())));
    }
}
