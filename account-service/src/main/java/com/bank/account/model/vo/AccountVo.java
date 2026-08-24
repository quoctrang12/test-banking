package com.bank.account.model.vo;

import com.bank.common.model.dto.account.AccountDto;
import com.bank.common.model.dto.customer.CustomerDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class AccountVo extends AccountDto {

    private CustomerDto customer;
}
