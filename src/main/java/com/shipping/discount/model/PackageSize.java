package com.shipping.discount.model;

import java.util.Arrays;
import java.util.Optional;

public enum PackageSize {
    SMALL("S"),
    MEDIUM("M"),
    LARGE("L");

    private final String code;

    PackageSize(String code) {
        this.code = code;
    }

    public static Optional<PackageSize> fromCode(String code) {
        return Arrays.stream(values())
                .filter(size -> size.code.equals(code))
                .findFirst();
    }
}