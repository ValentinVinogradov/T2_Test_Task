package com.vinogradovbackend.t2testtask.feature.award.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record AwardRecordDto(
        @NotNull(message = "Employee ID cannot be null")
        Long employeeId,

        @NotBlank(message = "Employee full name cannot be blank")
        String employeeFullName,

        @NotNull(message = "Award ID cannot be null")
        Long awardId,

        @NotBlank(message = "Award name cannot be blank")
        String awardName,

        @NotNull(message = "Received date cannot be null")
        LocalDate receivedDate
) {}
