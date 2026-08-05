// src/test/java/edu/demo/edubackend/service/QuestionGenerationServiceTest.java
package edu.demo.edubackend.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuestionGenerationServiceTest {

    @Mock
    CourseKnowledgeBaseService kb;

    @InjectMocks
    QuestionGenerationService service;

    @Test
    @DisplayName("当课程知识库为空/不存在时，返回错误信息")
    void empty_knowledge_returns_error() {
        // Arrange
        ReflectionTestUtils.setField(service, "openAiApiKey", "DUMMY"); // 只是满足字段依赖
        when(kb.getKnowledgeByCourse("ELEC5620")).thenReturn("");

        // Act
        List<Map<String, Object>> out = service.generateQuestions("ELEC5620");

        // Assert
        assertEquals(1, out.size());
        assertTrue(out.get(0).containsKey("error"));
        verify(kb).getKnowledgeByCourse("ELEC5620");
        // 不会触发任何模型调用（因为提前返回）
    }

    @Test
    @DisplayName("当出现异常（例如依赖抛错）时，返回包含 error 的 Map")
    void exception_returns_error() {
        // Arrange
        ReflectionTestUtils.setField(service, "openAiApiKey", "DUMMY");
        when(kb.getKnowledgeByCourse("ELEC5620")).thenThrow(new RuntimeException("boom"));

        // Act
        List<Map<String, Object>> out = service.generateQuestions("ELEC5620");

        // Assert
        assertEquals(1, out.size());
        assertTrue(out.get(0).containsKey("error"));
        assertTrue(out.get(0).get("error").toString().contains("boom"));
        verify(kb).getKnowledgeByCourse("ELEC5620");
    }

    @Disabled("成功分支需要拦截 new OpenAiChatModel(...).generate(...)；"
            + "在不改 Service 且不使用 mockito-inline 的限制下无法做纯单测。"
            + "建议后续做集成测试或允许以工厂/构造注入做轻微重构再补测。")
    @Test
    @DisplayName("（占位）正常生成问题：返回 rawOutput")
    void success_returns_rawOutput_placeholder() {
        // 留空：说明原因 & 后续计划
    }
}
