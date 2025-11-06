package com.vinogradovbackend.t2testtask.infrastructure.parser;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import com.vinogradovbackend.t2testtask.feature.award.dto.AwardRecordDto;
import com.vinogradovbackend.t2testtask.shared.exception.FileProcessingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class CsvFileParser implements FileParser {

    private static final Logger log = LoggerFactory.getLogger(CsvFileParser.class);

    private static final DateTimeFormatter ISO_DATE_FORMATTER = DateTimeFormatter.ISO_DATE;

    @Override
    public List<AwardRecordDto> parse(MultipartFile file) {
        log.info("Starting CSV file parsing: {}", file.getOriginalFilename());

        List<AwardRecordDto> records = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {

            String raw = reader.lines().collect(Collectors.joining("\n"))
                    .replace("\\n", "\n");

            try (CSVReader csvReader = new CSVReader(new StringReader(raw))) {

                List<String[]> allRows = csvReader.readAll();

                if (allRows.isEmpty()) {
                    throw new FileProcessingException("CSV file is empty");
                }

                boolean hasHeader = isHeaderRow(allRows.get(0));
                int startIndex = hasHeader ? 1 : 0;

                for (int i = startIndex; i < allRows.size(); i++) {
                    String[] row = allRows.get(i);

                    if (row.length < 5) {
                        log.warn("Skipping row {} - insufficient columns: expected 5, got {}", i + 1, row.length);
                        continue;
                    }

                    try {
                        AwardRecordDto record = parseRow(row, i + 1);
                        records.add(record);
                    } catch (Exception e) {
                        log.warn("Failed to parse row {}: {}", i + 1, e.getMessage());
                    }
                }

                log.info("Successfully parsed {} records from CSV file", records.size());
                return records;
            }

        } catch (IOException | CsvException e) {
            log.error("Error reading CSV file: {}", e.getMessage(), e);
            throw new FileProcessingException("Failed to read CSV file", e);
        }
    }

    private AwardRecordDto parseRow(String[] row, int rowNumber) {
        try {
            Long employeeId = parseLong(row[0], "Employee ID", rowNumber);
            String employeeFullName = parseString(row[1], "Employee Full Name", rowNumber);
            Long awardId = parseLong(row[2], "Award ID", rowNumber);
            String awardName = parseString(row[3], "Award Name", rowNumber);
            LocalDate receivedDate = parseDate(row[4], "Received Date", rowNumber);

            return new AwardRecordDto(
                    employeeId,
                    employeeFullName,
                    awardId,
                    awardName,
                    receivedDate
                );
        } catch (Exception e) {
            throw new FileProcessingException("Error parsing row " + rowNumber + ": " + e.getMessage(), e);
        }
    }

    private Long parseLong(String value, String fieldName, int rowNumber) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required at row " + rowNumber);
        }

        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a valid number at row " + rowNumber + ": " + value);
        }
    }

    private String parseString(String value, String fieldName, int rowNumber) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required at row " + rowNumber);
        }
        return value.trim();
    }

    private LocalDate parseDate(String value, String fieldName, int rowNumber) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required at row " + rowNumber);
        }

        try {
            return LocalDate.parse(value.trim(), ISO_DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    fieldName + " must be in ISO-8601 format (yyyy-MM-dd) at row " + rowNumber + ": " + value);
        }
    }

    private boolean isHeaderRow(String[] row) {
        if (row.length == 0) return false;
        try {
            Long.parseLong(row[0].trim());
            return false;
        } catch (NumberFormatException e) {
            return true;
        }
    }

    @Override
    public boolean supports(String filename) {
        return filename != null && filename.toLowerCase().endsWith(".csv");
    }
}
