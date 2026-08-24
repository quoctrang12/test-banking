package com.bank.common.model.dto.auth;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserAccountDto {

    private Long id;
    private String username;
    private String role;
    private Boolean enabled;
}
