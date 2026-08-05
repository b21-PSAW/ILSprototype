package edu.demo.edubackend.service;

import dev.langchain4j.model.openai.OpenAiChatModel;
import edu.demo.edubackend.entity.AiChatRecord;
import edu.demo.edubackend.entity.ChatSession;
import edu.demo.edubackend.entity.User;
import edu.demo.edubackend.repo.AiChatRecordRepo;
import edu.demo.edubackend.repo.ChatSessionRepo;
import edu.demo.edubackend.repo.UserRepo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AiTutorService {

    private final CourseKnowledgeBaseService knowledgeBase;
    private final AiChatRecordRepo aiChatRecordRepo;
    private final ChatSessionRepo chatSessionRepo;
    private final UserRepo userRepo;
    private final OpenAiChatModel gptModel;

    public AiTutorService(
            @Value("${openai.api.key}") String apiKey,
            CourseKnowledgeBaseService knowledgeBase,
            AiChatRecordRepo aiChatRecordRepo,
            ChatSessionRepo chatSessionRepo,
            UserRepo userRepo) {

        this.knowledgeBase = knowledgeBase;
        this.aiChatRecordRepo = aiChatRecordRepo;
        this.chatSessionRepo = chatSessionRepo;
        this.userRepo = userRepo;

        this.gptModel = OpenAiChatModel.builder()
                .apiKey(apiKey)
                .modelName("gpt-3.5-turbo")
                .temperature(0.4)
                .build();
    }

    public String ask(Long studentId, String course, String question, Long sessionId) {
        User student = userRepo.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        ChatSession session;

        if (sessionId != null) {
            session = chatSessionRepo.findById(sessionId)
                    .orElseThrow(() -> new RuntimeException("Session not found"));
        } else {
            session = ChatSession.builder()
                    .student(student)
                    .course(course)
                    .title("Chat on " + course)
                    .createdAt(LocalDateTime.now())
                    .build();
            chatSessionRepo.save(session);
        }


        String knowledge = knowledgeBase.getKnowledgeByCourse(course);
        String prompt = String.format("""
        You are an intelligent AI tutor...
        Course: %s
        ---
        %s
        ---
        Question: %s
    """, course, knowledge, question);

        String answer = gptModel.generate(prompt);

        AiChatRecord record = AiChatRecord.builder()
                .course(course)
                .question(question)
                .answer(answer)
                .student(student)
                .session(session)
                .build();

        aiChatRecordRepo.save(record);

        return answer;
    }

}


