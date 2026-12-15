package com.shipping.discount.rules;

import com.shipping.discount.model.PackageSize;
import com.shipping.discount.model.Shipment;
import com.shipping.discount.pricing.PriceList;
import java.math.BigDecimal;

public final class LowestSmallPriceRule implements DiscountRule {

    private final PriceList priceList;

    public LowestSmallPriceRule(PriceList priceList) {
        this.priceList = priceList;
    }

    @Override
    public BigDecimal apply(Shipment shipment) {
        if (shipment.size() != PackageSize.SMALL) {
            return BigDecimal.ZERO;
        }

        BigDecimal price = priceList.priceOf(shipment.carrier(), shipment.size());
        return price.subtract(priceList.lowestPriceFor(shipment.size()));
    }
}