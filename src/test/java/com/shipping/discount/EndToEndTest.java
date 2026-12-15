package com.shipping.discount;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class EndToEndTest {

    private static final Path RESOURCES = Path.of("src", "test", "resources");

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();

    @TempDir
    Path directory;

    @Test
    void producesExpectedOutputForSampleFromTask() throws IOException {
        List<String> expected = Files.readAllLines(RESOURCES.resolve("sample-output.txt"));

        run(RESOURCES.resolve("sample-input.txt").toString());

        assertEquals(expected, outputLines());
    }

    @Test
    void readsDefaultInputFileWhenNoArgumentIsGiven() {
        run("input.txt");
        List<String> expected = outputLines();
        out.reset();

        run();

        assertEquals(expected, outputLines());
    }

    @Test
    void makesThirdShipmentByDateFreeWhenInputIsUnordered() throws IOException {
        run(fileWith(List.of("2015-02-03 L LP", "2015-02-01 L LP", "2015-02-02 L LP")));

        assertEquals(
                List.of("2015-02-03 L LP 0.00 6.90", "2015-02-01 L LP 6.90 -", "2015-02-02 L LP 6.90 -"),
                outputLines());
    }

    @Test
    void doesNotCombineSameMonthOfDifferentYears() throws IOException {
        run(fileWith(List.of("2015-02-01 L LP", "2015-02-02 L LP", "2016-02-01 L LP")));

        assertEquals(
                List.of("2015-02-01 L LP 6.90 -", "2015-02-02 L LP 6.90 -", "2016-02-01 L LP 6.90 -"),
                outputLines());
    }

    @Test
    void coversThirdLargeShipmentPartiallyWhenLimitIsNearlyUsed() throws IOException {
        List<String> lines = new ArrayList<>(Collections.nCopies(7, "2015-02-01 S MR"));
        lines.addAll(List.of("2015-02-02 L LP", "2015-02-03 L LP", "2015-02-04 L LP"));

        run(fileWith(lines));

        assertEquals("2015-02-04 L LP 0.40 6.50", outputLines().get(9));
    }

    @Test
    void doesNotMoveFreeShipmentToFourthWhenLimitIsUsedUp() throws IOException {
        List<String> lines = new ArrayList<>(Collections.nCopies(20, "2015-02-01 S MR"));
        lines.addAll(List.of("2015-02-02 L LP", "2015-02-03 L LP", "2015-02-04 L LP", "2015-02-05 L LP"));

        run(fileWith(lines));

        assertEquals(
                List.of("2015-02-04 L LP 6.90 -", "2015-02-05 L LP 6.90 -"),
                outputLines().subList(22, 24));
    }

    private int run(String... args) {
        return Main.run(args, new PrintStream(out), System.err);
    }

    private String fileWith(List<String> lines) throws IOException {
        return Files.write(directory.resolve("input.txt"), lines).toString();
    }

    private List<String> outputLines() {
        return out.toString().lines().toList();
    }
}