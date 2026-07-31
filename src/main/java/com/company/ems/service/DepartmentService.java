package com.company.ems.service;

import com.company.ems.dto.DepartmentInput;
import com.company.ems.dto.DepartmentResponse;
import java.util.List;

public interface DepartmentService {

    List<DepartmentResponse> getAllDepartments();

    DepartmentResponse getDepartmentById(Long id);

    DepartmentResponse createDepartment(DepartmentInput input);

    DepartmentResponse updateDepartment(Long id, DepartmentInput input);

    boolean deleteDepartment(Long id);
}
