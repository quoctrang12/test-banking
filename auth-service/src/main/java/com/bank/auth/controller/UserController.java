package com.bank.auth.controller;

import com.bank.auth.service.UserService;
import com.bank.common.constant.Endpoint;
import com.bank.common.model.ApiResponse;
import com.bank.common.model.dto.auth.UserAccountDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = Endpoint.Auth.USER)
@RestController(Endpoint.Auth.USER)
@RequestMapping(Endpoint.Auth.USER)
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ApiResponse<UserAccountDto> getOne(@PathVariable Long id) {
        return ApiResponse.ok(userService.getById(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/by-username/{username}")
    public ApiResponse<UserAccountDto> getOneByUsername(@PathVariable String username) {
        return ApiResponse.ok(userService.getByUsername(username));
    }
}
