package com.bank.auth.model.request;

import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;

@Getter
@Setter
public class RefreshRequest {

    @NotBlank
    private String refreshToken;
}
