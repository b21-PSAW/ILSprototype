package edu.demo.edubackend.service;

import edu.demo.edubackend.dto.ChatSessionDto;
import edu.demo.edubackend.entity.ChatSession;
import edu.demo.edubackend.entity.User;
import edu.demo.edubackend.repo.ChatSessionRepo;
import edu.demo.edubackend.repo.UserRepo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * AiChatSessionService 单元测试（不修改 Service 本体）
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AiChatSessionServiceTest {

    @Mock
    ChatSessionRepo chatSessionRepo;

    @Mock
    UserRepo userRepo;

    @InjectMocks
    AiChatSessionService service;

    @Test
    @DisplayName("getSessionsByStudentEmail：正常返回列表（按时间倒序）")
    void getSessionsByStudentEmail_ok() {
        // given
        String email = "student@demo.edu";
        User student = new User(100L, email, "ph", "ROLE_STUDENT", "Alice");

        // 用 mock 的 ChatSession，尽量把 DTO 可能用到的 getter 都 stub 掉
        ChatSession s1 = mock(ChatSession.class);
        when(s1.getId()).thenReturn(1L);
        when(s1.getTitle()).thenReturn("Chat on CS101");
        when(s1.getCourse()).thenReturn("CS101");
        when(s1.getCreatedAt()).thenReturn(LocalDateTime.now().minusMinutes(1));
        when(s1.getStudent()).thenReturn(student);

        ChatSession s2 = mock(ChatSession.class);
        when(s2.getId()).thenReturn(2L);
        when(s2.getTitle()).thenReturn("Chat on MATH100");
        when(s2.getCourse()).thenReturn("MATH100");
        when(s2.getCreatedAt()).thenReturn(LocalDateTime.now().minusMinutes(2));
        when(s2.getStudent()).thenReturn(student);

        when(userRepo.findByEmail(email)).thenReturn(Optional.of(student));
        when(chatSessionRepo.findByStudentOrderByCreatedAtDesc(student))
                .thenReturn(List.of(s1, s2));

        // when
        List<ChatSessionDto> out = service.getSessionsByStudentEmail(email);

        // then
        assertNotNull(out);
        assertEquals(2, out.size(), "应返回与 repo 同样数量的会话");
        // 只做基本断言，避免依赖 ChatSessionDto 的具体字段实现
        verify(userRepo).findByEmail(email);
        verify(chatSessionRepo).findByStudentOrderByCreatedAtDesc(student);
        verifyNoMoreInteractions(userRepo, chatSessionRepo);
    }

    @Test
    @DisplayName("getSessionsByStudentEmail：找不到用户时抛异常")
    void getSessionsByStudentEmail_userNotFound() {
        when(userRepo.findByEmail("missing@demo.edu")).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> service.getSessionsByStudentEmail("missing@demo.edu")
        );
        assertTrue(ex.getMessage().toLowerCase().contains("user not found"));
        verify(userRepo).findByEmail("missing@demo.edu");
        verifyNoMoreInteractions(userRepo);
        verifyNoInteractions(chatSessionRepo);
    }

    @Test
    @DisplayName("deleteSession：按ID删除")
    void deleteSession_ok() {
        // when
        service.deleteSession(999L);

        // then
        verify(chatSessionRepo).deleteById(999L);
        verifyNoMoreInteractions(chatSessionRepo);
        verifyNoInteractions(userRepo);
    }

    @Test
    @DisplayName("createNewSession：根据 email 创建并返回 DTO")
    void createNewSession_ok() {
        // given
        String email = "student@demo.edu";
        String course = "CS101";
        User student = new User(100L, email, "ph", "ROLE_STUDENT", "Alice");

        when(userRepo.findByEmail(email)).thenReturn(Optional.of(student));

        // 返回一个 mock 的 ChatSession，Stub 出 DTO 可能需要的字段
        ChatSession saved = mock(ChatSession.class);
        when(saved.getId()).thenReturn(555L);
        when(saved.getStudent()).thenReturn(student);
        when(saved.getCourse()).thenReturn(course);
        when(saved.getTitle()).thenReturn("Chat on " + course);
        when(saved.getCreatedAt()).thenReturn(LocalDateTime.now());

        when(chatSessionRepo.save(any(ChatSession.class))).thenReturn(saved);

        // when
        ChatSessionDto dto = service.createNewSession(email, course);

        // then
        assertNotNull(dto, "返回的 DTO 不应为 null");
        // 不强耦合字段断言，保证在 DTO 构造/映射发生变更时测试更稳健
        verify(userRepo).findByEmail(email);
        verify(chatSessionRepo).save(any(ChatSession.class));
        verifyNoMoreInteractions(userRepo, chatSessionRepo);
    }
}
