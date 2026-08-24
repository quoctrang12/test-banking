package com.bank.common.model.dto.auth;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TokenDto {
    private final String accessToken;
    private final String refreshToken;
    private final String tokenType;
    private final long expiresInMinutes;
    private final String username;
    private final String role;
}
