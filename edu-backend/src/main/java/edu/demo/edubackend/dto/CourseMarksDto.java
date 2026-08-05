// edu/demo/edubackend/dto/CourseMarksDto.java
package edu.demo.edubackend.dto;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CourseMarksDto {
    private Long courseId;
    private String courseTitle;
    private Double totalPoints;                 // 课程内所有作业 mark 之和
    private List<AssignmentMarkDto> assignments;
}
