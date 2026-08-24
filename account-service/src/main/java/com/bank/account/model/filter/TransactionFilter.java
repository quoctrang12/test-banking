package com.bank.account.model.filter;

import com.bank.common.enumeration.TransactionType;
import com.bank.common.model.ApiFilter;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
public class TransactionFilter extends ApiFilter {
    private Long accountId;
    private TransactionType type;
    private Instant fromDate;
    private Instant toDate;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
}
