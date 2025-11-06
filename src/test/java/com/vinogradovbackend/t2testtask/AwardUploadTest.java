package com.vinogradovbackend.t2testtask;

import com.vinogradovbackend.t2testtask.feature.employee.Employee;
import com.vinogradovbackend.t2testtask.feature.employee.EmployeeRepository;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.io.ByteArrayOutputStream;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = T2testtaskApplication.class)
@AutoConfigureMockMvc
public class AwardUploadTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    private Long employeeId1;
    private Long employeeId2;

    @BeforeEach
    void setUp() {
        employeeRepository.deleteAll();
        Employee employee1 = new Employee();
        employee1.setFullName("Иван Иванов");
        Employee employee2 = new Employee();
        employee2.setFullName("Петр Петров");

        employeeRepository.save(employee1);
        employeeRepository.save(employee2);

        this.employeeId1 = employee1.getId();
        this.employeeId2 = employee2.getId();
    }

    @AfterEach
    void tearDown() {
        employeeRepository.deleteAll();
    }

    @Test
    void testSuccessfulCsvUpload() throws Exception {
        String csvContent = String.format("""
        employeeId,employeeFullName,awardId,awardName,receivedDate
        %d,Иван Иванов,101,Employee of the Month,2024-01-15
        %d,Петр Петров,102,Innovation Award,2024-02-20
        """, employeeId1, employeeId2);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "awards.csv",
                MediaType.MULTIPART_FORM_DATA_VALUE,
                csvContent.getBytes());

        mvc.perform(multipart("/api/v1/awards/upload")
                        .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.processedRecords").value(2))
                .andExpect(jsonPath("$.skippedRecords").value(0));
    }


    @Test
    void testSkipInvalidEmployees() throws Exception {
        String csvContent = "employeeId,employeeFullName,awardId,awardName,receivedDate\n" +
                "999,Некоторые Имя,999,Test Award,2024-06-01\n";

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "awards.csv",
                MediaType.MULTIPART_FORM_DATA_VALUE,
                csvContent.getBytes());

        mvc.perform(multipart("/api/v1/awards/upload")
                        .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.skippedRecords").value(1))
                .andExpect(jsonPath("$.processedRecords").value(0));
    }

    @Test
    void testXlsxUpload() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Awards");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Employee ID");
            header.createCell(1).setCellValue("Full Name");
            header.createCell(2).setCellValue("External Award ID");
            header.createCell(3).setCellValue("Award Name");
            header.createCell(4).setCellValue("Received Date");

            Row data = sheet.createRow(1);
            data.createCell(0).setCellValue(1);
            data.createCell(1).setCellValue("Иван Иванов");
            data.createCell(2).setCellValue(101);
            data.createCell(3).setCellValue("Best Employee");
            data.createCell(4).setCellValue("2024-01-15");

            workbook.write(out);
        }

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "awards.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                out.toByteArray()
        );

        mvc.perform(multipart("/api/v1/awards/upload")
                        .file(file)
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("File processed successfully"));
    }

    @Test
    void testInvalidFormat() throws Exception {
        String invalidContent = "invalid content";

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "invalid.txt",
                MediaType.TEXT_PLAIN_VALUE,
                invalidContent.getBytes());

        mvc.perform(multipart("/api/v1/awards/upload")
                        .file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("File Processing Error"));
    }

    @Test
    void testEmptyFile() throws Exception {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file", "empty.csv", MediaType.MULTIPART_FORM_DATA_VALUE, new byte[0]);

        mvc.perform(multipart("/api/v1/awards/upload")
                        .file(emptyFile))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("File is empty or not provided"));
    }
}
