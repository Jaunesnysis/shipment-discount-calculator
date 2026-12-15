package com.shipping.discount.pricing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.shipping.discount.model.Carrier;
import com.shipping.discount.model.PackageSize;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PriceListTest {

    @ParameterizedTest
    @CsvSource({
        "LA_POSTE, SMALL, 1.50",
        "LA_POSTE, MEDIUM, 4.90",
        "LA_POSTE, LARGE, 6.90",
        "MONDIAL_RELAY, SMALL, 2.00",
        "MONDIAL_RELAY, MEDIUM, 3.00",
        "MONDIAL_RELAY, LARGE, 4.00"
    })
    void returnsFrenchPrice(Carrier carrier, PackageSize size, BigDecimal expected) {
        assertEquals(expected, PriceList.forFrance().priceOf(carrier, size));
    }

    @Test
    void rejectsCarrierWithoutPrices() {
        PriceList emptyPriceList = new PriceList(Map.of());

        assertThrows(IllegalArgumentException.class,
                () -> emptyPriceList.priceOf(Carrier.LA_POSTE, PackageSize.SMALL));
    }

    @Test
    void keepsPricesWhenOriginalMapChanges() {
        Map<PackageSize, BigDecimal> laPostePrices = new HashMap<>();
        laPostePrices.put(PackageSize.SMALL, new BigDecimal("1.50"));
        PriceList priceList = new PriceList(Map.of(Carrier.LA_POSTE, laPostePrices));

        laPostePrices.put(PackageSize.SMALL, new BigDecimal("9.99"));

        assertEquals(new BigDecimal("1.50"), priceList.priceOf(Carrier.LA_POSTE, PackageSize.SMALL));
    }

    @ParameterizedTest
    @CsvSource({"SMALL, 1.50", "MEDIUM, 3.00", "LARGE, 4.00"})
    void findsLowestPriceAmongCarriers(PackageSize size, BigDecimal expected) {
        assertEquals(expected, PriceList.forFrance().lowestPriceFor(size));
    }

    @Test
    void ignoresCarrierNotOfferingSizeWhenFindingLowestPrice() {
        PriceList priceList = new PriceList(Map.of(
                Carrier.LA_POSTE, Map.of(),
                Carrier.MONDIAL_RELAY, Map.of(PackageSize.SMALL, new BigDecimal("2.00"))));

        assertEquals(new BigDecimal("2.00"), priceList.lowestPriceFor(PackageSize.SMALL));
    }

    @Test
    void rejectsLowestPriceWhenNoCarrierOffersSize() {
        PriceList emptyPriceList = new PriceList(Map.of());

        assertThrows(IllegalArgumentException.class,
                () -> emptyPriceList.lowestPriceFor(PackageSize.SMALL));
    }
}