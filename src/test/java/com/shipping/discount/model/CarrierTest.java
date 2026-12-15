package com.shipping.discount.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CarrierTest {

    @ParameterizedTest
    @CsvSource({"LP, LA_POSTE", "MR, MONDIAL_RELAY"})
    void findsCarrierByCode(String code, Carrier expected) {
        assertEquals(Optional.of(expected), Carrier.fromCode(code));
    }

    @Test
    void returnsEmptyForUnknownCode() {
        assertEquals(Optional.empty(), Carrier.fromCode("CUSPS"));
    }
}