// edu/demo/edubackend/dto/FeedbackDto.java
package edu.demo.edubackend.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class FeedbackDto {
    private Long id;
    private Long courseId;
    private Long studentId;
    private String title;
    private String content;
    private String createdAt; // ISO 字符串
}
