package edu.demo.edubackend.api;

import edu.demo.edubackend.service.SAssignmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.mvc.annotation.ResponseStatusExceptionResolver;
import org.springframework.web.servlet.mvc.method.annotation.ExceptionHandlerExceptionResolver;
import org.springframework.web.servlet.mvc.support.DefaultHandlerExceptionResolver;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class SAsssignmentControllerTest {

    MockMvc mvc;

    @Mock
    SAssignmentService submissionService;

    @InjectMocks
    SAsssignmentController controller; // 使用 @RequiredArgsConstructor 的构造器注入

//    @BeforeEach
//    void setUp() {
//        // 纯 MVC，不起 Spring 容器；Controller 自带的 @ExceptionHandler 会自动生效
//        mvc = MockMvcBuilders.standaloneSetup(controller).build();
//    }

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(controller)
                .setHandlerExceptionResolvers(
                        // 顺序很重要：先用 DefaultHandlerExceptionResolver 把缺参 → 400
                        new DefaultHandlerExceptionResolver(),
                        new ResponseStatusExceptionResolver(),
                        new ExceptionHandlerExceptionResolver() // 最后才让 @ExceptionHandler 兜底
                )
                .build();
    }

    @Test
    @DisplayName("upload：未认证（缺少 userId request-attribute）→ 400 + 错误信息")
    void upload_unauthenticated_returns400_andMessage() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "work.pdf", "application/pdf", "PDF".getBytes()
        );

        mvc.perform(multipart("/api/student/submissions/upload")
                        .file(file)
                        .param("assignmentId", "20"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("User not authenticated")));

        verifyNoInteractions(submissionService);
    }

    @Test
    @DisplayName("upload: 缺少 assignmentId → 400（Spring 参数绑定报错）")
    void upload_missingAssignmentId_returns400() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "a.pdf", "application/pdf", "PDF".getBytes());

        mvc.perform(multipart("/api/student/submissions/upload")
                        .file(file)
                        .contentType(MediaType.MULTIPART_FORM_DATA)
                        .requestAttr("userId", 100L))   // 模拟 JWT 注入
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("upload：空文件 → 400（由控制器手动校验触发）")
    void upload_emptyFile_returns400() throws Exception {
        MockMultipartFile empty = new MockMultipartFile(
                "file", "x.pdf", "application/pdf", new byte[0]
        );

        mvc.perform(multipart("/api/student/submissions/upload")
                        .file(empty)
                        .param("assignmentId", "20")
                        .requestAttr("userId", 100L))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("file is required")));

        verifyNoInteractions(submissionService);
    }
}
