package com.vinogradovbackend.t2testtask.feature.award;

import com.vinogradovbackend.t2testtask.feature.award.dto.FileUploadResponseDto;
import org.springframework.web.multipart.MultipartFile;

public interface AwardService {
    FileUploadResponseDto processAwardFile(MultipartFile file);
}
