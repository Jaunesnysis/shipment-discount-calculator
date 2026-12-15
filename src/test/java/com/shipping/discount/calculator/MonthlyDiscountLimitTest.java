package com.shipping.discount.calculator;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;

class MonthlyDiscountLimitTest {

    private static final YearMonth FEBRUARY = YearMonth.of(2015, 2);
    private static final YearMonth MARCH = YearMonth.of(2015, 3);
    private static final YearMonth FEBRUARY_NEXT_YEAR = YearMonth.of(2016, 2);

    private final MonthlyDiscountLimit limit = new MonthlyDiscountLimit(new BigDecimal("10.00"));

    @Test
    void grantsFullDiscountWithinLimit() {
        assertEquals(new BigDecimal("6.90"), limit.grant(FEBRUARY, new BigDecimal("6.90")));
    }

    @Test
    void grantsDiscountThatUsesExactlyTheWholeLimit() {
        limit.grant(FEBRUARY, new BigDecimal("6.90"));

        assertEquals(new BigDecimal("3.10"), limit.grant(FEBRUARY, new BigDecimal("3.10")));
    }

    @Test
    void grantsOnlyWhatIsLeftWhenLimitIsNearlyUsed() {
        limit.grant(FEBRUARY, new BigDecimal("9.90"));

        assertEquals(new BigDecimal("0.10"), limit.grant(FEBRUARY, new BigDecimal("0.50")));
    }

    @Test
    void grantsNothingWhenLimitIsUsedUp() {
        limit.grant(FEBRUARY, new BigDecimal("10.00"));

        assertEquals(0, limit.grant(FEBRUARY, new BigDecimal("0.50")).signum());
    }

    @Test
    void startsAgainInNextMonth() {
        limit.grant(FEBRUARY, new BigDecimal("10.00"));

        assertEquals(new BigDecimal("0.50"), limit.grant(MARCH, new BigDecimal("0.50")));
    }

    @Test
    void startsAgainInSameMonthOfNextYear() {
        limit.grant(FEBRUARY, new BigDecimal("10.00"));

        assertEquals(new BigDecimal("0.50"), limit.grant(FEBRUARY_NEXT_YEAR, new BigDecimal("0.50")));
    }
}