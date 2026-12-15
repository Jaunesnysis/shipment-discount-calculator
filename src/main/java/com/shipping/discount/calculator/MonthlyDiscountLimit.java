package com.shipping.discount.calculator;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

public final class MonthlyDiscountLimit {

    private final BigDecimal limit;
    private final Map<YearMonth, BigDecimal> grantedPerMonth = new HashMap<>();

    public MonthlyDiscountLimit(BigDecimal limit) {
        this.limit = limit;
    }

    /**
     * Grants as much of the requested discount as the month still allows, and records it as used.
     */
    public BigDecimal grant(YearMonth month, BigDecimal requested) {
        BigDecimal alreadyGranted = grantedPerMonth.getOrDefault(month, BigDecimal.ZERO);
        BigDecimal granted = requested.min(limit.subtract(alreadyGranted));
        grantedPerMonth.put(month, alreadyGranted.add(granted));
        return granted;
    }
}