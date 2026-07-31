package com.company.ems.service;

import com.company.ems.dto.EmployeeFilterInput;
import com.company.ems.dto.EmployeeInput;
import com.company.ems.dto.EmployeePage;
import com.company.ems.dto.EmployeeResponse;
import com.company.ems.dto.EmployeeUpdateInput;
import com.company.ems.dto.SortInput;
import com.company.ems.entity.EmployeeStatus;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface EmployeeService {

    EmployeePage getAllEmployees(Integer page, Integer size, EmployeeFilterInput filter, SortInput sort);

    EmployeeResponse getEmployeeById(Long id);

    EmployeeResponse getEmployeeByEmail(String email);

    List<EmployeeResponse> getEmployeesByDepartment(Long departmentId);

    List<EmployeeResponse> getEmployeesByStatus(EmployeeStatus status);

    Map<Long, List<EmployeeResponse>> getEmployeesGroupedByDepartmentIds(Collection<Long> departmentIds);

    Map<Long, List<EmployeeResponse>> getEmployeesGroupedByProjectIds(Collection<Long> projectIds);

    Map<Long, List<EmployeeResponse>> getEmployeesGroupedByRoleIds(Collection<Long> roleIds);

    EmployeeResponse createEmployee(EmployeeInput input);

    EmployeeResponse updateEmployee(Long id, EmployeeUpdateInput input);

    boolean deleteEmployee(Long id);

    EmployeeResponse assignProjectToEmployee(Long employeeId, Long projectId);

    EmployeeResponse removeProjectFromEmployee(Long employeeId, Long projectId);

    EmployeeResponse assignRoleToEmployee(Long employeeId, Long roleId);

    EmployeeResponse removeRoleFromEmployee(Long employeeId, Long roleId);

    EmployeeResponse changeEmployeeStatus(Long employeeId, EmployeeStatus status);

    EmployeeResponse updateEmployeeSalary(Long employeeId, BigDecimal salary);
}
