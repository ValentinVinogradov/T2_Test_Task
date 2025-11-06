package com.vinogradovbackend.t2testtask.feature.award;

import com.vinogradovbackend.t2testtask.feature.award.dto.FileUploadResponseDto;
import com.vinogradovbackend.t2testtask.shared.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@ExtendWith(MockitoExtension.class)
class AwardControllerTest {

    @Mock
    private AwardServiceImpl awardService;

    @InjectMocks
    private AwardController awardController;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(awardController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("Should upload file successfully and return 200")
    void testUploadAwardsFile_Success() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "awards.csv",
                "text/csv",
                "employeeId,employeeFullName,awardId,awardName,receivedDate\\n1,Test User,100,Test Award,2024-01-01".getBytes()
        );

        FileUploadResponseDto response = new FileUploadResponseDto(
                "File processed successfully",
                1,
                1,
                0
            );

        when(awardService.processAwardFile(any())).thenReturn(response);

        mockMvc.perform(multipart("/api/v1/awards/upload").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("File processed successfully"))
                .andExpect(jsonPath("$.totalRecords").value(1))
                .andExpect(jsonPath("$.processedRecords").value(1))
                .andExpect(jsonPath("$.skippedRecords").value(0));
    }

    @Test
    @DisplayName("Should return 400 for empty file")
    void testUploadAwardsFile_EmptyFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "awards.csv",
                "text/csv",
                new byte[0]
        );

        when(awardService.processAwardFile(any()))
                .thenThrow(new IllegalArgumentException("File is empty"));

        mockMvc.perform(multipart("/api/v1/awards/upload").file(file))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 for unsupported file format")
    void testUploadAwardsFile_UnsupportedFormat() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "awards.txt",
                "text/plain",
                "test content".getBytes()
        );

        when(awardService.processAwardFile(any()))
                .thenThrow(new IllegalArgumentException("Unsupported file format"));

        mockMvc.perform(multipart("/api/v1/awards/upload").file(file))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should skip non-existing employees")
    void testUploadAwardsFile_SkipNonExistingEmployees() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "awards.csv",
                "text/csv",
                "employeeId,employeeFullName,awardId,awardName,receivedDate\\n1,Test,100,Award,2024-01-01".getBytes()
        );

        FileUploadResponseDto response = new FileUploadResponseDto(
                "File processed successfully",
                2,
                1,
                1
            );

        when(awardService.processAwardFile(any())).thenReturn(response);

        mockMvc.perform(multipart("/api/v1/awards/upload").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.skippedRecords").value(1));
    }
}
