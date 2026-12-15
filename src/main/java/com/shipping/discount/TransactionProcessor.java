package com.shipping.discount;

import com.shipping.discount.calculator.DiscountCalculator;
import com.shipping.discount.calculator.PricedShipment;
import com.shipping.discount.model.Shipment;
import com.shipping.discount.output.TransactionFormatter;
import com.shipping.discount.parser.ShipmentParser;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

public final class TransactionProcessor {

    private final ShipmentParser parser;
    private final DiscountCalculator calculator;
    private final TransactionFormatter formatter;

    public TransactionProcessor(
            ShipmentParser parser, DiscountCalculator calculator, TransactionFormatter formatter) {
        this.parser = parser;
        this.calculator = calculator;
        this.formatter = formatter;
    }

    public List<String> process(List<String> lines) {
        List<Optional<Shipment>> parsedLines = lines.stream().map(parser::parse).toList();
        List<Shipment> shipments = parsedLines.stream().flatMap(Optional::stream).toList();
        Iterator<PricedShipment> pricedShipments = calculator.calculate(shipments).iterator();

        List<String> output = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            output.add(parsedLines.get(i).isPresent()
                    ? formatter.formatPriced(line, pricedShipments.next())
                    : formatter.formatIgnored(line));
        }
        return output;
    }
}