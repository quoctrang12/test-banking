package com.bank.account.schedule;

import com.bank.account.data.entity.AccountEntity;
import com.bank.account.data.repository.AccountRepository;
import com.bank.account.service.TransactionService;
import com.bank.common.enumeration.AccountStatus;
import com.bank.common.security.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "app.scheduling.maintenance-fee", name = "enabled", havingValue = "true")
public class MaintenanceFeeScheduler {

    private final AccountRepository accountRepository;
    private final TransactionService transactionService;
    private final BigDecimal fee;

    public MaintenanceFeeScheduler(AccountRepository accountRepository,
                                   TransactionService transactionService,
                                   @Value("${app.scheduling.maintenance-fee.amount:1.00}") BigDecimal fee) {
        this.accountRepository = accountRepository;
        this.transactionService = transactionService;
        this.fee = fee;
    }

    @Scheduled(cron = "${app.scheduling.maintenance-fee.cron}")
    public void chargeMonthlyMaintenanceFee() {
        SecurityUtils.runAsSystem(this::runBatch);
    }

    private void runBatch() {
        List<AccountEntity> accounts = accountRepository.findByStatusAndActiveTrue(AccountStatus.ACTIVE);
        int charged = 0;
        for (AccountEntity account : accounts) {
            try {
                transactionService.chargeMaintenanceFee(account.getId(), fee);
                charged++;
            } catch (Exception e) {
                log.warn("Maintenance fee failed for account {}: {}", account.getId(), e.getMessage());
            }
        }
        log.info("Maintenance-fee run finished: {}/{} active accounts processed (fee={})",
                charged, accounts.size(), fee);
    }
}
