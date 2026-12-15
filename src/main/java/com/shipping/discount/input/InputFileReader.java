package com.shipping.discount.input;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class InputFileReader {

    private static final String BYTE_ORDER_MARK = "\uFEFF";

    public List<String> readLines(Path file) {
        if (Files.notExists(file)) {
            throw new InputFileException("Input file not found: " + file);
        }
        if (Files.isDirectory(file)) {
            throw new InputFileException("Input path is a directory: " + file);
        }

        List<String> lines = readAllLines(file);
        if (lines.stream().allMatch(String::isBlank)) {
            throw new InputFileException("Input file is empty: " + file);
        }
        return lines;
    }

    private static List<String> readAllLines(Path file) {
        try {
            return withoutByteOrderMark(Files.readString(file)).lines().toList();
        } catch (IOException e) {
            throw new InputFileException("Cannot read input file: " + file, e);
        }
    }

    private static String withoutByteOrderMark(String text) {
        return text.startsWith(BYTE_ORDER_MARK) ? text.substring(BYTE_ORDER_MARK.length()) : text;
    }
}