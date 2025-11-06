package com.vinogradovbackend.t2testtask.feature.award;


import com.vinogradovbackend.t2testtask.feature.award.dto.FileUploadResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/awards")
@Tag(name = "Awards", description = "Employee Awards Management API")
public class AwardController {
    private static final Logger log = LoggerFactory.getLogger(AwardController.class);

    private final AwardServiceImpl awardService;

    public AwardController(AwardServiceImpl awardService) {
        this.awardService = awardService;
    }

    @Operation(
            summary = "Upload awards file",
            description = "Upload CSV or Excel file with employee awards. " +
                    "Awards for non-existing employees will be skipped."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "File processed successfully",
                    content = @Content(schema = @Schema(implementation = FileUploadResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid file or file processing error"
            ),
            @ApiResponse(
                    responseCode = "413",
                    description = "File size exceeds maximum limit"
            )
    })
    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<FileUploadResponseDto> uploadAwardsFile(
            @Parameter(description = "CSV or Excel file with awards data", required = true)
            @RequestParam("file") MultipartFile file) {

        log.info("Received file upload request: {}", file.getOriginalFilename());

        FileUploadResponseDto response = awardService.processAwardFile(file);

        return ResponseEntity.ok(response);
    }
}
