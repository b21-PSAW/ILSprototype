package edu.demo.edubackend.api;

import edu.demo.edubackend.dto.*;
import edu.demo.edubackend.entity.QuizRecord;
import edu.demo.edubackend.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/quiz")
public class QuizController {

    private final QuizService quizService;
    private final QuestionGenerationService questionGenerationService;

    @Autowired
    public QuizController(QuizService quizService, QuestionGenerationService questionGenerationService) {
        this.quizService = quizService;
        this.questionGenerationService = questionGenerationService;
    }

    @GetMapping("/generate/{courseKey}")
    public ResponseEntity<?> generateQuiz(@PathVariable String courseKey) {
        List<Map<String, Object>> rawResult = questionGenerationService.generateQuestions(courseKey);

        return ResponseEntity.ok(rawResult);
    }

    @PostMapping("/submit/{courseId}")
    public ResponseEntity<QuizResultDTO> submitQuiz(
            @PathVariable Long courseId,
            @RequestBody Map<String, Map<Integer, String>> payload) {

        Map<Integer, String> userAnswers = payload.get("userAnswers");
        Map<Integer, String> gptAnswers = payload.get("gptAnswers");

        QuizRecord record = quizService.saveQuizResult(courseId, userAnswers, gptAnswers);

        QuizResultDTO dto = new QuizResultDTO();
        dto.setCorrectAnswers(record.getCorrectAnswers());
        dto.setTotalQuestions(record.getTotalQuestions());
        dto.setScore(record.getCorrectAnswers() + "/" + record.getTotalQuestions());
        dto.setCompletedAt(record.getCompletedAt());
        dto.setCourseTitle(record.getCourse().getTitle());


        return ResponseEntity.ok(dto);
    }

    @GetMapping("/history")
    public ResponseEntity<List<QuizHistoryDTO>> getAllHistory() {
        List<QuizRecord> records = quizService.getRecentUserQuizHistory();

        List<QuizHistoryDTO> dtos = records.stream().map(record -> {
            QuizHistoryDTO dto = new QuizHistoryDTO();
            dto.setCourseTitle(record.getCourse().getTitle());
            dto.setScore(record.getCorrectAnswers() + "/" + record.getTotalQuestions());
            dto.setTotalQuestions(record.getTotalQuestions());
            dto.setCorrectAnswers(record.getCorrectAnswers());
            dto.setCompletedAt(record.getCompletedAt());
            return dto;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }
}

