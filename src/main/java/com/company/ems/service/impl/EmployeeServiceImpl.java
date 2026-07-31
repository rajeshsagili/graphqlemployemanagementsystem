package com.company.ems.service.impl;

import com.company.ems.config.CacheConfig;
import com.company.ems.dto.EmployeeFilterInput;
import com.company.ems.dto.EmployeeInput;
import com.company.ems.dto.EmployeePage;
import com.company.ems.dto.EmployeeResponse;
import com.company.ems.dto.EmployeeUpdateInput;
import com.company.ems.dto.SortInput;
import com.company.ems.entity.Address;
import com.company.ems.entity.Department;
import com.company.ems.entity.Employee;
import com.company.ems.entity.EmployeeStatus;
import com.company.ems.entity.Project;
import com.company.ems.entity.Role;
import com.company.ems.exception.DepartmentNotFoundException;
import com.company.ems.exception.DuplicateEmailException;
import com.company.ems.exception.EmployeeNotFoundException;
import com.company.ems.exception.ProjectNotFoundException;
import com.company.ems.exception.RoleNotFoundException;
import com.company.ems.exception.ValidationException;
import com.company.ems.mapper.AddressMapper;
import com.company.ems.mapper.EmployeeMapper;
import com.company.ems.repository.DepartmentRepository;
import com.company.ems.repository.EmployeeRepository;
import com.company.ems.repository.ProjectRepository;
import com.company.ems.repository.RoleRepository;
import com.company.ems.service.EmployeeService;
import com.company.ems.util.EmployeeSpecifications;
import com.company.ems.util.GraphQlPageUtils;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeServiceImpl.class);
    private static final Set<String> EMPLOYEE_SORT_FIELDS = Set.of(
            "id", "employeeCode", "firstName", "lastName", "email", "salary", "joiningDate", "status", "createdDate"
    );

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final ProjectRepository projectRepository;
    private final RoleRepository roleRepository;
    private final EmployeeMapper employeeMapper;
    private final AddressMapper addressMapper;

    @Override
    @Transactional(readOnly = true)
    public EmployeePage getAllEmployees(Integer page, Integer size, EmployeeFilterInput filter, SortInput sort) {
        Pageable pageable = GraphQlPageUtils.pageable(page, size, sort, EMPLOYEE_SORT_FIELDS, "id");
        Page<Employee> employees = employeeRepository.findAll(EmployeeSpecifications.from(filter), pageable);
        return new EmployeePage(
                employees.map(employeeMapper::toResponse).getContent(),
                GraphQlPageUtils.pageInfo(employees)
        );
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.EMPLOYEES, key = "#id")
    public EmployeeResponse getEmployeeById(Long id) {
        return employeeMapper.toResponse(requireEmployee(id));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.EMPLOYEES, key = "#email")
    public EmployeeResponse getEmployeeByEmail(String email) {
        Employee employee = employeeRepository.findByEmailAndDeletedFalse(email)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with email: " + email));
        return employeeMapper.toResponse(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getEmployeesByDepartment(Long departmentId) {
        if (!departmentRepository.existsById(departmentId)) {
            throw new DepartmentNotFoundException(departmentId);
        }
        return employeeRepository.findByDepartmentIdAndDeletedFalse(departmentId).stream()
                .map(employeeMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getEmployeesByStatus(EmployeeStatus status) {
        return employeeRepository.findByStatusAndDeletedFalse(status).stream()
                .map(employeeMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, List<EmployeeResponse>> getEmployeesGroupedByDepartmentIds(Collection<Long> departmentIds) {
        Set<Long> ids = sanitizeIds(departmentIds);
        Map<Long, List<EmployeeResponse>> result = emptyResult(ids);
        if (ids.isEmpty()) {
            return result;
        }
        employeeRepository.findByDepartmentIdInAndDeletedFalse(ids).forEach(employee ->
                result.computeIfAbsent(employee.getDepartment().getId(), ignored -> new ArrayList<>())
                        .add(employeeMapper.toResponse(employee))
        );
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, List<EmployeeResponse>> getEmployeesGroupedByProjectIds(Collection<Long> projectIds) {
        Set<Long> ids = sanitizeIds(projectIds);
        Map<Long, List<EmployeeResponse>> result = emptyResult(ids);
        if (ids.isEmpty()) {
            return result;
        }
        employeeRepository.findByProjectIds(ids).forEach(employee -> employee.getProjects().stream()
                .filter(project -> ids.contains(project.getId()))
                .forEach(project -> result.computeIfAbsent(project.getId(), ignored -> new ArrayList<>())
                        .add(employeeMapper.toResponse(employee))));
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, List<EmployeeResponse>> getEmployeesGroupedByRoleIds(Collection<Long> roleIds) {
        Set<Long> ids = sanitizeIds(roleIds);
        Map<Long, List<EmployeeResponse>> result = emptyResult(ids);
        if (ids.isEmpty()) {
            return result;
        }
        employeeRepository.findByRoleIds(ids).forEach(employee -> employee.getRoles().stream()
                .filter(role -> ids.contains(role.getId()))
                .forEach(role -> result.computeIfAbsent(role.getId(), ignored -> new ArrayList<>())
                        .add(employeeMapper.toResponse(employee))));
        return result;
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.EMPLOYEES, allEntries = true)
    public EmployeeResponse createEmployee(EmployeeInput input) {
        if (employeeRepository.existsByEmailAndDeletedFalse(input.email())) {
            throw new DuplicateEmailException(input.email());
        }
        validateSalary(input.salary());

        Employee employee = new Employee();
        employee.setEmployeeCode(input.employeeCode());
        employee.setFirstName(input.firstName());
        employee.setLastName(input.lastName());
        employee.setEmail(input.email());
        employee.setPhoneNumber(input.phoneNumber());
        employee.setSalary(input.salary());
        employee.setJoiningDate(input.joiningDate());
        employee.setStatus(input.status() == null ? EmployeeStatus.ACTIVE : input.status());
        employee.setDepartment(requireDepartment(input.departmentId()));
        employee.setAddress(addressMapper.toEntity(input.address()));
        employee.setProjects(resolveProjects(input.projectIds()));
        employee.setRoles(resolveRoles(input.roleIds()));

        Employee saved = employeeRepository.save(employee);
        log.info("Created employee {} ({})", saved.getEmployeeCode(), saved.getEmail());
        return employeeMapper.toResponse(saved);
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.EMPLOYEES, allEntries = true)
    public EmployeeResponse updateEmployee(Long id, EmployeeUpdateInput input) {
        Employee employee = requireEmployee(id);

        if (input.email() != null && !employee.getEmail().equalsIgnoreCase(input.email())
                && employeeRepository.existsByEmailAndDeletedFalse(input.email())) {
            throw new DuplicateEmailException(input.email());
        }
        if (input.salary() != null) {
            validateSalary(input.salary());
        }

        if (input.employeeCode() != null) {
            employee.setEmployeeCode(input.employeeCode());
        }
        if (input.firstName() != null) {
            employee.setFirstName(input.firstName());
        }
        if (input.lastName() != null) {
            employee.setLastName(input.lastName());
        }
        if (input.email() != null) {
            employee.setEmail(input.email());
        }
        if (input.phoneNumber() != null) {
            employee.setPhoneNumber(input.phoneNumber());
        }
        if (input.salary() != null) {
            employee.setSalary(input.salary());
        }
        if (input.joiningDate() != null) {
            employee.setJoiningDate(input.joiningDate());
        }
        if (input.status() != null) {
            employee.setStatus(input.status());
        }
        if (input.departmentId() != null) {
            employee.setDepartment(requireDepartment(input.departmentId()));
        }
        if (input.address() != null) {
            if (employee.getAddress() == null) {
                employee.setAddress(addressMapper.toEntity(input.address()));
            } else {
                addressMapper.updateEntity(input.address(), employee.getAddress());
            }
        }
        if (input.projectIds() != null) {
            employee.getProjects().clear();
            employee.getProjects().addAll(resolveProjects(input.projectIds()));
        }
        if (input.roleIds() != null) {
            employee.getRoles().clear();
            employee.getRoles().addAll(resolveRoles(input.roleIds()));
        }

        Employee saved = employeeRepository.save(employee);
        log.info("Updated employee {} ({})", saved.getEmployeeCode(), saved.getEmail());
        return employeeMapper.toResponse(saved);
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.EMPLOYEES, allEntries = true)
    public boolean deleteEmployee(Long id) {
        Employee employee = requireEmployee(id);
        employeeRepository.delete(employee);
        log.info("Soft deleted employee {} ({})", employee.getEmployeeCode(), employee.getEmail());
        return true;
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.EMPLOYEES, allEntries = true)
    public EmployeeResponse assignProjectToEmployee(Long employeeId, Long projectId) {
        Employee employee = requireEmployee(employeeId);
        Project project = requireProject(projectId);
        employee.getProjects().add(project);
        log.info("Assigned project {} to employee {}", project.getProjectCode(), employee.getEmployeeCode());
        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.EMPLOYEES, allEntries = true)
    public EmployeeResponse removeProjectFromEmployee(Long employeeId, Long projectId) {
        Employee employee = requireEmployee(employeeId);
        Project project = requireProject(projectId);
        employee.getProjects().removeIf(existing -> existing.getId().equals(project.getId()));
        log.info("Removed project {} from employee {}", project.getProjectCode(), employee.getEmployeeCode());
        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.EMPLOYEES, allEntries = true)
    public EmployeeResponse assignRoleToEmployee(Long employeeId, Long roleId) {
        Employee employee = requireEmployee(employeeId);
        Role role = requireRole(roleId);
        employee.getRoles().add(role);
        log.info("Assigned role {} to employee {}", role.getRoleCode(), employee.getEmployeeCode());
        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.EMPLOYEES, allEntries = true)
    public EmployeeResponse removeRoleFromEmployee(Long employeeId, Long roleId) {
        Employee employee = requireEmployee(employeeId);
        Role role = requireRole(roleId);
        employee.getRoles().removeIf(existing -> existing.getId().equals(role.getId()));
        log.info("Removed role {} from employee {}", role.getRoleCode(), employee.getEmployeeCode());
        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.EMPLOYEES, allEntries = true)
    public EmployeeResponse changeEmployeeStatus(Long employeeId, EmployeeStatus status) {
        Employee employee = requireEmployee(employeeId);
        employee.setStatus(status);
        log.info("Changed employee {} status to {}", employee.getEmployeeCode(), status);
        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.EMPLOYEES, allEntries = true)
    public EmployeeResponse updateEmployeeSalary(Long employeeId, BigDecimal salary) {
        validateSalary(salary);
        Employee employee = requireEmployee(employeeId);
        employee.setSalary(salary);
        log.info("Updated employee {} salary", employee.getEmployeeCode());
        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    private Employee requireEmployee(Long id) {
        return employeeRepository.findWithAssociationsById(id)
                .orElseGet(() -> employeeRepository.findById(id).orElseThrow(() -> new EmployeeNotFoundException(id)));
    }

    private Department requireDepartment(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new DepartmentNotFoundException(id));
    }

    private Project requireProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
    }

    private Role requireRole(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new RoleNotFoundException(id));
    }

    private Set<Project> resolveProjects(Set<Long> projectIds) {
        Set<Long> ids = sanitizeIds(projectIds);
        if (ids.isEmpty()) {
            return new HashSet<>();
        }
        List<Project> projects = projectRepository.findAllById(ids);
        if (projects.size() != ids.size()) {
            Set<Long> foundIds = projects.stream().map(Project::getId).collect(java.util.stream.Collectors.toSet());
            ids.stream()
                    .filter(id -> !foundIds.contains(id))
                    .findFirst()
                    .ifPresent(missingId -> {
                        throw new ProjectNotFoundException(missingId);
                    });
        }
        return new HashSet<>(projects);
    }

    private Set<Role> resolveRoles(Set<Long> roleIds) {
        Set<Long> ids = sanitizeIds(roleIds);
        if (ids.isEmpty()) {
            return new HashSet<>();
        }
        List<Role> roles = roleRepository.findAllById(ids);
        if (roles.size() != ids.size()) {
            Set<Long> foundIds = roles.stream().map(Role::getId).collect(java.util.stream.Collectors.toSet());
            ids.stream()
                    .filter(id -> !foundIds.contains(id))
                    .findFirst()
                    .ifPresent(missingId -> {
                        throw new RoleNotFoundException(missingId);
                    });
        }
        return new HashSet<>(roles);
    }

    private void validateSalary(BigDecimal salary) {
        if (salary == null || salary.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Salary must be greater than zero");
        }
    }

    private Set<Long> sanitizeIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Set.of();
        }
        return ids.stream()
                .filter(java.util.Objects::nonNull)
                .collect(java.util.stream.Collectors.toCollection(HashSet::new));
    }

    private Map<Long, List<EmployeeResponse>> emptyResult(Set<Long> ids) {
        Map<Long, List<EmployeeResponse>> result = new HashMap<>();
        ids.forEach(id -> result.put(id, new ArrayList<>()));
        return result;
    }
}
