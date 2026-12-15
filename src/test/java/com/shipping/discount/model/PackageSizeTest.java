package com.shipping.discount.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PackageSizeTest {

    @ParameterizedTest
    @CsvSource({"S, SMALL", "M, MEDIUM", "L, LARGE"})
    void findsSizeByCode(String code, PackageSize expected) {
        assertEquals(Optional.of(expected), PackageSize.fromCode(code));
    }

    @Test
    void returnsEmptyForUnknownCode() {
        assertEquals(Optional.empty(), PackageSize.fromCode("XL"));
    }

    @Test
    void returnsEmptyForLowercaseCode() {
        assertEquals(Optional.empty(), PackageSize.fromCode("s"));
    }
}