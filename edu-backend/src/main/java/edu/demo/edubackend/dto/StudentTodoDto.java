package edu.demo.edubackend.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StudentTodoDto {
    private Long assignmentId;
    private String assignmentTitle;
    private String courseTitle;
    private String dueDate; // 字符串方便前端直接显示
}
