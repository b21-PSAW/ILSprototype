package edu.demo.edubackend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SubmissionSummaryDto(
    Long submissionId,
    Long studentId,
    String studentName,
    String studentEmail,
    LocalDateTime submittedAt,
    BigDecimal grade,
    boolean hasFile
) {}

