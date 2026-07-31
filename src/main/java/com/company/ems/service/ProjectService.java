package com.company.ems.service;

import com.company.ems.dto.ProjectInput;
import com.company.ems.dto.ProjectResponse;
import java.util.List;

public interface ProjectService {

    List<ProjectResponse> getAllProjects();

    ProjectResponse getProjectById(Long id);

    ProjectResponse createProject(ProjectInput input);

    ProjectResponse updateProject(Long id, ProjectInput input);

    boolean deleteProject(Long id);
}
