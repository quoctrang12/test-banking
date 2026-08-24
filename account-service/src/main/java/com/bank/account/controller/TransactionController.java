package com.bank.account.controller;

import com.bank.account.service.TransactionService;
import com.bank.common.constant.Endpoint;
import com.bank.common.model.ApiResponse;
import com.bank.account.data.projection.TransactionProjection;
import com.bank.account.model.request.DepositRequest;
import com.bank.account.model.vo.TransactionVo;
import com.bank.account.model.filter.TransactionFilter;
import com.bank.account.model.request.TransferRequest;
import com.bank.account.model.request.WithdrawRequest;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@Tag(name = Endpoint.Account.TRANSACTION)
@RestController(Endpoint.Account.TRANSACTION)
@RequestMapping(Endpoint.Account.TRANSACTION)
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PreAuthorize("@accountSecurity.canAccess(#accountId)")
    @PostMapping("/{accountId}/deposit")
    public ApiResponse<TransactionVo> deposit(@PathVariable Long accountId,
                                               @Valid @RequestBody DepositRequest request) {
        return ApiResponse.ok(transactionService.deposit(accountId, request));
    }

    @PreAuthorize("@accountSecurity.canAccess(#accountId)")
    @PostMapping("/{accountId}/withdraw")
    public ApiResponse<TransactionVo> withdraw(@PathVariable Long accountId,
                                                @Valid @RequestBody WithdrawRequest request) {
        return ApiResponse.ok(transactionService.withdraw(accountId, request));
    }

    @PreAuthorize("@accountSecurity.canAccess(#accountId)")
    @PostMapping("/{accountId}/transfer")
    public ApiResponse<TransactionVo> transfer(@PathVariable Long accountId,
                                                @Valid @RequestBody TransferRequest request) {
        return ApiResponse.ok(transactionService.transfer(accountId, request));
    }

    @PostMapping("/paging")
    public ApiResponse<Page<TransactionProjection>> getPaging(@RequestBody TransactionFilter filter) {
        return ApiResponse.ok(transactionService.getPaging(filter));
    }
}
