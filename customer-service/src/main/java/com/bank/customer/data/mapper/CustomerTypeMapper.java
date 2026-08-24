package com.bank.customer.data.mapper;

import com.bank.common.model.dto.customer.CustomerTypeDto;
import com.bank.customer.data.entity.CustomerTypeEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CustomerTypeMapper {

    CustomerTypeDto toDto(CustomerTypeEntity entity);

    List<CustomerTypeDto> toDto(List<CustomerTypeEntity> entities);
}
