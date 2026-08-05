package edu.demo.edubackend.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class QuizHistoryDTO {
    private String courseTitle;
    private String score;
    private int totalQuestions;
    private int correctAnswers;
    private LocalDateTime completedAt;
}
