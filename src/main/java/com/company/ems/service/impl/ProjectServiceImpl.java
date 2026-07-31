package com.company.ems.service.impl;

import com.company.ems.config.CacheConfig;
import com.company.ems.dto.ProjectInput;
import com.company.ems.dto.ProjectResponse;
import com.company.ems.entity.Project;
import com.company.ems.exception.ProjectNotFoundException;
import com.company.ems.exception.ValidationException;
import com.company.ems.mapper.ProjectMapper;
import com.company.ems.repository.EmployeeRepository;
import com.company.ems.repository.ProjectRepository;
import com.company.ems.service.ProjectService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private static final Logger log = LoggerFactory.getLogger(ProjectServiceImpl.class);

    private final ProjectRepository projectRepository;
    private final EmployeeRepository employeeRepository;
    private final ProjectMapper projectMapper;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(CacheConfig.PROJECTS)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAllByDeletedFalse().stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.PROJECTS, key = "#id")
    public ProjectResponse getProjectById(Long id) {
        return projectMapper.toResponse(requireProject(id));
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.PROJECTS, allEntries = true)
    public ProjectResponse createProject(ProjectInput input) {
        validateDates(input);
        validateProjectCode(input.projectCode());
        Project saved = projectRepository.save(projectMapper.toEntity(input));
        log.info("Created project {}", saved.getProjectCode());
        return projectMapper.toResponse(saved);
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.PROJECTS, allEntries = true)
    public ProjectResponse updateProject(Long id, ProjectInput input) {
        validateDates(input);
        Project project = requireProject(id);
        if (!project.getProjectCode().equals(input.projectCode())
                && projectRepository.existsByProjectCodeAndDeletedFalse(input.projectCode())) {
            throw new ValidationException("Project code already exists: " + input.projectCode());
        }
        projectMapper.updateEntity(input, project);
        log.info("Updated project {}", project.getProjectCode());
        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    @CacheEvict(value = {CacheConfig.PROJECTS, CacheConfig.EMPLOYEES}, allEntries = true)
    public boolean deleteProject(Long id) {
        Project project = requireProject(id);
        if (employeeRepository.existsActiveAssignmentToProject(id)) {
            throw new ValidationException("Project cannot be deleted while active employees are assigned");
        }
        projectRepository.delete(project);
        log.info("Soft deleted project {}", project.getProjectCode());
        return true;
    }

    private Project requireProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
    }

    private void validateProjectCode(String projectCode) {
        if (projectRepository.existsByProjectCodeAndDeletedFalse(projectCode)) {
            throw new ValidationException("Project code already exists: " + projectCode);
        }
    }

    private void validateDates(ProjectInput input) {
        if (input.endDate() != null && input.endDate().isBefore(input.startDate())) {
            throw new ValidationException("Project end date cannot be before start date");
        }
    }
}
