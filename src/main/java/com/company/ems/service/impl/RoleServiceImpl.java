package com.company.ems.service.impl;

import com.company.ems.config.CacheConfig;
import com.company.ems.dto.RoleInput;
import com.company.ems.dto.RoleResponse;
import com.company.ems.entity.Role;
import com.company.ems.exception.RoleNotFoundException;
import com.company.ems.exception.ValidationException;
import com.company.ems.mapper.RoleMapper;
import com.company.ems.repository.EmployeeRepository;
import com.company.ems.repository.RoleRepository;
import com.company.ems.service.RoleService;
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
public class RoleServiceImpl implements RoleService {

    private static final Logger log = LoggerFactory.getLogger(RoleServiceImpl.class);

    private final RoleRepository roleRepository;
    private final EmployeeRepository employeeRepository;
    private final RoleMapper roleMapper;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(CacheConfig.ROLES)
    public List<RoleResponse> getAllRoles() {
        return roleRepository.findAllByDeletedFalse().stream()
                .map(roleMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.ROLES, key = "#id")
    public RoleResponse getRoleById(Long id) {
        return roleMapper.toResponse(requireRole(id));
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.ROLES, allEntries = true)
    public RoleResponse createRole(RoleInput input) {
        validateRoleCode(input.roleCode());
        Role saved = roleRepository.save(roleMapper.toEntity(input));
        log.info("Created role {}", saved.getRoleCode());
        return roleMapper.toResponse(saved);
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.ROLES, allEntries = true)
    public RoleResponse updateRole(Long id, RoleInput input) {
        Role role = requireRole(id);
        if (!role.getRoleCode().equals(input.roleCode())
                && roleRepository.existsByRoleCodeAndDeletedFalse(input.roleCode())) {
            throw new ValidationException("Role code already exists: " + input.roleCode());
        }
        roleMapper.updateEntity(input, role);
        log.info("Updated role {}", role.getRoleCode());
        return roleMapper.toResponse(roleRepository.save(role));
    }

    @Override
    @Transactional
    @CacheEvict(value = {CacheConfig.ROLES, CacheConfig.EMPLOYEES}, allEntries = true)
    public boolean deleteRole(Long id) {
        Role role = requireRole(id);
        if (employeeRepository.existsActiveAssignmentToRole(id)) {
            throw new ValidationException("Role cannot be deleted while active employees are assigned");
        }
        roleRepository.delete(role);
        log.info("Soft deleted role {}", role.getRoleCode());
        return true;
    }

    private Role requireRole(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new RoleNotFoundException(id));
    }

    private void validateRoleCode(String roleCode) {
        if (roleRepository.existsByRoleCodeAndDeletedFalse(roleCode)) {
            throw new ValidationException("Role code already exists: " + roleCode);
        }
    }
}
