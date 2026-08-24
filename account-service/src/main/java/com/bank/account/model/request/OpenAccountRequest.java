package com.bank.account.model.request;

import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

@Getter
@Setter
public class OpenAccountRequest {

    @NotNull
    private Long customerId;

    @NotNull
    @Positive
    private BigDecimal transactionLimit;

    @PositiveOrZero
    private BigDecimal initialDeposit;
}
