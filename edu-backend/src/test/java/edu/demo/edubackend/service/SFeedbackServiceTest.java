package edu.demo.edubackend.service;

import edu.demo.edubackend.dto.CourseDTO;
import edu.demo.edubackend.dto.FeedbackCreateRequest;
import edu.demo.edubackend.dto.FeedbackDto;
import edu.demo.edubackend.entity.Course;
import edu.demo.edubackend.entity.Feedback;
import edu.demo.edubackend.entity.User;
import edu.demo.edubackend.repo.CourseRepository;
import edu.demo.edubackend.repo.FeedbackRepo;
import edu.demo.edubackend.repo.UserRepo;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SFeedbackServiceTest {

    @Mock FeedbackRepo feedbackRepo;
    @Mock UserRepo userRepo;
    @Mock CourseRepository courseRepository;

    SFeedbackService service;

    @BeforeEach
    void setUp() {
        service = new SFeedbackService(feedbackRepo, userRepo, courseRepository);
        // 统一给 SecurityContext 设置一个“当前用户”
        Authentication auth = new UsernamePasswordAuthenticationToken("student@demo.edu", "N/A");
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("create(): 正常创建反馈，返回 DTO")
    void create_ok() {
        // given
        User stu = new User();
        stu.setId(100L);
        stu.setEmail("student@demo.edu");
        when(userRepo.findByEmail("student@demo.edu")).thenReturn(Optional.of(stu));

        Course course = new Course();
        course.setId(20L);
        course.setTitle("SE");
        when(courseRepository.findById(20L)).thenReturn(Optional.of(course));

        // save 时回填 id/createdAt
        when(feedbackRepo.save(any(Feedback.class))).thenAnswer(inv -> {
            Feedback f = inv.getArgument(0);
            f.setId(10L);
            f.setCreatedAt(LocalDateTime.of(2025, 1, 2, 3, 4, 5));
            return f;
        });

        FeedbackCreateRequest req = new FeedbackCreateRequest(20L, "title-1", "content-1");

        // when
        FeedbackDto dto = service.create(req);

        // then
        assertEquals(10L, dto.getId());
        assertEquals(20L, dto.getCourseId());
        assertEquals(100L, dto.getStudentId());
        assertEquals("title-1", dto.getTitle());
        assertEquals("content-1", dto.getContent());
        assertNotNull(dto.getCreatedAt());

        verify(userRepo).findByEmail("student@demo.edu");
        verify(courseRepository).findById(20L);
        verify(feedbackRepo).save(any(Feedback.class));
    }

    @Test
    @DisplayName("getMyFeedbacks(): 返回当前学生的反馈列表（按 repo 结果转换）")
    void getMyFeedbacks_ok() {
        // given
        User stu = new User();
        stu.setId(100L);
        stu.setEmail("student@demo.edu");
        when(userRepo.findByEmail("student@demo.edu")).thenReturn(Optional.of(stu));

        Course c1 = new Course(); c1.setId(21L); c1.setTitle("Course A");
        Course c2 = new Course(); c2.setId(22L); c2.setTitle("Course B");

        Feedback f1 = new Feedback();
        f1.setId(301L);
        f1.setTitle("t1");
        f1.setContent("c1");
        f1.setStudent(stu);
        f1.setCourse(c1);
        f1.setCreatedAt(LocalDateTime.now());

        Feedback f2 = new Feedback();
        f2.setId(302L);
        f2.setTitle("t2");
        f2.setContent("c2");
        f2.setStudent(stu);
        f2.setCourse(c2);
        f2.setCreatedAt(LocalDateTime.now().minusMinutes(1));

        when(feedbackRepo.findByStudentIdOrderByCreatedAtDesc(100L))
                .thenReturn(List.of(f1, f2));

        // when
        List<FeedbackDto> list = service.getMyFeedbacks();

        // then
        assertEquals(2, list.size());
        assertEquals(301L, list.get(0).getId());
        assertEquals(21L, list.get(0).getCourseId());
        assertEquals(100L, list.get(0).getStudentId());
        assertEquals("t1", list.get(0).getTitle());
        assertEquals("c1", list.get(0).getContent());
        assertNotNull(list.get(0).getCreatedAt());

        verify(userRepo).findByEmail("student@demo.edu");
        verify(feedbackRepo).findByStudentIdOrderByCreatedAtDesc(100L);
    }

    @Test
    @DisplayName("listAllCourses(): 仅返回 id 与 title 的映射")
    void listAllCourses_ok() {
        Course c1 = new Course(); c1.setId(1L); c1.setTitle("A");
        Course c2 = new Course(); c2.setId(2L); c2.setTitle("B");
        when(courseRepository.findAll(any(Sort.class))).thenReturn(List.of(c2, c1));

        List<CourseDTO> list = service.listAllCourses();

        assertEquals(2,  list.size());
        assertEquals(2L, list.get(0).getId());
        assertEquals("B", list.get(0).getTitle());
        assertEquals(1L, list.get(1).getId());
        assertEquals("A", list.get(1).getTitle());

        verify(courseRepository).findAll(any(Sort.class));
    }

    // ===== 可选的异常场景（留着就很稳，不留也行） =====

    @Test
    @DisplayName("create(): 当前学生不存在时抛出 IllegalArgumentException")
    void create_student_not_found() {
        when(userRepo.findByEmail("student@demo.edu")).thenReturn(Optional.empty());
        FeedbackCreateRequest req = new FeedbackCreateRequest(20L, "t", "c");
        assertThrows(IllegalArgumentException.class, () -> service.create(req));
        verifyNoInteractions(courseRepository, feedbackRepo);
    }

    @Test
    @DisplayName("create(): 课程不存在时抛出 IllegalArgumentException")
    void create_course_not_found() {
        User stu = new User(); stu.setId(100L); stu.setEmail("student@demo.edu");
        when(userRepo.findByEmail("student@demo.edu")).thenReturn(Optional.of(stu));
        when(courseRepository.findById(99L)).thenReturn(Optional.empty());

        FeedbackCreateRequest req = new FeedbackCreateRequest(99L, "t", "c");
        assertThrows(IllegalArgumentException.class, () -> service.create(req));

        verify(userRepo).findByEmail("student@demo.edu");
        verify(courseRepository).findById(99L);
        verifyNoInteractions(feedbackRepo);
    }
}
