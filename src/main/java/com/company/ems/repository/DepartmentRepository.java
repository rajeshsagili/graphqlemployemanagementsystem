package com.company.ems.repository;

import com.company.ems.entity.Department;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    boolean existsByDepartmentCodeAndDeletedFalse(String departmentCode);

    List<Department> findAllByDeletedFalse();
}
