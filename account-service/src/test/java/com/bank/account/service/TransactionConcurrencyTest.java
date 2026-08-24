package com.bank.account.service;

import com.bank.account.data.entity.AccountEntity;
import com.bank.account.data.repository.AccountRepository;
import com.bank.account.data.repository.TransactionRepository;
import com.bank.common.enumeration.AccountStatus;
import com.bank.common.exception.BusinessException;
import com.bank.account.model.request.WithdrawRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest
class TransactionConcurrencyTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:15-alpine");

    @SuppressWarnings("resource")
    @Container
    static final GenericContainer<?> REDIS = new GenericContainer<>("redis:7-alpine").withExposedPorts(6379);

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.data.redis.host", REDIS::getHost);
        registry.add("spring.data.redis.port", () -> REDIS.getMappedPort(6379));
        registry.add("eureka.client.enabled", () -> "false");
        registry.add("spring.cloud.discovery.enabled", () -> "false");
        registry.add("spring.cloud.service-registry.auto-registration.enabled", () -> "false");
        registry.add("app.fee.withdraw.flat", () -> "0");
        registry.add("app.fee.withdraw.percentage", () -> "0");
    }

    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private TransactionService transactionService;

    private Long accountId;

    @BeforeEach
    void setUp() {
        transactionRepository.deleteAll();
        accountRepository.deleteAll();
        AccountEntity account = new AccountEntity();
        account.setAccountNumber("ACC-CONCURRENCY");
        account.setCustomerId(Long.valueOf(1L));
        account.setBalance(new BigDecimal("1000.00"));
        account.setTransactionLimit(new BigDecimal("100000.00"));
        account.setStatus(AccountStatus.ACTIVE);
        account.setActive(true);
        account.setOpenedDate(Instant.now());
        accountId = accountRepository.saveAndFlush(account).getId();
    }

    @Test
    void concurrentWithdrawals_neverOverdrawTheAccount() throws Exception {
        int threads = 20;
        BigDecimal each = new BigDecimal("100.00");

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch go = new CountDownLatch(1);
        AtomicInteger succeeded = new AtomicInteger();

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                ready.countDown();
                try {
                    go.await();
                    WithdrawRequest request = new WithdrawRequest();
                    request.setAmount(each);
                    transactionService.withdraw(accountId, request);
                    succeeded.incrementAndGet();
                } catch (BusinessException expected) {
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        ready.await();
        go.countDown();
        pool.shutdown();
        assertThat(pool.awaitTermination(60, TimeUnit.SECONDS)).isTrue();

        AccountEntity after = accountRepository.findById(accountId).orElseThrow();
        assertThat(succeeded.get()).isEqualTo(10);
        assertThat(after.getBalance()).isEqualByComparingTo("0.00");
        assertThat(after.getBalance().signum()).isGreaterThanOrEqualTo(0);
    }
}
