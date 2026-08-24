package com.bank.account.data.projection;

import java.math.BigDecimal;
import java.time.Instant;

public interface TransactionProjection {

    Long getId();

    Long getAccountId();

    Long getCounterpartyAccountId();

    String getType();

    String getDirection();

    BigDecimal getAmount();

    BigDecimal getFee();

    BigDecimal getBalanceAfter();

    String getLocation();

    Instant getTransactionTime();

    String getDescription();
}
