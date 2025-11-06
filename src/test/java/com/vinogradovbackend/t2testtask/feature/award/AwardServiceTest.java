package com.vinogradovbackend.t2testtask.feature.award;

import com.vinogradovbackend.t2testtask.feature.award.dto.AwardRecordDto;
import com.vinogradovbackend.t2testtask.feature.award.dto.FileUploadResponseDto;
import com.vinogradovbackend.t2testtask.feature.employee.Employee;
import com.vinogradovbackend.t2testtask.feature.employee.EmployeeService;
import com.vinogradovbackend.t2testtask.feature.employee.EmployeeServiceImpl;
import com.vinogradovbackend.t2testtask.infrastructure.parser.FileParser;
import com.vinogradovbackend.t2testtask.shared.exception.FileProcessingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AwardService Tests")
class AwardServiceTest {

    @Mock
    private List<FileParser> fileParsers;

    @Mock
    private AwardRepository awardRepository;

    @Mock
    private EmployeeServiceImpl employeeService;

    @Mock
    private FileParser csvFileParser;

    @Mock
    private MultipartFile multipartFile;

    @InjectMocks
    private AwardServiceImpl awardService;

    private Employee employee1;
    private Employee employee2;
    private AwardRecordDto awardRecord1;
    private AwardRecordDto awardRecord2;

    @BeforeEach
    void setUp() {
        employee1 = new Employee();
        employee1.setId(1L);
        employee1.setFullName("Иван Иванов");

        employee2 = new Employee();
        employee2.setId(2L);
        employee2.setFullName("Петр Петров");

        awardRecord1 = new AwardRecordDto(
                1L,
                "Иван Иванов",
                101L,
                "Best Employee",
                LocalDate.of(2024, 1, 15)
            );

        awardRecord2 = new AwardRecordDto(
                2L,
                "Петр Петров",
                102L,
                "Innovation Award",
                LocalDate.of(2024, 2, 20)
            );
    }

    @Test
    @DisplayName("Should process file and save awards successfully")
    void testProcessAwardFile_Success() {
        when(multipartFile.getOriginalFilename()).thenReturn("awards.csv");
        when(multipartFile.isEmpty()).thenReturn(false);

        when(fileParsers.stream()).thenReturn(Arrays.stream(new FileParser[]{csvFileParser}));
        when(csvFileParser.supports("awards.csv")).thenReturn(true);
        when(csvFileParser.parse(multipartFile)).thenReturn(Arrays.asList(awardRecord1, awardRecord2));

        Map<Long, Employee> employees = Map.of(
                1L, employee1,
                2L, employee2
        );
        when(employeeService.findAllByIds(any())).thenReturn(employees);

        Award award1 = new Award();
        award1.setId(1L);
        award1.setExternalAwardId(101L);
        award1.setAwardName("Best Employee");
        award1.setReceivedDate(LocalDate.of(2024, 1, 15));
        award1.setEmployee(employee1);

        Award award2 = new Award();
        award2.setId(2L);
        award2.setExternalAwardId(102L);
        award2.setAwardName("Innovation Award");
        award2.setReceivedDate(LocalDate.of(2024, 2, 20));
        award2.setEmployee(employee2);

        when(awardRepository.saveAll(any()))
                .thenReturn(Arrays.asList(award1, award2));


        FileUploadResponseDto response = awardService.processAwardFile(multipartFile);

        assertThat(response).isNotNull();
        assertThat(response.message()).isEqualTo("File processed successfully");
        assertThat(response.totalRecords()).isEqualTo(2);
        assertThat(response.processedRecords()).isEqualTo(2);
        assertThat(response.skippedRecords()).isEqualTo(0);

        verify(awardRepository, times(1)).saveAll(any());
    }

    @Test
    @DisplayName("Should skip awards for non-existing employees")
    void testProcessAwardFile_SkipNonExistingEmployees() {
        AwardRecordDto nonExistingRecord = new AwardRecordDto(
                999L,
                "Non Existing",
                999L,
                "Test Award",
                LocalDate.of(2024, 3, 1)
            );

        when(multipartFile.getOriginalFilename()).thenReturn("awards.csv");
        when(multipartFile.isEmpty()).thenReturn(false);

        when(fileParsers.stream()).thenReturn(Arrays.stream(new FileParser[]{csvFileParser}));
        when(csvFileParser.supports("awards.csv")).thenReturn(true);
        when(csvFileParser.parse(multipartFile)).thenReturn(Arrays.asList(awardRecord1, nonExistingRecord));

        Map<Long, Employee> employees = Map.of(1L, employee1);
        when(employeeService.findAllByIds(any())).thenReturn(employees);

        Award award1 = new Award();
        award1.setId(1L);
        award1.setExternalAwardId(101L);
        award1.setAwardName("Best Employee");
        award1.setReceivedDate(LocalDate.of(2024, 1, 15));
        award1.setEmployee(employee1);


        when(awardRepository.saveAll(any()))
                .thenReturn(Collections.singletonList(
                award1
        ));

        FileUploadResponseDto response = awardService.processAwardFile(multipartFile);

        assertThat(response.totalRecords()).isEqualTo(2);
        assertThat(response.processedRecords()).isEqualTo(1);
        assertThat(response.skippedRecords()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should throw exception for empty file")
    void testProcessAwardFile_EmptyFile() {
        when(multipartFile.isEmpty()).thenReturn(true);

        assertThatThrownBy(() -> awardService.processAwardFile(multipartFile))
                .isInstanceOf(FileProcessingException.class)
                .hasMessage("File is empty or not provided");
    }

    @Test
    @DisplayName("Should throw exception for null file")
    void testProcessAwardFile_NullFile() {
        assertThatThrownBy(() -> awardService.processAwardFile(null))
                .isInstanceOf(FileProcessingException.class)
                .hasMessage("File is empty or not provided");
    }

    @Test
    @DisplayName("Should throw exception for unsupported file format")
    void testProcessAwardFile_UnsupportedFormat() {
        when(multipartFile.getOriginalFilename()).thenReturn("awards.txt");
        when(multipartFile.isEmpty()).thenReturn(false);

        when(fileParsers.stream()).thenReturn(Arrays.stream(new FileParser[]{csvFileParser}));
        when(csvFileParser.supports("awards.txt")).thenReturn(false);

        assertThatThrownBy(() -> awardService.processAwardFile(multipartFile))
                .isInstanceOf(FileProcessingException.class)
                .hasMessage("Unsupported file format. Please upload CSV or Excel file");
    }

    @Test
    @DisplayName("Should handle file with no valid records")
    void testProcessAwardFile_NoValidRecords() {
        when(multipartFile.getOriginalFilename()).thenReturn("awards.csv");
        when(multipartFile.isEmpty()).thenReturn(false);

        when(fileParsers.stream()).thenReturn(Arrays.stream(new FileParser[]{csvFileParser}));
        when(csvFileParser.supports("awards.csv")).thenReturn(true);
        when(csvFileParser.parse(multipartFile)).thenReturn(Collections.emptyList());

        FileUploadResponseDto response = awardService.processAwardFile(multipartFile);

        assertThat(response.message()).isEqualTo("No valid records found in file");
        assertThat(response.totalRecords()).isEqualTo(0);
        assertThat(response.processedRecords()).isEqualTo(0);
    }
}
