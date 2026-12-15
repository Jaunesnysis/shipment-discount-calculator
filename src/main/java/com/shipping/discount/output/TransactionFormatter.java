package com.shipping.discount.output;

import com.shipping.discount.calculator.PricedShipment;
import java.math.BigDecimal;

public final class TransactionFormatter {

    private static final int DECIMAL_PLACES = 2;
    private static final String NO_DISCOUNT = "-";
    private static final String IGNORED = "Ignored";

    public String formatPriced(String line, PricedShipment shipment) {
        return String.join(" ",
                line.strip(), formatAmount(shipment.price()), formatDiscount(shipment.discount()));
    }

    public String formatIgnored(String line) {
        return (line.strip() + " " + IGNORED).strip();
    }

    private static String formatDiscount(BigDecimal discount) {
        return discount.signum() == 0 ? NO_DISCOUNT : formatAmount(discount);
    }

    private static String formatAmount(BigDecimal amount) {
        return amount.setScale(DECIMAL_PLACES).toPlainString();
    }
}