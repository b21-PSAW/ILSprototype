package edu.demo.edubackend.service;

import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class QuestionGenerationService {

    @Autowired
    private CourseKnowledgeBaseService courseKnowledgeBaseService;

    @Value("${openai.api.key}")
    private String openAiApiKey;

    public List<Map<String, Object>> generateQuestions(String courseKey) {
        try {
            String knowledgeText = courseKnowledgeBaseService.getKnowledgeByCourse(courseKey);
            if (knowledgeText == null || knowledgeText.isEmpty()) {
                return List.of(Map.of("error", "No knowledge content found for course: " + courseKey));
            }

            OpenAiChatModel model = OpenAiChatModel.builder()
                    .apiKey(openAiApiKey)
                    .modelName("gpt-3.5-turbo")
                    .temperature(0.7)
                    .build();

            String prompt = """
                    You are an intelligent teaching assistant.
                    Based on the following course material for "%s":
                    ---
                    %s
                    ---
                    Generate 5 multiple-choice questions (MCQs).
                    Each question should have:
                      - question: the text of the question
                      - options: 4 choices labeled A–D
                      - correctAnswer: one of A–D
                      - explanation: short analysis or reason
                    Return ONLY a strict JSON array of 5 objects.
                    """.formatted(courseKey, knowledgeText);

            String response = model.generate(prompt);

            return List.of(Map.of("rawOutput", response));

        } catch (Exception e) {
            e.printStackTrace();
            return List.of(Map.of("error", e.getMessage()));
        }
    }
}
