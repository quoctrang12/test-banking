package com.bank.common.model.dto.customer;

import com.bank.common.model.dto.BaseDto;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CustomerDto extends BaseDto {

    @NotBlank
    private String fullName;

    @Email
    @NotBlank
    private String email;

    @Pattern(regexp = "^(0\\d{9,10})?$", message = "invalid_phone")
    private String phone;

    private String location;

    @NotNull
    private Long customerTypeId;

    private Long userId;

    private String customerTypeName;
}
