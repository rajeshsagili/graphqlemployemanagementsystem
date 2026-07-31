package com.company.ems.mapper;

import com.company.ems.dto.EmployeeResponse;
import com.company.ems.entity.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        uses = {AddressMapper.class, DepartmentMapper.class, ProjectMapper.class, RoleMapper.class},
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface EmployeeMapper {

    EmployeeResponse toResponse(Employee employee);
}
