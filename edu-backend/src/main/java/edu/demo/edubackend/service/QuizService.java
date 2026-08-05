package edu.demo.edubackend.service;

import edu.demo.edubackend.entity.*;
import edu.demo.edubackend.repo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.time.LocalDateTime;

@Service
public class QuizService {

    @Autowired
    private QuizRecordRepo quizRecordRepo;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private CourseRepository courseRepository;

    public QuizRecord saveQuizResult(Long courseId,
                                     Map<Integer, String> userAnswers,
                                     Map<Integer, String> gptAnswers) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        User currentUser = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + email));

        int total = userAnswers.size();
        int correct = 0;

        for (Map.Entry<Integer, String> entry : userAnswers.entrySet()) {
            Integer questionNo = entry.getKey();
            String userChoice = entry.getValue();
            String correctChoice = gptAnswers.get(questionNo);

            if (correctChoice != null && correctChoice.equalsIgnoreCase(userChoice)) {
                correct++;
            }
        }

        QuizRecord record = new QuizRecord();
        record.setCourse(courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found")));
        record.setStudent(currentUser);
        record.setTotalQuestions(total);
        record.setCorrectAnswers(correct);
        record.setCompletedAt(LocalDateTime.now());

        quizRecordRepo.save(record);

        List<QuizRecord> userRecords = quizRecordRepo.findByStudentId(currentUser.getId());
        if (userRecords.size() > 12) {
            userRecords.sort(Comparator.comparing(QuizRecord::getCompletedAt));
            List<QuizRecord> toDelete = userRecords.subList(0, userRecords.size() - 12);
            quizRecordRepo.deleteAll(toDelete);
        }

        return record;
    }

    public List<QuizRecord> getRecentUserQuizHistory() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        User currentUser = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<QuizRecord> records = quizRecordRepo.findTop12ByStudentIdOrderByCompletedAtDesc(currentUser.getId());

        return records;
    }

}


