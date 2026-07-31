package com.company.ems.controller;

import com.company.ems.dto.EmployeeResponse;
import com.company.ems.dto.ProjectInput;
import com.company.ems.dto.ProjectResponse;
import com.company.ems.service.EmployeeService;
import com.company.ems.service.ProjectService;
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
public class ProjectGraphQlController {

    private static final Logger log = LoggerFactory.getLogger(ProjectGraphQlController.class);

    private final ProjectService projectService;
    private final EmployeeService employeeService;

    @QueryMapping
    public List<ProjectResponse> getAllProjects() {
        log.debug("GraphQL getAllProjects request");
        return projectService.getAllProjects();
    }

    @QueryMapping
    public ProjectResponse getProjectById(@Argument Long id) {
        return projectService.getProjectById(id);
    }

    @MutationMapping
    @PreAuthorize("isAuthenticated()")
    public ProjectResponse createProject(@Argument @Valid ProjectInput input) {
        return projectService.createProject(input);
    }

    @MutationMapping
    @PreAuthorize("isAuthenticated()")
    public ProjectResponse updateProject(@Argument Long id, @Argument @Valid ProjectInput input) {
        return projectService.updateProject(id, input);
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Boolean deleteProject(@Argument Long id) {
        return projectService.deleteProject(id);
    }

    @BatchMapping(typeName = "Project", field = "employees")
    public Map<ProjectResponse, List<EmployeeResponse>> employees(List<ProjectResponse> projects) {
        Map<Long, List<EmployeeResponse>> employeesByProject =
                employeeService.getEmployeesGroupedByProjectIds(projects.stream().map(ProjectResponse::id).toList());
        return projects.stream()
                .collect(Collectors.toMap(project -> project, project -> employeesByProject.getOrDefault(project.id(), List.of())));
    }
}
