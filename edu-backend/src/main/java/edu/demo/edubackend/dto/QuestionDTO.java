package edu.demo.edubackend.dto;

import lombok.Data;
import java.util.Map;

@Data
public class QuestionDTO {
    private String question;
    private Map<String, String> options; // A–D
    private String correctAnswer;
    private String explanation;
}

