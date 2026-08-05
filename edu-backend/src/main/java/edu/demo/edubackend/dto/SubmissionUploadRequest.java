package edu.demo.edubackend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter @Setter
public class SubmissionUploadRequest {
    @NotNull private Long assignmentId;
    @NotNull private Long studentId;
    @NotNull private MultipartFile file; // 必须是 PDF
}
