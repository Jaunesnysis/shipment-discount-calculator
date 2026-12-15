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
import org.junit.jupiter.params.provider.ValueSource;

class ThirdLargeLaPosteFreeRuleTest {

    private static final LocalDate FEBRUARY = LocalDate.of(2015, 2, 1);
    private static final LocalDate MARCH = LocalDate.of(2015, 3, 1);
    private static final LocalDate FEBRUARY_NEXT_YEAR = LocalDate.of(2016, 2, 1);
    private static final BigDecimal FULL_PRICE = new BigDecimal("6.90");

    private final DiscountRule rule = new ThirdLargeLaPosteFreeRule(PriceList.forFrance());

    @Test
    void makesThirdShipmentFree() {
        applyTimes(2, FEBRUARY);

        assertEquals(FULL_PRICE, rule.apply(largeLaPoste(FEBRUARY)));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 3, 5})
    void givesNoDiscountToOtherShipmentsInMonth(int previousShipments) {
        applyTimes(previousShipments, FEBRUARY);

        assertEquals(0, rule.apply(largeLaPoste(FEBRUARY)).signum());
    }

    @Test
    void makesThirdShipmentFreeAgainInNextMonth() {
        applyTimes(3, FEBRUARY);
        applyTimes(2, MARCH);

        assertEquals(FULL_PRICE, rule.apply(largeLaPoste(MARCH)));
    }

    @Test
    void doesNotCarryCountIntoNextMonth() {
        applyTimes(2, FEBRUARY);

        assertEquals(0, rule.apply(largeLaPoste(MARCH)).signum());
    }

    @Test
    void doesNotCarryCountIntoSameMonthOfNextYear() {
        applyTimes(2, FEBRUARY);

        assertEquals(0, rule.apply(largeLaPoste(FEBRUARY_NEXT_YEAR)).signum());
    }

    @ParameterizedTest
    @CsvSource({"LARGE, MONDIAL_RELAY", "MEDIUM, LA_POSTE", "SMALL, LA_POSTE"})
    void givesNoDiscountToOtherKindsOfShipment(PackageSize size, Carrier carrier) {
        applyTimes(2, FEBRUARY);

        assertEquals(0, rule.apply(new Shipment(FEBRUARY, size, carrier)).signum());
    }

    @ParameterizedTest
    @CsvSource({"LARGE, MONDIAL_RELAY", "MEDIUM, LA_POSTE", "SMALL, LA_POSTE"})
    void doesNotCountOtherKindsOfShipment(PackageSize size, Carrier carrier) {
        applyTimes(2, FEBRUARY);
        rule.apply(new Shipment(FEBRUARY, size, carrier));

        assertEquals(FULL_PRICE, rule.apply(largeLaPoste(FEBRUARY)));
    }

    private void applyTimes(int times, LocalDate date) {
        for (int i = 0; i < times; i++) {
            rule.apply(largeLaPoste(date));
        }
    }

    private static Shipment largeLaPoste(LocalDate date) {
        return new Shipment(date, PackageSize.LARGE, Carrier.LA_POSTE);
    }
}