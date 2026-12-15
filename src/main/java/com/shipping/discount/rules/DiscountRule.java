package com.shipping.discount.rules;

import com.shipping.discount.model.Shipment;
import java.math.BigDecimal;

public interface DiscountRule {

    /**
     * Returns the discount this rule gives to the shipment, or zero if the rule does not apply.
     *
     * <p>Rules may keep state, so call this once per shipment, in date order.
     */
    BigDecimal apply(Shipment shipment);
}