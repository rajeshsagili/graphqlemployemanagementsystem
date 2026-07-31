package com.company.ems.repository;

import com.company.ems.entity.Project;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    boolean existsByProjectCodeAndDeletedFalse(String projectCode);

    List<Project> findAllByDeletedFalse();
}
