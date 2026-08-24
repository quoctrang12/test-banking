package com.bank.account.model.request;

import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

@Getter
@Setter
public class TransferRequest {

    @NotBlank
    private String targetAccountNumber;

    @NotNull
    @Positive
    private BigDecimal amount;

    private String location;
    private String description;
}
