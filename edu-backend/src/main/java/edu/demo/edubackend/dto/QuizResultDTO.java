package edu.demo.edubackend.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class QuizResultDTO {
    private int correctAnswers;
    private int totalQuestions;
    private String score; // e.g., "4/5"
    private LocalDateTime completedAt;
    private String courseTitle;
}

