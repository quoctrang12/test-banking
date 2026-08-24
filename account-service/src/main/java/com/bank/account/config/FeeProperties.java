package com.bank.account.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;


@Getter
@Setter
@ConfigurationProperties(prefix = "app.fee")
public class FeeProperties {

    private Rule withdraw = new Rule();
    private Rule transfer = new Rule();

    private Map<String, Tier> tiers = new LinkedHashMap<>();

    public Tier tierFor(String tierCode) {
        if (tierCode == null || tiers.isEmpty()) {
            return null;
        }
        Tier exact = tiers.get(tierCode);
        if (exact != null) {
            return exact;
        }
        return tiers.entrySet().stream()
                .filter(e -> e.getKey().equalsIgnoreCase(tierCode))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
    }

    @Getter
    @Setter
    public static class Tier {
        private Rule withdraw;
        private Rule transfer;
    }

    @Getter
    @Setter
    public static class Rule {
        private BigDecimal percentage = BigDecimal.ZERO;
        private BigDecimal flat = BigDecimal.ZERO;
        private BigDecimal min;
        private BigDecimal max;
    }
}
