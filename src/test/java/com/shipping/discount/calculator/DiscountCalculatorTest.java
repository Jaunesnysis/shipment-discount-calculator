package com.shipping.discount.calculator;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.shipping.discount.model.Carrier;
import com.shipping.discount.model.PackageSize;
import com.shipping.discount.model.Shipment;
import com.shipping.discount.pricing.PriceList;
import com.shipping.discount.rules.DiscountRule;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class DiscountCalculatorTest {

    private static final Shipment EARLY = mediumLaPoste(1);
    private static final Shipment MIDDLE = mediumLaPoste(2);
    private static final Shipment LATE = mediumLaPoste(3);

    private static final DiscountRule ONE_EURO_OFF = shipment -> new BigDecimal("1.00");
    private static final DiscountRule TWO_EUROS_OFF = shipment -> new BigDecimal("2.00");
    private static final DiscountRule HUNDRED_EUROS_OFF = shipment -> new BigDecimal("100.00");

    @Test
    void returnsNothingForNoShipments() {
        assertEquals(List.of(), calculator("10.00", ONE_EURO_OFF).calculate(List.of()));
    }

    @Test
    void chargesFullPriceWithoutRules() {
        PricedShipment result = calculator("10.00").calculate(List.of(EARLY)).get(0);

        assertEquals(new BigDecimal("4.90"), result.price());
    }

    @Test
    void reducesPriceByDiscount() {
        PricedShipment result = calculator("10.00", ONE_EURO_OFF).calculate(List.of(EARLY)).get(0);

        assertEquals(new BigDecimal("3.90"), result.price());
    }

    @Test
    void addsUpDiscountsFromAllRules() {
        PricedShipment result =
                calculator("10.00", ONE_EURO_OFF, TWO_EUROS_OFF).calculate(List.of(EARLY)).get(0);

        assertEquals(new BigDecimal("3.00"), result.discount());
    }

    @Test
    void neverDiscountsMoreThanThePrice() {
        PricedShipment result = calculator("10.00", HUNDRED_EUROS_OFF).calculate(List.of(EARLY)).get(0);

        assertEquals(new BigDecimal("4.90"), result.discount());
    }

    @Test
    void limitsTotalDiscountInMonth() {
        List<PricedShipment> results =
                calculator("2.50", TWO_EUROS_OFF).calculate(List.of(EARLY, MIDDLE));

        assertEquals(new BigDecimal("0.50"), results.get(1).discount());
    }

    @Test
    void appliesRulesInDateOrder() {
        List<Shipment> processed = new ArrayList<>();
        DiscountRule recordingRule = shipment -> {
            processed.add(shipment);
            return BigDecimal.ZERO;
        };

        calculator("10.00", recordingRule).calculate(List.of(LATE, EARLY, MIDDLE));

        assertEquals(List.of(EARLY, MIDDLE, LATE), processed);
    }

    @Test
    void returnsResultsInInputOrder() {
        List<PricedShipment> results = calculator("10.00").calculate(List.of(LATE, EARLY, MIDDLE));

        assertEquals(
                List.of(LATE, EARLY, MIDDLE),
                results.stream().map(PricedShipment::shipment).toList());
    }

    @Test
    void givesLimitedDiscountToEarliestShipmentWhenInputIsUnordered() {
        List<PricedShipment> results = calculator("1.00", ONE_EURO_OFF).calculate(List.of(LATE, EARLY));

        assertEquals(new BigDecimal("1.00"), results.get(1).discount());
    }

    @Test
    void processesShipmentsWithSameDateInInputOrder() {
        List<PricedShipment> results = calculator("1.00", ONE_EURO_OFF).calculate(List.of(EARLY, EARLY));

        assertEquals(new BigDecimal("1.00"), results.get(0).discount());
    }

        @Test
    void startsNewLimitInSameMonthOfNextYear() {
        Shipment nextYear = new Shipment(
                LocalDate.of(2016, 2, 1), PackageSize.MEDIUM, Carrier.LA_POSTE);

        List<PricedShipment> results =
                calculator("2.00", TWO_EUROS_OFF).calculate(List.of(EARLY, nextYear));

        assertEquals(new BigDecimal("2.00"), results.get(1).discount());
    }

    private static DiscountCalculator calculator(String limit, DiscountRule... rules) {
        return new DiscountCalculator(
                PriceList.forFrance(), List.of(rules), new MonthlyDiscountLimit(new BigDecimal(limit)));
    }

    private static Shipment mediumLaPoste(int dayOfMonth) {
        return new Shipment(
                LocalDate.of(2015, 2, dayOfMonth), PackageSize.MEDIUM, Carrier.LA_POSTE);
    }
}