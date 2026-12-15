package com.shipping.discount.model;

import java.time.LocalDate;

public record Shipment(LocalDate date, PackageSize size, Carrier carrier) {
}