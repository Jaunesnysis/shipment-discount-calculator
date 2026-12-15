package com.shipping.discount.calculator;

import com.shipping.discount.model.Shipment;
import java.math.BigDecimal;

public record PricedShipment(Shipment shipment, BigDecimal price, BigDecimal discount) {
}