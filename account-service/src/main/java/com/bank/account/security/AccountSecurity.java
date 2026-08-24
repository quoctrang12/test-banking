package com.bank.account.security;

import com.bank.account.data.repository.AccountRepository;
import com.bank.common.security.AuthPrincipal;
import com.bank.common.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Optional;

@Component("accountSecurity")
@RequiredArgsConstructor
public class AccountSecurity {

    private final AccountRepository accountRepository;

    public boolean canAccess(Long accountId) {
        if (SecurityUtils.isAdmin() || SecurityUtils.isSystem()) {
            return true;
        }
        Optional<AuthPrincipal> principal = SecurityUtils.currentUser();
        if (accountId == null || !principal.isPresent()) {
            return false;
        }
        Long userId = principal.get().getUserId();
        return accountRepository.findByIdAndActiveTrue(accountId)
                .map(account -> Objects.equals(account.getOwnerUserId(), userId))
                .orElse(false);
    }
}
