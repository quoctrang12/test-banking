package com.bank.customer.data.mapper;

import com.bank.common.model.dto.customer.CustomerDto;
import com.bank.customer.model.vo.CustomerVo;
import com.bank.customer.data.entity.CustomerEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CustomerMapper {

    @Mapping(target = "customerTypeId", source = "customerType.id")
    @Mapping(target = "customerTypeName", source = "customerType.name")
    CustomerDto toDto(CustomerEntity entity);

    @Mapping(target = "customerTypeId", source = "customerType.id")
    @Mapping(target = "customerTypeName", source = "customerType.name")
    @Mapping(target = "user", ignore = true)
    CustomerVo toVo(CustomerEntity entity);

    @Mapping(target = "customerType", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    CustomerEntity toEntity(CustomerDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "customerType", ignore = true)
    void updateEntity(@MappingTarget CustomerEntity entity, CustomerDto dto);
}
