package com.shipping.discount.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.shipping.discount.model.Carrier;
import com.shipping.discount.model.PackageSize;
import com.shipping.discount.model.Shipment;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ShipmentParserTest {

    private final ShipmentParser parser = new ShipmentParser();

    @Test
    void parsesValidLine() {
        Shipment expected = new Shipment(
                LocalDate.of(2015, 2, 1), PackageSize.SMALL, Carrier.MONDIAL_RELAY);

        assertEquals(Optional.of(expected), parser.parse("2015-02-01 S MR"));
    }

    @Test
    void acceptsExtraWhitespace() {
        Shipment expected = new Shipment(
                LocalDate.of(2015, 2, 1), PackageSize.SMALL, Carrier.MONDIAL_RELAY);

        assertEquals(Optional.of(expected), parser.parse("  2015-02-01 \t S   MR  "));
    }

    @Test
    void acceptsLeapDayInLeapYear() {
        Shipment expected = new Shipment(
                LocalDate.of(2016, 2, 29), PackageSize.LARGE, Carrier.LA_POSTE);

        assertEquals(Optional.of(expected), parser.parse("2016-02-29 L LP"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "2015-02-29 CUSPS", "2015-02-01 S", "2015-02-01 S MR extra"})
    void rejectsWrongNumberOfFields(String line) {
        assertEquals(Optional.empty(), parser.parse(line));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "2015-02-29 S MR",
        "2015-13-01 S MR",
        "01-02-2015 S MR",
        "2015-2-1 S MR",
        "2015-02-01T10:00 S MR"
    })
    void rejectsInvalidDate(String line) {
        assertEquals(Optional.empty(), parser.parse(line));
    }

    @Test
    void rejectsUnknownSize() {
        assertEquals(Optional.empty(), parser.parse("2015-02-01 XL MR"));
    }

    @Test
    void rejectsUnknownCarrier() {
        assertEquals(Optional.empty(), parser.parse("2015-02-01 S CUSPS"));
    }

    @Test
    void rejectsSwappedSizeAndCarrier() {
        assertEquals(Optional.empty(), parser.parse("2015-02-01 MR S"));
    }
}