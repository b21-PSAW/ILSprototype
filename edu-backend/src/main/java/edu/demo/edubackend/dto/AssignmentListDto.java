package edu.demo.edubackend.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentListDto {
    private Long id;
    private String title;
    private Double mark;
    private String dueDate;  // 如果你的 Assignment 实体里是 LocalDateTime，也可以改成 LocalDateTime
    private String submissionStatus; // "Pending" | "Submitted" | "Late" | "Missing"
}
