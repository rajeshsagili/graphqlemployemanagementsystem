package com.company.ems.service.impl;

import com.company.ems.config.CacheConfig;
import com.company.ems.dto.DepartmentInput;
import com.company.ems.dto.DepartmentResponse;
import com.company.ems.entity.Department;
import com.company.ems.exception.DepartmentNotFoundException;
import com.company.ems.exception.ValidationException;
import com.company.ems.mapper.DepartmentMapper;
import com.company.ems.repository.DepartmentRepository;
import com.company.ems.repository.EmployeeRepository;
import com.company.ems.service.DepartmentService;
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
public class DepartmentServiceImpl implements DepartmentService {

    private static final Logger log = LoggerFactory.getLogger(DepartmentServiceImpl.class);

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final DepartmentMapper departmentMapper;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(CacheConfig.DEPARTMENTS)
    public List<DepartmentResponse> getAllDepartments() {
        return departmentRepository.findAllByDeletedFalse().stream()
                .map(departmentMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.DEPARTMENTS, key = "#id")
    public DepartmentResponse getDepartmentById(Long id) {
        return departmentMapper.toResponse(requireDepartment(id));
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.DEPARTMENTS, allEntries = true)
    public DepartmentResponse createDepartment(DepartmentInput input) {
        validateDepartmentCode(input.departmentCode());
        Department saved = departmentRepository.save(departmentMapper.toEntity(input));
        log.info("Created department {}", saved.getDepartmentCode());
        return departmentMapper.toResponse(saved);
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.DEPARTMENTS, allEntries = true)
    public DepartmentResponse updateDepartment(Long id, DepartmentInput input) {
        Department department = requireDepartment(id);
        if (!department.getDepartmentCode().equals(input.departmentCode())
                && departmentRepository.existsByDepartmentCodeAndDeletedFalse(input.departmentCode())) {
            throw new ValidationException("Department code already exists: " + input.departmentCode());
        }
        departmentMapper.updateEntity(input, department);
        log.info("Updated department {}", department.getDepartmentCode());
        return departmentMapper.toResponse(departmentRepository.save(department));
    }

    @Override
    @Transactional
    @CacheEvict(value = {CacheConfig.DEPARTMENTS, CacheConfig.EMPLOYEES}, allEntries = true)
    public boolean deleteDepartment(Long id) {
        Department department = requireDepartment(id);
        if (employeeRepository.existsByDepartmentIdAndDeletedFalse(id)) {
            throw new ValidationException("Department cannot be deleted while active employees are assigned");
        }
        departmentRepository.delete(department);
        log.info("Soft deleted department {}", department.getDepartmentCode());
        return true;
    }

    private Department requireDepartment(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new DepartmentNotFoundException(id));
    }

    private void validateDepartmentCode(String departmentCode) {
        if (departmentRepository.existsByDepartmentCodeAndDeletedFalse(departmentCode)) {
            throw new ValidationException("Department code already exists: " + departmentCode);
        }
    }
}
