package com.company.ems.repository;

import com.company.ems.entity.Role;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {

    boolean existsByRoleCodeAndDeletedFalse(String roleCode);

    List<Role> findAllByDeletedFalse();
}
