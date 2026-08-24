package com.bank.customer.model.vo;

import com.bank.common.model.dto.auth.UserAccountDto;
import com.bank.common.model.dto.customer.CustomerDto;
import com.bank.common.model.dto.customer.CustomerTypeDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serial;

@Getter
@Setter
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CustomerVo extends CustomerDto {

    private CustomerTypeDto customerType;

    private UserAccountDto user;
}
