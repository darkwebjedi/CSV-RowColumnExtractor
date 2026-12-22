package com.example;

/**
 * Hussain
 * 
 * Encapsulates the parsed rows and headers using data structures like Lists, Sets or Maps for fast column header lookups.
 * 
 * DataProcessor
 */


import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Base abstraction for file-based processors (Hussain - General OO Concepts).
 * Demonstrates encapsulation via visibility modifiers (private, protected, public)
 * and defines a shared template/contract for subclasses.
 */
abstract class AbstractFileProcessor {

    // Hidden internal state: subclasses access/modify via protected or public methods
    private String sourceFilePath;
    private boolean fileValidated;

    protected AbstractFileProcessor(String sourceFilePath) {
        this.sourceFilePath = sanitizePath(sourceFilePath);
        this.fileValidated = false;
    }

    public String getSourceFilePath() {
        return sourceFilePath;
    }

    protected void setSourceFilePath(String sourceFilePath) {
        this.sourceFilePath = sanitizePath(sourceFilePath);
        this.fileValidated = false;
    }

    public boolean isFileValidated() {
        return fileValidated;
    }

    /**
     * Validates that the configured file exists, is a regular file, and is readable.
     * Protected so subclasses can run validation before processing.
     */
    protected Path validateAndResolvePath() throws IOException {
        if (sourceFilePath == null || sourceFilePath.isBlank()) {
            throw new IOException("File path cannot be empty.");
        }

        Path resolved = Paths.get(sourceFilePath).toAbsolutePath().normalize();

        if (!Files.exists(resolved)) {
            throw new IOException("File not found: " + resolved);
        }
        if (!Files.isRegularFile(resolved)) {
            throw new IOException("Path is not a regular file: " + resolved);
        }
        if (!Files.isReadable(resolved)) {
            throw new IOException("File is not readable (permission denied): " + resolved);
        }

        this.fileValidated = true;
        return resolved;
    }

    /**
     * Common console formatting helper available to subclasses.
     */
    protected void logStatus(String message) {
        System.out.println("[Processor] " + message);
    }

    /**
     * Subclasses define how their specific file format is processed.
     */
    public abstract void process() throws IOException;

    // Internal helper only needed within this base class
    private String sanitizePath(String rawPath) {
        if (rawPath == null) {
            return "";
        }
        return rawPath.trim().replaceAll("^\"|\"$", "").trim();
    }
}

/**
 * Concrete CSV processor extending AbstractFileProcessor (Hussain - General OO Concepts).
 * Encapsulates parsed headers and rows while exposing controlled accessors for teammates.
 */
public class CSVProcessor extends AbstractFileProcessor {

    private final List<String> headers;
    private final List<List<String>> rows;

    public CSVProcessor(String sourceFilePath) {
        super(sourceFilePath);
        this.headers = new ArrayList<>();
        this.rows = new ArrayList<>();
    }

    @Override
    public void process() throws IOException {
        Path validPath = validateAndResolvePath();
        parseCsvFile(validPath);
        logStatus(String.format("Loaded %d columns and %d data rows.", headers.size(), rows.size()));
    }

    /**
     * Returns defensive copies so external classes cannot accidentally corrupt internal lists.
     */
    public List<String> getHeaders() {
        return new ArrayList<>(headers);
    }

    public List<List<String>> getRows() {
        List<List<String>> copy = new ArrayList<>(rows.size());
        for (List<String> row : rows) {
            copy.add(new ArrayList<>(row));
        }
        return copy;
    }

    public int getColumnCount() {
        return headers.size();
    }

    public int getRowCount() {
        return rows.size();
    }

    protected void clearData() {
        headers.clear();
        rows.clear();
    }

    private void parseCsvFile(Path filePath) throws IOException {
        Objects.requireNonNull(filePath, "filePath must not be null");
        clearData();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath.toFile()), StandardCharsets.UTF_8))) {

            String line;
            boolean isFirstLine = true;
            StringBuilder fieldBuilder = new StringBuilder();
            List<String> currentRow = new ArrayList<>();
            boolean inQuotes = false;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty() && !inQuotes) {
                    if (!currentRow.isEmpty() || fieldBuilder.length() > 0) {
                        currentRow.add(fieldBuilder.toString().trim());
                        fieldBuilder.setLength(0);
                        storeParsedRow(currentRow, isFirstLine);
                        if (isFirstLine && !currentRow.isEmpty()) {
                            isFirstLine = false;
                        }
                        currentRow.clear();
                    }
                    continue;
                }

                for (int i = 0; i < line.length(); i++) {
                    char c = line.charAt(i);

                    if (c == '"') {
                        if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                            fieldBuilder.append('"');
                            i++;
                        } else {
                            inQuotes = !inQuotes;
                        }
                    } else if (c == ',' && !inQuotes) {
                        currentRow.add(fieldBuilder.toString().trim());
                        fieldBuilder.setLength(0);
                    } else {
                        fieldBuilder.append(c);
                    }
                }

                if (inQuotes) {
                    fieldBuilder.append('\n');
                } else {
                    currentRow.add(fieldBuilder.toString().trim());
                    fieldBuilder.setLength(0);
                    storeParsedRow(currentRow, isFirstLine);
                    if (isFirstLine) {
                        isFirstLine = false;
                    }
                    currentRow.clear();
                }
            }

            if (fieldBuilder.length() > 0 || !currentRow.isEmpty()) {
                currentRow.add(fieldBuilder.toString().trim());
                storeParsedRow(currentRow, isFirstLine);
            }
        }
    }

    private void storeParsedRow(List<String> row, boolean isHeaderRow) {
        if (row.isEmpty()) {
            return;
        }
        if (isHeaderRow) {
            headers.addAll(row);
        } else {
            rows.add(new ArrayList<>(row));
        }
    }
}
