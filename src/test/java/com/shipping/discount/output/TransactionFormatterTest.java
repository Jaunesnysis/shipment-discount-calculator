package com.shipping.discount.output;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.shipping.discount.calculator.PricedShipment;
import com.shipping.discount.model.Carrier;
import com.shipping.discount.model.PackageSize;
import com.shipping.discount.model.Shipment;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class TransactionFormatterTest {

    private static final String LINE = "2015-02-01 S MR";

    private final TransactionFormatter formatter = new TransactionFormatter();

    @Test
    void appendsPriceAndDiscount() {
        assertEquals("2015-02-01 S MR 1.50 0.50", formatter.formatPriced(LINE, priced("1.50", "0.50")));
    }

    @Test
    void showsDashWhenThereIsNoDiscount() {
        assertEquals("2015-02-01 S MR 2.00 -", formatter.formatPriced(LINE, priced("2.00", "0.00")));
    }

    @Test
    void showsZeroPriceForFreeShipment() {
        assertEquals("2015-02-01 S MR 0.00 2.00", formatter.formatPriced(LINE, priced("0.00", "2.00")));
    }

    @Test
    void alwaysShowsTwoDecimalPlaces() {
        assertEquals("2015-02-01 S MR 1.00 1.00", formatter.formatPriced(LINE, priced("1", "1")));
    }

    @Test
    void removesSurroundingWhitespace() {
        assertEquals(
                "2015-02-01 S MR 1.50 0.50",
                formatter.formatPriced("  2015-02-01 S MR  ", priced("1.50", "0.50")));
    }

    @Test
    void appendsIgnoredToInvalidLine() {
        assertEquals("2015-02-29 CUSPS Ignored", formatter.formatIgnored("2015-02-29 CUSPS"));
    }

    @Test
    void showsOnlyIgnoredForBlankLine() {
        assertEquals("Ignored", formatter.formatIgnored("   "));
    }

    private static PricedShipment priced(String price, String discount) {
        Shipment shipment = new Shipment(
                LocalDate.of(2015, 2, 1), PackageSize.SMALL, Carrier.MONDIAL_RELAY);
        return new PricedShipment(shipment, new BigDecimal(price), new BigDecimal(discount));
    }
}