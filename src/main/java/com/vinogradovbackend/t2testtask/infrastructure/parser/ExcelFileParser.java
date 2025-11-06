package com.vinogradovbackend.t2testtask.infrastructure.parser;

import com.vinogradovbackend.t2testtask.feature.award.dto.AwardRecordDto;
import com.vinogradovbackend.t2testtask.shared.exception.FileProcessingException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
public class ExcelFileParser implements FileParser {

    private static final Logger log = LoggerFactory.getLogger(ExcelFileParser.class);

    private static final DateTimeFormatter ISO_DATE_FORMATTER = DateTimeFormatter.ISO_DATE;

    @Override
    public List<AwardRecordDto> parse(MultipartFile file) {
        log.info("Starting Excel file parsing: {}", file.getOriginalFilename());

        List<AwardRecordDto> records = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {

            Sheet sheet = workbook.getSheetAt(0);

            if (sheet.getPhysicalNumberOfRows() == 0) {
                throw new FileProcessingException("Excel file is empty");
            }

            Row firstRow = sheet.getRow(sheet.getFirstRowNum());
            boolean hasHeader = isHeaderRow(firstRow);
            int startRowIndex = hasHeader ? sheet.getFirstRowNum() + 1 : sheet.getFirstRowNum();

            for (int rowIndex = startRowIndex; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);

                if (row == null || isEmptyRow(row)) {
                    continue;
                }

                if (row.getPhysicalNumberOfCells() < 5) {
                    log.warn("Skipping row {} - insufficient columns: expected 5, got {}",
                            rowIndex + 1, row.getPhysicalNumberOfCells());
                    continue;
                }

                try {
                    AwardRecordDto record = parseRow(row, rowIndex + 1);
                    records.add(record);
                } catch (Exception e) {
                    log.warn("Failed to parse row {}: {}", rowIndex + 1, e.getMessage());
                }
            }

            log.info("Successfully parsed {} records from Excel file", records.size());
            return records;

        } catch (IOException e) {
            log.error("Error reading Excel file: {}", e.getMessage(), e);
            throw new FileProcessingException("Failed to read Excel file", e);
        }
    }

    private AwardRecordDto parseRow(Row row, int rowNumber) {
        try {
            Long employeeId = parseLongCell(row.getCell(0), "Employee ID", rowNumber);
            String employeeFullName = parseStringCell(row.getCell(1), "Employee Full Name", rowNumber);
            Long awardId = parseLongCell(row.getCell(2), "Award ID", rowNumber);
            String awardName = parseStringCell(row.getCell(3), "Award Name", rowNumber);
            LocalDate receivedDate = parseDateCell(row.getCell(4), "Received Date", rowNumber);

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

    private Long parseLongCell(Cell cell, String fieldName, int rowNumber) {
        if (cell == null) {
            throw new IllegalArgumentException(fieldName + " is required at row " + rowNumber);
        }

        return switch (cell.getCellType()) {
            case NUMERIC -> (long) cell.getNumericCellValue();
            case STRING -> {
                String value = cell.getStringCellValue().trim();
                if (value.isEmpty()) {
                    throw new IllegalArgumentException(fieldName + " is required at row " + rowNumber);
                }
                try {
                    yield Long.parseLong(value);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                            fieldName + " must be a valid number at row " + rowNumber + ": " + value);
                }
            }
            default -> throw new IllegalArgumentException(
                    fieldName + " has invalid type at row " + rowNumber);
        };
    }

    private String parseStringCell(Cell cell, String fieldName, int rowNumber) {
        if (cell == null) {
            throw new IllegalArgumentException(fieldName + " is required at row " + rowNumber);
        }

        String value = switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            default -> throw new IllegalArgumentException(
                    fieldName + " has invalid type at row " + rowNumber);
        };

        value = value.trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty at row " + rowNumber);
        }

        return value;
    }

    private LocalDate parseDateCell(Cell cell, String fieldName, int rowNumber) {
        if (cell == null) {
            throw new IllegalArgumentException(fieldName + " is required at row " + rowNumber);
        }

        return switch (cell.getCellType()) {
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    Date date = cell.getDateCellValue();
                    yield date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                } else {
                    throw new IllegalArgumentException(
                            fieldName + " must be a date at row " + rowNumber);
                }
            }
            case STRING -> {
                String dateStr = cell.getStringCellValue().trim();
                if (dateStr.isEmpty()) {
                    throw new IllegalArgumentException(fieldName + " is required at row " + rowNumber);
                }
                try {
                    yield LocalDate.parse(dateStr, ISO_DATE_FORMATTER);
                } catch (DateTimeParseException e) {
                    throw new IllegalArgumentException(
                            fieldName + " must be in ISO-8601 format (yyyy-MM-dd) at row "
                                    + rowNumber + ": " + dateStr);
                }
            }
            default -> throw new IllegalArgumentException(
                    fieldName + " has invalid type at row " + rowNumber);
        };
    }

    private boolean isHeaderRow(Row row) {
        if (row == null || row.getPhysicalNumberOfCells() == 0) {
            return false;
        }

        Cell firstCell = row.getCell(0);
        if (firstCell == null) {
            return false;
        }

        if (firstCell.getCellType() == CellType.STRING) {
            try {
                Long.parseLong(firstCell.getStringCellValue().trim());
                return false;
            } catch (NumberFormatException e) {
                return true;
            }
        }

        return false;
    }

    private boolean isEmptyRow(Row row) {
        for (int cellIndex = 0; cellIndex < 5; cellIndex++) {
            Cell cell = row.getCell(cellIndex);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean supports(String filename) {
        return filename != null &&
                (filename.toLowerCase().endsWith(".xlsx") || filename.toLowerCase().endsWith(".xls"));
    }
}
