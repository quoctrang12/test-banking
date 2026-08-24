package com.bank.account.controller;

import com.bank.account.service.AccountService;
import com.bank.common.constant.Endpoint;
import com.bank.common.model.ApiResponse;
import com.bank.account.model.vo.AccountVo;
import com.bank.account.model.request.AccountStatusChangeRequest;
import com.bank.account.model.request.OpenAccountRequest;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@Tag(name = Endpoint.Account.ACCOUNT)
@RestController(Endpoint.Account.ACCOUNT)
@RequestMapping(Endpoint.Account.ACCOUNT)
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PreAuthorize("@accountSecurity.canAccess(#id)")
    @GetMapping("/{id}")
    public ApiResponse<AccountVo> getOne(@PathVariable Long id) {
        return ApiResponse.ok(accountService.getOne(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ApiResponse<AccountVo> open(@Valid @RequestBody OpenAccountRequest request) {
        return ApiResponse.ok(accountService.openAccount(request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/status")
    public ApiResponse<AccountVo> changeStatus(@PathVariable Long id,
                                                @Valid @RequestBody AccountStatusChangeRequest request) {
        return ApiResponse.ok(accountService.changeStatus(id, request));
    }
}
