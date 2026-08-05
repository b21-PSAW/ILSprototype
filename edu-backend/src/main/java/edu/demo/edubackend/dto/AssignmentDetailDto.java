package edu.demo.edubackend.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentDetailDto {
    private Long id;
    private String title;
    private String description;
    private String rubric;
    private Double mark;
    private String dueDate;  // 使用字符串更方便前端展示，例如 "2025-11-05T23:59:00"
}
