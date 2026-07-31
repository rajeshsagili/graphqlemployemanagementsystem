package com.company.ems.mapper;

import com.company.ems.dto.ProjectInput;
import com.company.ems.dto.ProjectResponse;
import com.company.ems.entity.Project;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProjectMapper {

    ProjectResponse toResponse(Project project);

    Project toEntity(ProjectInput input);

    @BeanMapping(nullValuePropertyMappingStrategy = org.mapstruct.NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(ProjectInput input, @MappingTarget Project project);
}
