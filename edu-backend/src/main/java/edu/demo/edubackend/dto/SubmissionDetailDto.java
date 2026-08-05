package edu.demo.edubackend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SubmissionDetailDto(
    Long submissionId,
    Long assignmentId,
    String assignmentTitle,
    Long studentId,
    String studentName,
    String studentEmail,
    BigDecimal grade,
    String feedback,
    LocalDateTime submittedAt,
    FileInfoDto fileInfo
) {}

