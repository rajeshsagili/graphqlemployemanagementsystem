package com.company.ems.mapper;

import com.company.ems.dto.AddressInput;
import com.company.ems.dto.AddressResponse;
import com.company.ems.entity.Address;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AddressMapper {

    AddressResponse toResponse(Address address);

    Address toEntity(AddressInput input);

    @BeanMapping(nullValuePropertyMappingStrategy = org.mapstruct.NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(AddressInput input, @MappingTarget Address address);
}
