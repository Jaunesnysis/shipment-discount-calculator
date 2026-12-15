package com.shipping.discount.parser;

import com.shipping.discount.model.Carrier;
import com.shipping.discount.model.PackageSize;
import com.shipping.discount.model.Shipment;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

public final class ShipmentParser {

    private static final int FIELD_COUNT = 3;

    public Optional<Shipment> parse(String line) {
        String[] fields = line.strip().split("\\s+");
        if (fields.length != FIELD_COUNT) {
            return Optional.empty();
        }

        Optional<LocalDate> date = parseDate(fields[0]);
        Optional<PackageSize> size = PackageSize.fromCode(fields[1]);
        Optional<Carrier> carrier = Carrier.fromCode(fields[2]);
        if (date.isEmpty() || size.isEmpty() || carrier.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(new Shipment(date.get(), size.get(), carrier.get()));
    }

    private static Optional<LocalDate> parseDate(String text) {
        try {
            return Optional.of(LocalDate.parse(text));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }
}