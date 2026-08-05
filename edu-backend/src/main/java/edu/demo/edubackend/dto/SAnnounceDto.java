// src/main/java/edu/demo/edubackend/dto/SAnnounceDto.java
package edu.demo.edubackend.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class SAnnounceDto {
    private Long id;
    private String title;
    private String content;
    private String courseName;
    private String instructorName;
    private String createdAt; // ISO 字符串
}
