package com.vinogradovbackend.t2testtask.infrastructure;

import com.vinogradovbackend.t2testtask.feature.award.dto.AwardRecordDto;
import com.vinogradovbackend.t2testtask.infrastructure.parser.CsvFileParser;
import com.vinogradovbackend.t2testtask.shared.exception.FileProcessingException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@DisplayName("CsvFileParser Tests")
class CsvFileParserTest {

    @Autowired
    private CsvFileParser csvFileParser;

    @Test
    @DisplayName("Should support .csv files")
    void testSupports_CsvFile() {
        assertThat(csvFileParser.supports("awards.csv")).isTrue();
        assertThat(csvFileParser.supports("data.CSV")).isTrue();
    }

    @Test
    @DisplayName("Should not support non-csv files")
    void testSupports_NonCsvFile() {
        assertThat(csvFileParser.supports("awards.xlsx")).isFalse();
        assertThat(csvFileParser.supports("awards.txt")).isFalse();
        assertThat(csvFileParser.supports(null)).isFalse();
    }

    @Test
    @DisplayName("Should parse valid CSV file")
    void testParse_ValidCsv() {
        String csvContent = "employeeId,employeeFullName,awardId,awardName,receivedDate\\n" +
                "1,Иван Иванов,101,Best Employee,2024-01-15\\n" +
                "2,Петр Петров,102,Innovation Award,2024-02-20";

        MultipartFile file = new MockMultipartFile(
                "file",
                "awards.csv",
                "text/csv",
                csvContent.getBytes()
        );

        List<AwardRecordDto> records = csvFileParser.parse(file);

        assertThat(records).hasSize(2);
        assertThat(records.get(0).employeeId()).isEqualTo(1L);
        assertThat(records.get(0).awardName()).isEqualTo("Best Employee");
        assertThat(records.get(0).receivedDate()).isEqualTo(LocalDate.of(2024, 1, 15));
        assertThat(records.get(1).employeeId()).isEqualTo(2L);
    }

    @Test
    @DisplayName("Should parse CSV with header row")
    void testParse_CsvWithHeader() {
        String csvContent = "employeeId,employeeFullName,awardId,awardName,receivedDate\\n" +
                "1,Test User,100,Test Award,2024-01-01";

        MultipartFile file = new MockMultipartFile(
                "file",
                "awards.csv",
                "text/csv",
                csvContent.getBytes()
        );

        List<AwardRecordDto> records = csvFileParser.parse(file);

        assertThat(records).hasSize(1);
        assertThat(records.get(0).employeeId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should throw exception for empty CSV")
    void testParse_EmptyCsv() {
        MultipartFile file = new MockMultipartFile(
                "file",
                "empty.csv",
                "text/csv",
                new byte[0]
        );

        assertThatThrownBy(() -> csvFileParser.parse(file))
                .isInstanceOf(FileProcessingException.class)
                .hasMessage("CSV file is empty");
    }

    @Test
    @DisplayName("Should skip invalid rows")
    void testParse_InvalidRows() {
        String csvContent = "employeeId,employeeFullName,awardId,awardName,receivedDate\\n" +
                "1,Valid User,100,Valid Award,2024-01-01\\n" +
                "invalid,data";

        MultipartFile file = new MockMultipartFile(
                "file",
                "awards.csv",
                "text/csv",
                csvContent.getBytes()
        );

        List<AwardRecordDto> records = csvFileParser.parse(file);

        assertThat(records).hasSize(1);
        assertThat(records.get(0).employeeId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should handle invalid date format")
    void testParse_InvalidDateFormat() {
        String csvContent = "employeeId,employeeFullName,awardId,awardName,receivedDate\\n" +
                "1,Test User,100,Test Award,invalid-date";

        MultipartFile file = new MockMultipartFile(
                "file",
                "awards.csv",
                "text/csv",
                csvContent.getBytes()
        );

        List<AwardRecordDto> records = csvFileParser.parse(file);

        assertThat(records).isEmpty();
    }
}