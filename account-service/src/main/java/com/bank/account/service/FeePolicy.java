package com.bank.account.service;

import com.bank.account.config.FeeProperties;
import com.bank.common.enumeration.TransactionType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
@RequiredArgsConstructor
public class FeePolicy {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final FeeProperties properties;

    public BigDecimal feeFor(TransactionType type, BigDecimal amount, String tierCode) {
        FeeProperties.Rule rule = ruleFor(type, tierCode);
        if (rule == null || amount == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal percentagePart = amount.multiply(rule.getPercentage())
                .divide(HUNDRED, 10, RoundingMode.HALF_UP);
        BigDecimal fee = rule.getFlat().add(percentagePart);
        if (rule.getMin() != null && fee.compareTo(rule.getMin()) < 0) {
            fee = rule.getMin();
        }
        if (rule.getMax() != null && fee.compareTo(rule.getMax()) > 0) {
            fee = rule.getMax();
        }
        return fee.setScale(2, RoundingMode.HALF_UP);
    }

    private FeeProperties.Rule ruleFor(TransactionType type, String tierCode) {
        FeeProperties.Tier tier = properties.tierFor(tierCode);
        return switch (type) {
            case WITHDRAW -> firstNonNull(tier == null ? null : tier.getWithdraw(), properties.getWithdraw());
            case TRANSFER -> firstNonNull(tier == null ? null : tier.getTransfer(), properties.getTransfer());
            default -> null;
        };
    }

    private FeeProperties.Rule firstNonNull(FeeProperties.Rule override, FeeProperties.Rule fallback) {
        return override != null ? override : fallback;
    }
}
