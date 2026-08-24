package com.bank.account.data.mapper;

import com.bank.account.data.entity.AccountEntity;
import com.bank.account.model.vo.AccountVo;
import com.bank.common.model.dto.account.AccountDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AccountMapper {

    AccountDto toDto(AccountEntity entity);

    @Mapping(target = "customer", ignore = true)
    AccountVo toVo(AccountEntity entity);
}
