package com.shipping.discount.model;

import java.util.Arrays;
import java.util.Optional;

public enum Carrier {
    LA_POSTE("LP"),
    MONDIAL_RELAY("MR");

    private final String code;

    Carrier(String code) {
        this.code = code;
    }

    public static Optional<Carrier> fromCode(String code) {
        return Arrays.stream(values())
                .filter(carrier -> carrier.code.equals(code))
                .findFirst();
    }
}