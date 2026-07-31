package com.company.ems.repository;

import com.company.ems.entity.Employee;
import com.company.ems.entity.EmployeeStatus;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeeRepository extends JpaRepository<Employee, Long>, JpaSpecificationExecutor<Employee> {

    @EntityGraph(attributePaths = {"department", "address", "projects", "roles"})
    Optional<Employee> findByEmailAndDeletedFalse(String email);

    @EntityGraph(attributePaths = {"department", "address", "projects", "roles"})
    @Query("select e from Employee e where e.id = :id and e.deleted = false")
    Optional<Employee> findWithAssociationsById(@Param("id") Long id);

    @Override
    @EntityGraph(attributePaths = {"department", "address"})
    Page<Employee> findAll(Specification<Employee> specification, Pageable pageable);

    boolean existsByEmailAndDeletedFalse(String email);

    boolean existsByDepartmentIdAndDeletedFalse(Long departmentId);

    List<Employee> findByDepartmentIdAndDeletedFalse(Long departmentId);

    List<Employee> findByDepartmentIdInAndDeletedFalse(Collection<Long> departmentIds);

    List<Employee> findByStatusAndDeletedFalse(EmployeeStatus status);

    @Query("select distinct e from Employee e join e.projects p where p.id = :projectId and e.deleted = false")
    List<Employee> findByProjectId(@Param("projectId") Long projectId);

    @Query("select distinct e from Employee e join e.roles r where r.id = :roleId and e.deleted = false")
    List<Employee> findByRoleId(@Param("roleId") Long roleId);

    @Query("select distinct e from Employee e join e.projects p where p.id in :projectIds and e.deleted = false")
    List<Employee> findByProjectIds(@Param("projectIds") Collection<Long> projectIds);

    @Query("select distinct e from Employee e join e.roles r where r.id in :roleIds and e.deleted = false")
    List<Employee> findByRoleIds(@Param("roleIds") Collection<Long> roleIds);

    @Query(
            value = """
                    select case when count(*) > 0 then true else false end
                    from employee_projects ep
                    join employees e on e.id = ep.employee_id
                    where ep.project_id = :projectId and e.deleted = false
                    """,
            nativeQuery = true
    )
    boolean existsActiveAssignmentToProject(@Param("projectId") Long projectId);

    @Query(
            value = """
                    select case when count(*) > 0 then true else false end
                    from employee_roles er
                    join employees e on e.id = er.employee_id
                    where er.role_id = :roleId and e.deleted = false
                    """,
            nativeQuery = true
    )
    boolean existsActiveAssignmentToRole(@Param("roleId") Long roleId);
}
