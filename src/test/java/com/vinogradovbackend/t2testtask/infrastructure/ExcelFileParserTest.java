package com.vinogradovbackend.t2testtask.infrastructure;

import com.vinogradovbackend.t2testtask.feature.award.dto.AwardRecordDto;
import com.vinogradovbackend.t2testtask.infrastructure.parser.ExcelFileParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.*;

import java.io.ByteArrayOutputStream;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@DisplayName("ExcelFileParser Tests")
class ExcelFileParserTest {

    @Autowired
    private ExcelFileParser excelFileParser;

    @Test
    @DisplayName("Should support .xlsx files")
    void testSupports_ExcelFile() {
        assertThat(excelFileParser.supports("awards.xlsx")).isTrue();
        assertThat(excelFileParser.supports("awards.XLSX")).isTrue();
        assertThat(excelFileParser.supports("awards.xls")).isTrue();
    }

    @Test
    @DisplayName("Should not support non-excel files")
    void testSupports_NonExcelFile() {
        assertThat(excelFileParser.supports("awards.csv")).isFalse();
        assertThat(excelFileParser.supports("awards.txt")).isFalse();
        assertThat(excelFileParser.supports(null)).isFalse();
    }

    @Test
    @DisplayName("Should throw exception for empty Excel file")
    void testParse_EmptyExcel() {
        MultipartFile file = new MockMultipartFile(
                "file",
                "empty.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new byte[0]
        );

        assertThatThrownBy(() -> excelFileParser.parse(file))
                .isInstanceOf(Exception.class);
    }

    private byte[] createTestExcelFile() throws Exception {
        XSSFWorkbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Awards");

        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("employeeId");
        headerRow.createCell(1).setCellValue("employeeFullName");
        headerRow.createCell(2).setCellValue("awardId");
        headerRow.createCell(3).setCellValue("awardName");
        headerRow.createCell(4).setCellValue("receivedDate");

        Row row1 = sheet.createRow(1);
        row1.createCell(0).setCellValue(1);
        row1.createCell(1).setCellValue("Иван Иванов");
        row1.createCell(2).setCellValue(101);
        row1.createCell(3).setCellValue("Best Employee");
        row1.createCell(4).setCellValue("2024-01-15");

        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        workbook.write(stream);
        workbook.close();

        return stream.toByteArray();
    }

    @Test
    @DisplayName("Should parse valid Excel file")
    void testParse_ValidExcel() throws Exception {
        byte[] excelContent = createTestExcelFile();
        MultipartFile file = new MockMultipartFile(
                "file",
                "awards.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                excelContent
        );

        List<AwardRecordDto> records = excelFileParser.parse(file);

        assertThat(records).isNotEmpty();
        assertThat(records.get(0).employeeId()).isEqualTo(1L);
        assertThat(records.get(0).awardName()).isEqualTo("Best Employee");
    }
}
