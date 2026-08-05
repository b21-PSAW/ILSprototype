package edu.demo.edubackend.dto;

public record PublishAssignmentResponse(
    Long assignmentId,
    String title,
    String message
) {}

