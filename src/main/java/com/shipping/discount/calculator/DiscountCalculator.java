package com.shipping.discount.calculator;

import com.shipping.discount.model.Shipment;
import com.shipping.discount.pricing.PriceList;
import com.shipping.discount.rules.DiscountRule;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Prices shipments using the given rules and monthly limit.
 *
 * <p>The rules and the limit keep state, so create a new calculator for each set of shipments.
 */
public final class DiscountCalculator {

    private final PriceList priceList;
    private final List<DiscountRule> rules;
    private final MonthlyDiscountLimit monthlyLimit;

    public DiscountCalculator(
            PriceList priceList, List<DiscountRule> rules, MonthlyDiscountLimit monthlyLimit) {
        this.priceList = priceList;
        this.rules = List.copyOf(rules);
        this.monthlyLimit = monthlyLimit;
    }

    /**
     * Calculates discounts in date order, but returns the results in the order of the input.
     * Shipments with the same date are processed in input order.
     */
    public List<PricedShipment> calculate(List<Shipment> shipments) {
        List<Integer> indexesByDate = IntStream.range(0, shipments.size())
                .boxed()
                .sorted(Comparator.comparing((Integer index) -> shipments.get(index).date()))
                .toList();

        PricedShipment[] results = new PricedShipment[shipments.size()];
        for (int index : indexesByDate) {
            results[index] = priceShipment(shipments.get(index));
        }
        return List.of(results);
    }

    private PricedShipment priceShipment(Shipment shipment) {
        BigDecimal fullPrice = priceList.priceOf(shipment.carrier(), shipment.size());
        BigDecimal requested = sumOfRuleDiscounts(shipment).min(fullPrice);
        BigDecimal discount = monthlyLimit.grant(YearMonth.from(shipment.date()), requested);
        return new PricedShipment(shipment, fullPrice.subtract(discount), discount);
    }

    private BigDecimal sumOfRuleDiscounts(Shipment shipment) {
        return rules.stream()
                .map(rule -> rule.apply(shipment))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}