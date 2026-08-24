package com.bank.account.model.request;

import com.bank.common.enumeration.AccountStatus;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Getter
@Setter
public class AccountStatusChangeRequest {

    @NotNull
    private AccountStatus newStatus;

    @NotBlank
    private String reason;
}
