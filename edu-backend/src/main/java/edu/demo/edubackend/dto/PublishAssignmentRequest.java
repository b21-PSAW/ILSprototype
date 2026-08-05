package edu.demo.edubackend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PublishAssignmentRequest(
    String title,           // 必填
    Long courseId,          // 必填
    LocalDateTime dueDate,  // 必填
    String description,     // 可选
    String rubric,          // 可选
    BigDecimal mark         // 可选
) {}

