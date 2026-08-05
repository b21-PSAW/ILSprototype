package edu.demo.edubackend.dto;

public record FileInfoDto(
    Long fileId,
    String originalName,
    String downloadUrl,
    Long fileSize,
    String fileType
) {}

