package com.shipping.discount.rules;

import com.shipping.discount.model.Carrier;
import com.shipping.discount.model.PackageSize;
import com.shipping.discount.model.Shipment;
import com.shipping.discount.pricing.PriceList;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

public final class ThirdLargeLaPosteFreeRule implements DiscountRule {

    private static final int FREE_SHIPMENT_NUMBER = 3;

    private final PriceList priceList;
    private final Map<YearMonth, Integer> shipmentsPerMonth = new HashMap<>();

    public ThirdLargeLaPosteFreeRule(PriceList priceList) {
        this.priceList = priceList;
    }

    @Override
    public BigDecimal apply(Shipment shipment) {
        if (shipment.size() != PackageSize.LARGE || shipment.carrier() != Carrier.LA_POSTE) {
            return BigDecimal.ZERO;
        }

        int shipmentNumber = shipmentsPerMonth.merge(YearMonth.from(shipment.date()), 1, Integer::sum);
        if (shipmentNumber != FREE_SHIPMENT_NUMBER) {
            return BigDecimal.ZERO;
        }
        return priceList.priceOf(shipment.carrier(), shipment.size());
    }
}