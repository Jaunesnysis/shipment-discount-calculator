package com.shipping.discount.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.shipping.discount.model.Carrier;
import com.shipping.discount.model.PackageSize;
import com.shipping.discount.model.Shipment;
import com.shipping.discount.pricing.PriceList;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LowestSmallPriceRuleTest {

    private static final LocalDate DATE = LocalDate.of(2015, 2, 1);

    private final DiscountRule rule = new LowestSmallPriceRule(PriceList.forFrance());

    @Test
    void discountsSmallShipmentDownToLowestPrice() {
        Shipment shipment = new Shipment(DATE, PackageSize.SMALL, Carrier.MONDIAL_RELAY);

        assertEquals(new BigDecimal("0.50"), rule.apply(shipment));
    }

    @Test
    void givesNoDiscountWhenCarrierIsAlreadyCheapest() {
        Shipment shipment = new Shipment(DATE, PackageSize.SMALL, Carrier.LA_POSTE);

        assertEquals(0, rule.apply(shipment).signum());
    }

    @ParameterizedTest
    @CsvSource({
        "MEDIUM, LA_POSTE",
        "MEDIUM, MONDIAL_RELAY",
        "LARGE, LA_POSTE",
        "LARGE, MONDIAL_RELAY"
    })
    void givesNoDiscountForOtherSizes(PackageSize size, Carrier carrier) {
        Shipment shipment = new Shipment(DATE, size, carrier);

        assertEquals(0, rule.apply(shipment).signum());
    }
}