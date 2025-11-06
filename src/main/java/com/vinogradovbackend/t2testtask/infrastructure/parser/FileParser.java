package com.vinogradovbackend.t2testtask.infrastructure.parser;

import com.vinogradovbackend.t2testtask.feature.award.dto.AwardRecordDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


public interface FileParser {
    List<AwardRecordDto> parse(MultipartFile file);

    boolean supports(String filename);
}
