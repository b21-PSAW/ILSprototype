package edu.demo.edubackend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@AllArgsConstructor
public class SubmissionUploadResponse {
    private final Long submissionId;
    private final Long subfileId;
    private final String fileNameOriginal;   // 对齐实体字段
    private final String filePathOnServer;   // 对齐实体字段
    private final Long fileSize;             // 对齐实体字段
    private final String fileType;           // 对齐实体字段
}
