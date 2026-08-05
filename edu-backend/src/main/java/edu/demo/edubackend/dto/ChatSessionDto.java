package edu.demo.edubackend.dto;

import edu.demo.edubackend.entity.ChatSession;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
public class ChatSessionDto {

    private Long sessionId;
    private String title;
    private String course;
    private LocalDateTime createdAt;

    private List<RecordData> records;

    public ChatSessionDto(ChatSession session) {
        this.sessionId = session.getId();
        this.title = session.getTitle();
        this.course = session.getCourse();
        this.createdAt = session.getCreatedAt();

        this.records = session.getRecords() == null ? List.of() :
                session.getRecords()
                        .stream()
                        .map(r -> new RecordData(
                                r.getId(),
                                r.getCourse(),
                                r.getQuestion(),
                                r.getAnswer(),
                                r.getCreatedAt()
                        ))
                        .collect(Collectors.toList());
    }

    @Getter
    @Setter
    public static class RecordData {
        private Long id;
        private String course;
        private String question;
        private String answer;
        private LocalDateTime createdAt;

        public RecordData(Long id, String course, String question, String answer, LocalDateTime createdAt) {
            this.id = id;
            this.course = course;
            this.question = question;
            this.answer = answer;
            this.createdAt = createdAt;
        }
    }

    public static ChatSessionDto fromEntity(ChatSession session) {
        return new ChatSessionDto(session);
    }
}
