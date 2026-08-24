package com.bank.account.service;

import com.bank.account.data.entity.AccountEntity;
import com.bank.account.data.entity.AccountStatusHistoryEntity;
import com.bank.account.data.entity.TransactionEntity;
import com.bank.account.data.mapper.AccountMapper;
import com.bank.account.data.repository.AccountRepository;
import com.bank.account.data.repository.AccountStatusHistoryRepository;
import com.bank.account.data.repository.TransactionRepository;
import com.bank.common.enumeration.AccountStatus;
import com.bank.common.enumeration.TransactionDirection;
import com.bank.common.enumeration.TransactionType;
import com.bank.common.exception.AccountMessageCode;
import com.bank.common.exception.BusinessException;
import com.bank.common.exception.ResourceNotFoundException;
import com.bank.account.model.request.AccountStatusChangeRequest;
import com.bank.account.model.request.OpenAccountRequest;
import com.bank.account.model.vo.AccountVo;
import com.bank.common.model.dto.customer.CustomerDto;
import com.bank.common.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final AccountStatusHistoryRepository historyRepository;
    private final TransactionRepository transactionRepository;
    private final AccountMapper accountMapper;
    private final CustomerGateway customerGateway;

    @Transactional(readOnly = true)
    public AccountVo getOne(Long id) {
        return toVo(find(id));
    }

    @Transactional(rollbackFor = Exception.class)
    public AccountVo openAccount(OpenAccountRequest request) {
        CustomerDto customer = customerGateway.getCustomer(request.getCustomerId());
        ensureLimitAllowedForTier(customer, request.getTransactionLimit());

        AccountEntity account = new AccountEntity();
        account.setAccountNumber(generateAccountNumber());
        account.setCustomerId(request.getCustomerId());
        account.setOwnerUserId(customer.getUserId());
        account.setTransactionLimit(request.getTransactionLimit());
        account.setStatus(AccountStatus.ACTIVE);
        account.setOpenedDate(Instant.now());
        account.setBalance(BigDecimal.ZERO);
        account = accountRepository.save(account);

        BigDecimal initial = request.getInitialDeposit();
        if (initial != null && initial.signum() > 0) {
            account.setBalance(initial);
            account = accountRepository.save(account);
            recordInitialDeposit(account, initial);
        }
        AccountVo vo = accountMapper.toVo(account);
        vo.setCustomer(customer);
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public AccountVo changeStatus(Long id, AccountStatusChangeRequest request) {
        AccountEntity account = find(id);
        AccountStatus oldStatus = account.getStatus();
        if (oldStatus == AccountStatus.CLOSED) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, AccountMessageCode.INVALID_STATUS_TRANSITION);
        }
        account.setStatus(request.getNewStatus());
        accountRepository.save(account);

        AccountStatusHistoryEntity history = new AccountStatusHistoryEntity();
        history.setAccountId(id);
        history.setOldStatus(oldStatus);
        history.setNewStatus(request.getNewStatus());
        history.setReason(request.getReason());
        history.setChangedBy(SecurityUtils.currentUsername().orElse("system"));
        history.setChangedAt(Instant.now());
        historyRepository.save(history);

        return toVo(account);
    }

    private AccountVo toVo(AccountEntity account) {
        AccountVo vo = accountMapper.toVo(account);
        try {
            vo.setCustomer(customerGateway.getCustomer(account.getCustomerId()));
        } catch (RuntimeException e) {
            log.warn("Cannot load customer {} for account {}: {}",
                    account.getCustomerId(), account.getId(), e.getMessage());
        }
        return vo;
    }

    private void ensureLimitAllowedForTier(CustomerDto customer, BigDecimal requestedLimit) {
        if (customer.getCustomerTypeId() == null || requestedLimit == null) {
            return;
        }
        BigDecimal ceiling = customerGateway.getCustomerType(customer.getCustomerTypeId())
                .getMaxTransactionLimit();
        if (ceiling != null && requestedLimit.compareTo(ceiling) > 0) {
            throw new BusinessException(HttpStatus.UNPROCESSABLE_ENTITY,
                    AccountMessageCode.LIMIT_EXCEEDS_CUSTOMER_TYPE);
        }
    }

    private AccountEntity find(Long id) {
        return accountRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(AccountMessageCode.ACCOUNT_NOT_FOUND));
    }

    private void recordInitialDeposit(AccountEntity account, BigDecimal amount) {
        TransactionEntity tx = new TransactionEntity();
        tx.setAccountId(account.getId());
        tx.setType(TransactionType.DEPOSIT);
        tx.setDirection(TransactionDirection.CREDIT);
        tx.setAmount(amount);
        tx.setFee(BigDecimal.ZERO);
        tx.setBalanceAfter(account.getBalance());
        tx.setTransactionTime(Instant.now());
        tx.setDescription("Initial deposit");
        transactionRepository.save(tx);
    }

    private String generateAccountNumber() {
        for (int i = 0; i < 5; i++) {
            String candidate = String.valueOf(ThreadLocalRandom.current().nextLong(100_000_000_000L, 999_999_999_999L));
            if (!accountRepository.existsByAccountNumber(candidate)) {
                return candidate;
            }
        }
        throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "account_number_generation_failed");
    }
}
