package edu.demo.edubackend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TAnnouncementDto {
    
    private Long id;
    private String title;
    private String content;
    private Long courseId;
    private String courseName;
    private String createdAt; // ISO 字符串格式
}

