package com.bank.common.model.dto.customer;

import com.bank.common.model.dto.BaseDto;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CustomerTypeDto extends BaseDto {

    private String code;
    private String name;
    private BigDecimal maxTransactionLimit;
}
