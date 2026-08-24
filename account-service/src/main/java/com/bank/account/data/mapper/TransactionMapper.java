package com.bank.account.data.mapper;

import com.bank.account.data.entity.TransactionEntity;
import com.bank.account.model.vo.TransactionVo;
import com.bank.common.model.dto.account.TransactionDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TransactionMapper {

    TransactionDto toDto(TransactionEntity entity);

    @Mapping(target = "account", ignore = true)
    TransactionVo toVo(TransactionEntity entity);
}
