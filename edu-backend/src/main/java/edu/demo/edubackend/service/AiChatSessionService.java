package edu.demo.edubackend.service;

import edu.demo.edubackend.dto.ChatSessionDto;
import edu.demo.edubackend.entity.User;
import edu.demo.edubackend.entity.ChatSession;
import edu.demo.edubackend.repo.ChatSessionRepo;
import edu.demo.edubackend.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDateTime;


@Service
@RequiredArgsConstructor
public class AiChatSessionService {

    private final ChatSessionRepo chatSessionRepo;
    private final UserRepo userRepo;


    public List<ChatSessionDto> getSessionsByStudentEmail(String email) {
        User student = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return chatSessionRepo.findByStudentOrderByCreatedAtDesc(student)
                .stream()
                .map(ChatSessionDto::fromEntity)
                .collect(Collectors.toList());
    }


    public void deleteSession(Long sessionId) {
        chatSessionRepo.deleteById(sessionId);
    }

    public ChatSessionDto createNewSession(String studentEmail, String course) {
        User student = userRepo.findByEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        ChatSession session = ChatSession.builder()
                .student(student)
                .course(course)
                .title("Chat on " + course)
                .createdAt(LocalDateTime.now())
                .build();

        ChatSession saved = chatSessionRepo.save(session);
        return new ChatSessionDto(saved);
    }
}

