package edu.demo.edubackend.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.demo.edubackend.dto.ChatSessionDto;
import edu.demo.edubackend.entity.User;
import edu.demo.edubackend.repo.UserRepo;
import edu.demo.edubackend.service.AiChatSessionService;
import edu.demo.edubackend.service.AiTutorService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 只做控制器契约测试：路由、参数、鉴权主体传递、委派到 service、必要字段断言。
 * 不构造 ChatSession / ChatSessionDto 的真实对象（避免硬依赖实体）。
 */
//@WebMvcTest(AiChatController.class)
//@AutoConfigureMockMvc(addFilters = false) // 关闭 Spring Security 过滤器，便于直接测接口
@WebMvcTest(controllers = AiChatController.class, excludeFilters = {
        @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = edu.demo.edubackend.config.SecurityConfig.class)
})
@AutoConfigureMockMvc(addFilters = false)
class AiChatControllerTest {


}
