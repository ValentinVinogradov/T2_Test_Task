package com.vinogradovbackend.t2testtask.feature.award.dto;


public record FileUploadResponseDto(
        String message,
        int totalRecords,
        int processedRecords,
        int skippedRecords
) {}
