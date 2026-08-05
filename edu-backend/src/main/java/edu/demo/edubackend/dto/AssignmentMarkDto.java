package edu.demo.edubackend.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AssignmentMarkDto {
    private Long assignmentId;
    private String title;
    private String dueDate;          // ISO 字符串
    private String submittedAt;      // 可能为 null
    private String submissionStatus; // "Pending" | "Submitted" | "Late" | "Missing"
    private Double pointsPossible;   // assignment.mark → double
    private Double studentScore;     // submission.grade → double，可能为 null
    private Double weightPercent;    // (mark / sum(mark)) * 100，保留 double
}
