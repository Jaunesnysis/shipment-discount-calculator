package com.shipping.discount.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class InputFileReaderTest {

    private final InputFileReader reader = new InputFileReader();

    @TempDir
    Path directory;

    @Test
    void readsAllLines() throws IOException {
        Path file = fileWith("2015-02-01 S MR\n2015-02-02 L LP\n");

        assertEquals(List.of("2015-02-01 S MR", "2015-02-02 L LP"), reader.readLines(file));
    }

    @Test
    void readsFileWithWindowsLineEndings() throws IOException {
        Path file = fileWith("2015-02-01 S MR\r\n2015-02-02 L LP\r\n");

        assertEquals(List.of("2015-02-01 S MR", "2015-02-02 L LP"), reader.readLines(file));
    }

    @Test
    void removesByteOrderMark() throws IOException {
        Path file = fileWith("\uFEFF2015-02-01 S MR\n");

        assertEquals(List.of("2015-02-01 S MR"), reader.readLines(file));
    }

    @Test
    void keepsBlankLinesBetweenTransactions() throws IOException {
        Path file = fileWith("2015-02-01 S MR\n\n2015-02-02 L LP\n");

        assertEquals(List.of("2015-02-01 S MR", "", "2015-02-02 L LP"), reader.readLines(file));
    }

    @Test
    void rejectsMissingFile() {
        Path file = directory.resolve("missing.txt");

        assertEquals("Input file not found: " + file, errorFor(file));
    }

    @Test
    void rejectsDirectory() {
        assertEquals("Input path is a directory: " + directory, errorFor(directory));
    }

    @Test
    void rejectsEmptyFile() throws IOException {
        Path file = fileWith("");

        assertEquals("Input file is empty: " + file, errorFor(file));
    }

    @Test
    void rejectsFileWithOnlyBlankLines() throws IOException {
        Path file = fileWith("\n   \n");

        assertEquals("Input file is empty: " + file, errorFor(file));
    }

    @Test
    void rejectsFileThatIsNotText() throws IOException {
        Path file = Files.write(directory.resolve("input.txt"), new byte[] {(byte) 0xFF, (byte) 0xFE});

        assertEquals("Cannot read input file: " + file, errorFor(file));
    }

    private Path fileWith(String content) throws IOException {
        return Files.writeString(directory.resolve("input.txt"), content);
    }

    private String errorFor(Path file) {
        return assertThrows(InputFileException.class, () -> reader.readLines(file)).getMessage();
    }
}