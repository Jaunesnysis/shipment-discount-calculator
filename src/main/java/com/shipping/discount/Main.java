package com.shipping.discount;

import com.shipping.discount.calculator.DiscountCalculator;
import com.shipping.discount.calculator.MonthlyDiscountLimit;
import com.shipping.discount.input.InputFileException;
import com.shipping.discount.input.InputFileReader;
import com.shipping.discount.output.TransactionFormatter;
import com.shipping.discount.parser.ShipmentParser;
import com.shipping.discount.pricing.PriceList;
import com.shipping.discount.rules.DiscountRule;
import com.shipping.discount.rules.LowestSmallPriceRule;
import com.shipping.discount.rules.ThirdLargeLaPosteFreeRule;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

public final class Main {

    private static final String DEFAULT_INPUT_FILE = "input.txt";
    private static final BigDecimal MONTHLY_DISCOUNT_LIMIT = new BigDecimal("10.00");
    private static final int SUCCESS = 0;
    private static final int FAILURE = 1;

    private Main() {
    }

    public static void main(String[] args) {
        System.exit(run(args, System.out, System.err));
    }

    static int run(String[] args, PrintStream out, PrintStream err) {
        Path inputFile = Path.of(args.length > 0 ? args[0] : DEFAULT_INPUT_FILE);
        try {
            List<String> lines = new InputFileReader().readLines(inputFile);
            createProcessor().process(lines).forEach(out::println);
            return SUCCESS;
        } catch (InputFileException e) {
            err.println(e.getMessage());
            return FAILURE;
        }
    }

    private static TransactionProcessor createProcessor() {
        PriceList priceList = PriceList.forFrance();
        List<DiscountRule> rules = List.of(
                new LowestSmallPriceRule(priceList),
                new ThirdLargeLaPosteFreeRule(priceList));
        DiscountCalculator calculator = new DiscountCalculator(
                priceList, rules, new MonthlyDiscountLimit(MONTHLY_DISCOUNT_LIMIT));
        return new TransactionProcessor(new ShipmentParser(), calculator, new TransactionFormatter());
    }
}