// edu/demo/edubackend/dto/FeedbackCreateRequest.java
package edu.demo.edubackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class FeedbackCreateRequest {
    @NotNull
    private Long courseId;

    @NotBlank
    private String title;

    @NotBlank
    private String content;
}
