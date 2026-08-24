package com.bank.common.model.dto.account;

import com.bank.common.enumeration.TransactionDirection;
import com.bank.common.enumeration.TransactionType;
import com.bank.common.model.dto.BaseDto;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransactionDto extends BaseDto {
    private Long accountId;
    private Long counterpartyAccountId;
    private TransactionType type;
    private TransactionDirection direction;
    private BigDecimal amount;
    private BigDecimal fee;
    private BigDecimal balanceAfter;
    private String location;
    private Instant transactionTime;
    private String description;
}
