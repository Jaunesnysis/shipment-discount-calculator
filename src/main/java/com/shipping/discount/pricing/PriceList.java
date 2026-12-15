package com.shipping.discount.pricing;

import com.shipping.discount.model.Carrier;
import com.shipping.discount.model.PackageSize;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public final class PriceList {

    private final Map<Carrier, Map<PackageSize, BigDecimal>> prices;

    public PriceList(Map<Carrier, Map<PackageSize, BigDecimal>> prices) {
        this.prices = prices.entrySet().stream()
                .collect(Collectors.toUnmodifiableMap(
                        Map.Entry::getKey, entry -> Map.copyOf(entry.getValue())));
    }

    public static PriceList forFrance() {
        return new PriceList(Map.of(
                Carrier.LA_POSTE, Map.of(
                        PackageSize.SMALL, new BigDecimal("1.50"),
                        PackageSize.MEDIUM, new BigDecimal("4.90"),
                        PackageSize.LARGE, new BigDecimal("6.90")),
                Carrier.MONDIAL_RELAY, Map.of(
                        PackageSize.SMALL, new BigDecimal("2.00"),
                        PackageSize.MEDIUM, new BigDecimal("3.00"),
                        PackageSize.LARGE, new BigDecimal("4.00"))));
    }

    public BigDecimal priceOf(Carrier carrier, PackageSize size) {
        BigDecimal price = prices.getOrDefault(carrier, Map.of()).get(size);
        if (price == null) {
            throw new IllegalArgumentException("No price for " + carrier + " " + size);
        }
        return price;
    }

    public BigDecimal lowestPriceFor(PackageSize size) {
        return prices.values().stream()
                .map(carrierPrices -> carrierPrices.get(size))
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .orElseThrow(() -> new IllegalArgumentException("No price for " + size));
    }
}