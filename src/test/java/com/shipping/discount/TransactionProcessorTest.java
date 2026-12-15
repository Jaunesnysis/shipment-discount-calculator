package com.shipping.discount;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.shipping.discount.calculator.DiscountCalculator;
import com.shipping.discount.calculator.MonthlyDiscountLimit;
import com.shipping.discount.output.TransactionFormatter;
import com.shipping.discount.parser.ShipmentParser;
import com.shipping.discount.pricing.PriceList;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class TransactionProcessorTest {

    private final TransactionProcessor processor = new TransactionProcessor(
            new ShipmentParser(),
            new DiscountCalculator(
                    PriceList.forFrance(), List.of(), new MonthlyDiscountLimit(BigDecimal.TEN)),
            new TransactionFormatter());

    @Test
    void keepsInvalidLinesInPlace() {
        List<String> lines = List.of("2015-02-01 S MR", "invalid", "2015-02-02 L LP");

        assertEquals(
                List.of("2015-02-01 S MR 2.00 -", "invalid Ignored", "2015-02-02 L LP 6.90 -"),
                processor.process(lines));
    }

    @Test
    void keepsFileOrderWhenDatesAreUnordered() {
        List<String> lines = List.of("2015-02-02 L LP", "2015-02-01 S MR");

        assertEquals(
                List.of("2015-02-02 L LP 6.90 -", "2015-02-01 S MR 2.00 -"),
                processor.process(lines));
    }

    @Test
    void ignoresEveryLineWhenNoneIsValid() {
        assertEquals(List.of("one Ignored", "two Ignored"), processor.process(List.of("one", "two")));
    }
}