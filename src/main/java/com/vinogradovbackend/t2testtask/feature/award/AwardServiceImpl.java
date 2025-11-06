package com.vinogradovbackend.t2testtask.feature.award;

import com.vinogradovbackend.t2testtask.feature.award.dto.AwardRecordDto;
import com.vinogradovbackend.t2testtask.feature.award.dto.FileUploadResponseDto;
import com.vinogradovbackend.t2testtask.feature.employee.Employee;
import com.vinogradovbackend.t2testtask.feature.employee.EmployeeServiceImpl;
import com.vinogradovbackend.t2testtask.shared.exception.FileProcessingException;
import com.vinogradovbackend.t2testtask.infrastructure.parser.FileParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AwardServiceImpl implements AwardService{
    private static final Logger log = LoggerFactory.getLogger(AwardServiceImpl.class);

    private final List<FileParser> fileParsers;
    private final EmployeeServiceImpl employeeService;
    private final AwardRepository awardRepository;

    public AwardServiceImpl(List<FileParser> fileParsers,
                            EmployeeServiceImpl employeeService,
                            AwardRepository awardRepository) {
        this.fileParsers = fileParsers;
        this.employeeService = employeeService;
        this.awardRepository = awardRepository;
    }

    @Override
    @Transactional
    public FileUploadResponseDto processAwardFile(MultipartFile file) {
        validateFile(file);
        log.info("Starting file processing: {}", file.getOriginalFilename());


        FileParser parser = fileParsers.stream()
                .filter(p -> p.supports(file.getOriginalFilename()))
                .findFirst()
                .orElseThrow(() -> new FileProcessingException(
                        "Unsupported file format. Please upload CSV or Excel file"));

        List<AwardRecordDto> awardRecords = parser.parse(file);

        if (awardRecords.isEmpty()) {
            log.warn("No valid records found in file: {}", file.getOriginalFilename());
            return new FileUploadResponseDto(
                    "No valid records found in file",
                    0,
                    0,
                    0
            );
        }

        Set<Long> employeeIds = awardRecords.stream()
                .map(AwardRecordDto::employeeId)
                .collect(Collectors.toSet());

        Map<Long, Employee> existingEmployees =
                employeeService.findAllByIds(employeeIds);

        List<Award> awardsToSave = awardRecords.stream()
                .filter(dto -> {
                    if (!existingEmployees.containsKey(dto.employeeId())) {
                        log.warn("Employee with ID {} not found in database. Skipping award.",
                                dto.employeeId());
                        return false;
                    }
                    return true;
                })
                .map(dto -> mapToEntity(dto, existingEmployees.get(dto.employeeId())))
                .toList();

        awardRepository.saveAll(awardsToSave);

        int processedCount = awardsToSave.size();
        int skippedCount = awardRecords.size() - processedCount;

        log.info("File processing completed. Total: {}, Processed: {}, Skipped: {}",
                awardRecords.size(), processedCount, skippedCount);

        return new FileUploadResponseDto("File processed successfully",
                awardRecords.size(),
                processedCount,
                skippedCount
        );
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new FileProcessingException("File is empty or not provided");
        }

        String filename = file.getOriginalFilename();
        if (filename == null || filename.isBlank()) {
            throw new FileProcessingException("Invalid filename");
        }

        log.debug("File validation passed: {}, size: {} bytes", filename, file.getSize());
    }

    private Award mapToEntity(AwardRecordDto dto, Employee employee) {
        Award award = new Award();
        award.setExternalAwardId(dto.awardId());
        award.setAwardName(dto.awardName());
        award.setReceivedDate(dto.receivedDate());
        award.setEmployee(employee);
        return award;
    }
}
