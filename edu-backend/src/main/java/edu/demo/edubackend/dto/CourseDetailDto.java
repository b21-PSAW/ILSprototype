package edu.demo.edubackend.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CourseDetailDto {

    private Long id;
    private String title;
    private String description;
    private String instructorName;
    private String createdAt; // 建议转为字符串返回给前端
}
