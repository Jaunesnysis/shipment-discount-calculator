package com.shipping.discount;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MainTest {

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final ByteArrayOutputStream err = new ByteArrayOutputStream();

    @TempDir
    Path directory;

    @Test
    void printsProcessedTransactions() throws IOException {
        run(validFile());

        assertEquals("2015-02-01 S MR 1.50 0.50" + System.lineSeparator(), out.toString());
    }

    @Test
    void returnsZeroOnSuccess() throws IOException {
        assertEquals(0, run(validFile()));
    }

    @Test
    void returnsOneWhenFileIsMissing() {
        assertEquals(1, run(missingFile()));
    }

    @Test
    void printsErrorWhenFileIsMissing() {
        run(missingFile());

        assertEquals(
                "Input file not found: " + missingFile() + System.lineSeparator(), err.toString());
    }

    @Test
    void printsNothingToOutputWhenFileIsMissing() {
        run(missingFile());

        assertEquals("", out.toString());
    }

    private int run(Path file) {
        return Main.run(new String[] {file.toString()}, new PrintStream(out), new PrintStream(err));
    }

    private Path validFile() throws IOException {
        return Files.writeString(directory.resolve("input.txt"), "2015-02-01 S MR\n");
    }

    private Path missingFile() {
        return directory.resolve("missing.txt");
    }
}