# Shipment discount calculator

Calculates shipment prices and discounts for transactions listed in a file.

## Requirements

JDK 17 or newer. Gradle is downloaded by the included wrapper. There are no runtime dependencies. JUnit is used for tests only.

## Run

```bash
./gradlew -q run
```

This reads `input.txt` from the project root. To use another file:

```bash
./gradlew -q run --args="path/to/file.txt"
```

## Test

```bash
./gradlew test
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

## Structure

- `input`: reads and validates the input file
- `parser`: turns a line into a shipment
- `model`: shipment, package size, carrier
- `pricing`: price list
- `rules`: discount rules
- `calculator`: applies the rules and the monthly limit
- `output`: formats the result lines
- `TransactionProcessor`: connects parsing, calculation and formatting
- `Main`: creates the objects and handles errors

## Changing the rules

- **Add a rule:** implement `DiscountRule` and add it to the list in `Main.createProcessor()`.
- **Change a price:** edit `PriceList.forFrance()`.
- **Add a carrier:** add it to `Carrier` and give it prices in `PriceList.forFrance()`.
- **Change the monthly limit:** edit `MONTHLY_DISCOUNT_LIMIT` in `Main`.

## Design decisions

- **Date order:** discounts are calculated in date order, so unordered input gives correct results. Output keeps the order of the file. The trade-off is that the whole file is loaded into memory.
- **Stateful rules:** a rule may remember earlier shipments, which keeps the `DiscountRule` interface small. The calculator calls each rule once per shipment, in date order.
- **Monthly limit:** it is separate from the rules because it applies to the total of all discounts.
- **Several rules on one shipment:** their discounts are added up, but never exceed the price.
- **Money:** amounts are `BigDecimal` to avoid floating-point rounding errors. An amount with fractions of a cent causes an error instead of being rounded silently.

## Assumptions

- Shipments with the same date are processed in file order.
- Size and carrier codes are case-sensitive.
- Extra whitespace is allowed, and whitespace around a line is removed in the output.
- A blank line between transactions is an invalid line, so it is printed as `Ignored`.
- A missing, empty or unreadable file is an error: a message goes to STDERR and the exit code is 1.
- If the monthly limit covers the third L shipment via LP only partly, or not at all, the free shipment does not move to a later one.
