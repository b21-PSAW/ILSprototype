package edu.demo.edubackend.service;

import dev.langchain4j.model.openai.OpenAiChatModel;
import edu.demo.edubackend.entity.ChatSession;
import edu.demo.edubackend.entity.User;
import edu.demo.edubackend.repo.AiChatRecordRepo;
import edu.demo.edubackend.repo.ChatSessionRepo;
import edu.demo.edubackend.repo.UserRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AiTutorServiceTest {

    @Mock CourseKnowledgeBaseService knowledgeBase;
    @Mock AiChatRecordRepo aiChatRecordRepo;
    @Mock ChatSessionRepo chatSessionRepo;
    @Mock UserRepo userRepo;

    // 不能在构造器里替换，因此用 Reflection 塞进去
    @Mock OpenAiChatModel gptModel;

    AiTutorService service;

    @BeforeEach
    void setUp() {
        // 用一个假的 key 构造，再用反射替换 gptModel
        service = new AiTutorService("fake-key", knowledgeBase, aiChatRecordRepo, chatSessionRepo, userRepo);
        ReflectionTestUtils.setField(service, "gptModel", gptModel);
    }

//    @Test
//    @DisplayName("sessionId 为空：创建新会话并保存聊天记录，返回模型答案")
//    void ask_createsNewSession_andSavesRecord_whenSessionIdNull() {
//        Long studentId = 100L;
//        String course = "ELEC5620";
//        String question = "What is EVM?";
//        String knowledge = "Earned Value Management basics";
//        String modelAnswer = "EVM is a project control technique...";
//
//        User stu = new User();
//        stu.setId(studentId);
//        stu.setEmail("stu@demo.edu");
//        stu.setName("Stu");
//
//        when(userRepo.findById(studentId)).thenReturn(Optional.of(stu));
//        when(knowledgeBase.getKnowledgeByCourse(course)).thenReturn(knowledge);
//        when(gptModel.generate(anyString())).thenReturn(modelAnswer);
//
//        // 保存新会话时返回带 id 的实体
//        ChatSession saved = ChatSession.builder()
//                .id(777L)
//                .student(stu)
//                .course(course)
//                .title("Chat on " + course)
//                .createdAt(LocalDateTime.now())
//                .build();
//        when(chatSessionRepo.save(any(ChatSession.class))).thenReturn(saved);
//
//        String ans = service.ask(studentId, course, question, null);
//
//        assertEquals(modelAnswer, ans);
//
//        // 新会话应被保存一次
//        verify(chatSessionRepo, times(1)).save(any(ChatSession.class));
//
//        // 聊天记录应被保存且字段合理
//        ArgumentCaptor<edu.demo.edubackend.entity.AiChatRecord> recCap =
//                ArgumentCaptor.forClass(edu.demo.edubackend.entity.AiChatRecord.class);
//        verify(aiChatRecordRepo).save(recCap.capture());
//        var rec = recCap.getValue();
//        assertEquals(course, rec.getCourse());
//        assertEquals(question, rec.getQuestion());
//        assertEquals(modelAnswer, rec.getAnswer());
//        assertEquals(stu, rec.getStudent());
//        assertEquals(saved, rec.getSession());
//    }

    @Test
    @DisplayName("sessionId 为空：创建新会话并保存聊天记录，返回模型答案")
    void ask_createsNewSession_andSavesRecord_whenSessionIdNull() {
        Long studentId = 100L;
        String course = "ELEC5620";
        String question = "What is EVM?";
        String knowledge = "Earned Value Management basics";
        String modelAnswer = "EVM is a project control technique...";

        User stu = new User();
        stu.setId(studentId);
        stu.setEmail("stu@demo.edu");
        stu.setName("Stu");

        when(userRepo.findById(studentId)).thenReturn(Optional.of(stu));
        when(knowledgeBase.getKnowledgeByCourse(course)).thenReturn(knowledge);
        when(gptModel.generate(anyString())).thenReturn(modelAnswer);

        // 不再依赖 save 的返回值做等号判断；允许返回同一个对象或新对象都行
        when(chatSessionRepo.save(any(ChatSession.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        String ans = service.ask(studentId, course, question, null);
        assertEquals(modelAnswer, ans);

        // 捕获真正传给 save() 的会话对象
        ArgumentCaptor<ChatSession> sessCap = ArgumentCaptor.forClass(ChatSession.class);
        verify(chatSessionRepo, times(1)).save(sessCap.capture());
        ChatSession sessionArg = sessCap.getValue();

        // 校验会话核心字段
        assertEquals(stu, sessionArg.getStudent());
        assertEquals(course, sessionArg.getCourse());
        assertEquals("Chat on " + course, sessionArg.getTitle());
        assertNotNull(sessionArg.getCreatedAt());

        // 校验保存的聊天记录关联的是同一个会话对象
        ArgumentCaptor<edu.demo.edubackend.entity.AiChatRecord> recCap =
                ArgumentCaptor.forClass(edu.demo.edubackend.entity.AiChatRecord.class);
        verify(aiChatRecordRepo).save(recCap.capture());
        var rec = recCap.getValue();
        assertEquals(course, rec.getCourse());
        assertEquals(question, rec.getQuestion());
        assertEquals(modelAnswer, rec.getAnswer());
        assertEquals(stu, rec.getStudent());
        assertSame(sessionArg, rec.getSession()); // 用同一引用断言
    }


    @Test
    @DisplayName("sessionId 存在：使用已有会话，不再创建新会话")
    void ask_usesExistingSession_whenSessionIdProvided() {
        Long studentId = 200L;
        Long sessionId = 888L;
        String course = "CS101";
        String question = "Explain Big-O";
        String knowledge = "Asymptotic complexity notes";
        String modelAnswer = "Big-O describes upper bound...";

        User stu = new User();
        stu.setId(studentId);

        ChatSession exists = ChatSession.builder()
                .id(sessionId)
                .student(stu)
                .course(course)
                .title("Chat on " + course)
                .createdAt(LocalDateTime.now().minusDays(1))
                .build();

        when(userRepo.findById(studentId)).thenReturn(Optional.of(stu));
        when(chatSessionRepo.findById(sessionId)).thenReturn(Optional.of(exists));
        when(knowledgeBase.getKnowledgeByCourse(course)).thenReturn(knowledge);
        when(gptModel.generate(anyString())).thenReturn(modelAnswer);

        String ans = service.ask(studentId, course, question, sessionId);
        assertEquals(modelAnswer, ans);

        // 不应再创建新会话
        verify(chatSessionRepo, never()).save(any(ChatSession.class));
        verify(aiChatRecordRepo, times(1)).save(any()); // 记录仍需保存
    }

    @Test
    @DisplayName("学生不存在：抛出 RuntimeException")
    void ask_throws_whenStudentNotFound() {
        when(userRepo.findById(999L)).thenReturn(Optional.empty());
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.ask(999L, "X", "Q", null));
        assertTrue(ex.getMessage().toLowerCase().contains("student"));
        verifyNoInteractions(chatSessionRepo, aiChatRecordRepo, gptModel);
    }

    @Test
    @DisplayName("会话不存在：抛出 RuntimeException")
    void ask_throws_whenSessionNotFound() {
        Long studentId = 1L;
        when(userRepo.findById(studentId)).thenReturn(Optional.of(new User()));
        when(chatSessionRepo.findById(123L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.ask(studentId, "ELEC", "Q", 123L));
        assertTrue(ex.getMessage().toLowerCase().contains("session"));
        verify(aiChatRecordRepo, never()).save(any());
        verify(gptModel, never()).generate(anyString());
    }
}
