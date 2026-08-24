package com.bank.common.model.dto.account;

import com.bank.common.enumeration.AccountStatus;
import com.bank.common.model.dto.BaseDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AccountDto extends BaseDto {
    private String accountNumber;
    private Long customerId;
    private BigDecimal balance;
    private BigDecimal transactionLimit;
    private AccountStatus status;
    private Instant openedDate;
}
