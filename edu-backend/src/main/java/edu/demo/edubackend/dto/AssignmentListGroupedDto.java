// edu/demo/edubackend/dto/AssignmentListGroupedDto.java
package edu.demo.edubackend.dto;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AssignmentListGroupedDto {
    private Long courseId;
    private String courseTitle;        // 可选（方便前端显示）
    private List<AssignmentListDto> upcoming; // 未过截止
    private List<AssignmentListDto> past;     // 已过截止
}
