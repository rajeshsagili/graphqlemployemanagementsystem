package com.company.ems.service;

import com.company.ems.dto.RoleInput;
import com.company.ems.dto.RoleResponse;
import java.util.List;

public interface RoleService {

    List<RoleResponse> getAllRoles();

    RoleResponse getRoleById(Long id);

    RoleResponse createRole(RoleInput input);

    RoleResponse updateRole(Long id, RoleInput input);

    boolean deleteRole(Long id);
}
