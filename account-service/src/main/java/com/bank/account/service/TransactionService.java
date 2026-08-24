package com.bank.account.service;

import com.bank.account.data.entity.AccountEntity;
import com.bank.account.data.entity.TransactionEntity;
import com.bank.account.data.mapper.AccountMapper;
import com.bank.account.data.mapper.TransactionMapper;
import com.bank.account.data.repository.AccountRepository;
import com.bank.account.data.projection.TransactionProjection;
import com.bank.account.model.vo.TransactionVo;
import com.bank.account.data.repository.TransactionRepository;
import com.bank.common.enumeration.AccountStatus;
import com.bank.common.enumeration.TransactionDirection;
import com.bank.common.enumeration.TransactionType;
import com.bank.common.exception.AccountMessageCode;
import com.bank.common.exception.BusinessException;
import com.bank.common.exception.ResourceNotFoundException;
import com.bank.account.model.request.DepositRequest;
import com.bank.common.model.dto.account.TransactionDto;
import com.bank.account.model.filter.TransactionFilter;
import com.bank.account.model.request.TransferRequest;
import com.bank.account.model.request.WithdrawRequest;
import com.bank.common.model.dto.customer.CustomerDto;
import com.bank.common.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;
    private final AccountMapper accountMapper;
    private final FeePolicy feePolicy;
    private final CustomerGateway customerGateway;

    @Transactional(rollbackFor = Exception.class)
    public TransactionVo deposit(Long accountId, DepositRequest request) {
        AccountEntity account = lock(accountId);
        ensureActive(account);
        account.setBalance(account.getBalance().add(request.getAmount()));
        accountRepository.save(account);
        TransactionEntity tx = record(account, TransactionType.DEPOSIT, TransactionDirection.CREDIT,
                request.getAmount(), BigDecimal.ZERO, request.getLocation(), null, request.getDescription());
        return toVo(tx, account);
    }

    @Transactional(rollbackFor = Exception.class)
    public TransactionVo withdraw(Long accountId, WithdrawRequest request) {
        String tierCode = tierCodeOfAccount(accountId);
        AccountEntity account = lock(accountId);
        ensureActive(account);
        BigDecimal amount = request.getAmount();
        ensureWithinLimit(account, amount);
        BigDecimal fee = feePolicy.feeFor(TransactionType.WITHDRAW, amount, tierCode);
        BigDecimal total = amount.add(fee);
        ensureSufficientBalance(account, total);

        account.setBalance(account.getBalance().subtract(total));
        accountRepository.save(account);
        TransactionEntity tx = record(account, TransactionType.WITHDRAW, TransactionDirection.DEBIT,
                amount, fee, request.getLocation(), null, request.getDescription());
        return toVo(tx, account);
    }

    @Transactional(rollbackFor = Exception.class)
    public TransactionVo transfer(Long sourceAccountId, TransferRequest request) {
        Long targetId = accountRepository.findIdByAccountNumber(request.getTargetAccountNumber())
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, AccountMessageCode.TARGET_ACCOUNT_NOT_FOUND));
        if (targetId.equals(sourceAccountId)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, AccountMessageCode.TRANSFER_SAME_ACCOUNT);
        }

        String tierCode = tierCodeOfAccount(sourceAccountId);

        Long firstId = Math.min(sourceAccountId, targetId);
        Long secondId = Math.max(sourceAccountId, targetId);
        AccountEntity first = lock(firstId);
        AccountEntity second = lock(secondId);
        AccountEntity source = firstId.equals(sourceAccountId) ? first : second;
        AccountEntity dest = firstId.equals(sourceAccountId) ? second : first;
        ensureActive(source);
        ensureActive(dest);
        BigDecimal amount = request.getAmount();
        ensureWithinLimit(source, amount);
        BigDecimal fee = feePolicy.feeFor(TransactionType.TRANSFER, amount, tierCode);
        BigDecimal total = amount.add(fee);
        ensureSufficientBalance(source, total);

        source.setBalance(source.getBalance().subtract(total));
        dest.setBalance(dest.getBalance().add(amount));
        accountRepository.save(source);
        accountRepository.save(dest);

        record(dest, TransactionType.TRANSFER, TransactionDirection.CREDIT,
                amount, BigDecimal.ZERO, request.getLocation(), source.getId(), request.getDescription());
        TransactionEntity debit = record(source, TransactionType.TRANSFER, TransactionDirection.DEBIT,
                amount, fee, request.getLocation(), dest.getId(), request.getDescription());
        return toVo(debit, source);
    }

    @Transactional(rollbackFor = Exception.class)
    public void chargeMaintenanceFee(Long accountId, BigDecimal fee) {
        AccountEntity account = lock(accountId);
        if (account.getStatus() != AccountStatus.ACTIVE || account.getBalance().compareTo(fee) < 0) {
            return;
        }
        account.setBalance(account.getBalance().subtract(fee));
        accountRepository.save(account);
        record(account, TransactionType.MAINTENANCE_FEE, TransactionDirection.DEBIT,
                fee, BigDecimal.ZERO, "SYSTEM", null, "Monthly maintenance fee");
    }

    @Transactional(readOnly = true)
    public Page<TransactionProjection> getPaging(TransactionFilter filter) {
        boolean unrestricted = SecurityUtils.isAdmin() || SecurityUtils.isSystem();
        return transactionRepository.getPaging(
                filter.toPageableSnake("transaction_time"),
                filter.getAccountId(),
                filter.getType() == null ? null : filter.getType().name(),
                filter.getFromDate(),
                filter.getToDate(),
                filter.getMinAmount(),
                filter.getMaxAmount(),
                unrestricted,
                SecurityUtils.currentUserId().orElse(null));
    }


    private TransactionVo toVo(TransactionEntity tx, AccountEntity account) {
        TransactionVo vo = transactionMapper.toVo(tx);
        vo.setAccount(accountMapper.toDto(account));
        return vo;
    }

    private AccountEntity lock(Long id) {
        return accountRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException(AccountMessageCode.ACCOUNT_NOT_FOUND));
    }


    private String tierCodeOfAccount(Long accountId) {
        Long customerId = accountRepository.findCustomerIdById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException(AccountMessageCode.ACCOUNT_NOT_FOUND));
        try {
            CustomerDto customer = customerGateway.getCustomer(customerId);
            if (customer == null || customer.getCustomerTypeId() == null) {
                return null;
            }
            return customerGateway.getCustomerType(customer.getCustomerTypeId()).getCode();
        } catch (RuntimeException e) {
            log.warn("Tier lookup failed for account {} (customerId={}): {}, charging the default fee band",
                    accountId, customerId, e.getMessage());
            return null;
        }
    }

    private void ensureActive(AccountEntity account) {
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, AccountMessageCode.ACCOUNT_NOT_ACTIVE);
        }
    }

    private void ensureWithinLimit(AccountEntity account, BigDecimal amount) {
        if (amount.compareTo(account.getTransactionLimit()) > 0) {
            throw new BusinessException(HttpStatus.UNPROCESSABLE_ENTITY, AccountMessageCode.LIMIT_EXCEEDED);
        }
    }

    private void ensureSufficientBalance(AccountEntity account, BigDecimal total) {
        if (account.getBalance().compareTo(total) < 0) {
            throw new BusinessException(HttpStatus.UNPROCESSABLE_ENTITY, AccountMessageCode.INSUFFICIENT_BALANCE);
        }
    }

    private TransactionEntity record(AccountEntity account, TransactionType type, TransactionDirection direction,
                               BigDecimal amount, BigDecimal fee, String location,
                               Long counterpartyAccountId, String description) {
        TransactionEntity tx = new TransactionEntity();
        tx.setAccountId(account.getId());
        tx.setCounterpartyAccountId(counterpartyAccountId);
        tx.setType(type);
        tx.setDirection(direction);
        tx.setAmount(amount);
        tx.setFee(fee);
        tx.setBalanceAfter(account.getBalance());
        tx.setLocation(location);
        tx.setTransactionTime(Instant.now());
        tx.setDescription(description);
        return transactionRepository.save(tx);
    }
}
