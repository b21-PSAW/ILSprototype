package edu.demo.edubackend.service;

import edu.demo.edubackend.dto.AssignmentListDto;
import edu.demo.edubackend.dto.AssignmentListGroupedDto;
import edu.demo.edubackend.entity.Assignment;
import edu.demo.edubackend.entity.Course;
import edu.demo.edubackend.entity.Submission;
import edu.demo.edubackend.entity.User;
import edu.demo.edubackend.repo.AssignmentRepo;
import edu.demo.edubackend.repo.SubmissionRepo;
import edu.demo.edubackend.repo.UserRepo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SAssignmentQueryServiceTest {

    @Mock AssignmentRepo assignmentRepo;
    @Mock SubmissionRepo submissionRepo;
    @Mock UserRepo userRepo;

    @InjectMocks SAssignmentQueryService service;

    // --------- 工具：装配一个 SecurityContext，返回指定 email ----------
    private void mockAuthEmail(String email) {
        SecurityContext sc = mock(SecurityContext.class);
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn(email);
        when(sc.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(sc);
    }

    @Test
    @DisplayName("getAssignmentsByCourseGrouped：分组 + 状态(Pending/Submitted)")
    void getAssignmentsByCourseGrouped_ok() {
        Long courseId = 99L;
        mockAuthEmail("stu@demo.edu");

        // 学生
        User stu = new User();
        stu.setId(100L);
        stu.setEmail("stu@demo.edu");
        when(userRepo.findByEmail("stu@demo.edu")).thenReturn(java.util.Optional.of(stu));

        // 课程
        Course c = new Course();
        c.setId(courseId);
        c.setTitle("ELEC5620");

        // 作业：A1(未来) / A2(已过期)
        Assignment a1 = new Assignment();
        a1.setId(1L);
        a1.setTitle("A1");
        a1.setCourse(c);
        a1.setMark(new BigDecimal("10"));
        a1.setDueDate(LocalDateTime.now().plusDays(2));

        Assignment a2 = new Assignment();
        a2.setId(2L);
        a2.setTitle("A2");
        a2.setCourse(c);
        a2.setMark(new BigDecimal("10"));
        a2.setDueDate(LocalDateTime.now().minusDays(1));

        when(assignmentRepo.findByCourseId(courseId)).thenReturn(List.of(a1, a2));

        // 提交：学生对 A2 已按时提交
        Submission s2 = new Submission();
        s2.setAssignment(a2);
        s2.setStudent(stu);
        s2.setSubmittedAt(LocalDateTime.now().minusHours(36)); // 在 due 前/后都行，不晚交即 Submitted

        when(submissionRepo.findByStudentIdAndAssignmentIdIn(eq(100L), argThat(ids -> ids.containsAll(List.of(1L, 2L)))))
                .thenReturn(List.of(s2));

        // ---- 执行 ----
        AssignmentListGroupedDto dto = service.getAssignmentsByCourseGrouped(courseId);

        // 基本信息
        assertEquals(courseId, dto.getCourseId());
        assertEquals("ELEC5620", dto.getCourseTitle());

        // 分组数量
        assertEquals(1, dto.getUpcoming().size());
        assertEquals(1, dto.getPast().size());

        // upcoming: A1 -> Pending
        AssignmentListDto up = dto.getUpcoming().get(0);
        assertEquals(1L, up.getId());
        assertEquals("A1", up.getTitle());
        assertEquals("Pending", up.getSubmissionStatus());

        // past: A2 -> Submitted
        AssignmentListDto pa = dto.getPast().get(0);
        assertEquals(2L, pa.getId());
        assertEquals("A2", pa.getTitle());
        assertEquals("Submitted", pa.getSubmissionStatus());

        verify(assignmentRepo).findByCourseId(courseId);
        verify(submissionRepo).findByStudentIdAndAssignmentIdIn(eq(100L), anyCollection());
    }

    @Test
    @DisplayName("getAssignmentsByCourseGrouped：都已过期 -> Missing / Late")
    void getAssignmentsByCourseGrouped_allPast() {
        Long courseId = 77L;
        mockAuthEmail("stu@demo.edu");

        // 学生
        User stu = new User(); stu.setId(101L); stu.setEmail("stu@demo.edu");
        when(userRepo.findByEmail("stu@demo.edu")).thenReturn(java.util.Optional.of(stu));

        // 课程
        Course c = new Course(); c.setId(courseId); c.setTitle("ELEC5620");

        // A10(过期无提交 -> Missing)，A11(过期晚交 -> Late)
        LocalDateTime pastDue = LocalDateTime.now().minusDays(2);
        Assignment a10 = new Assignment(); a10.setId(10L); a10.setTitle("A10"); a10.setCourse(c); a10.setMark(new BigDecimal("10")); a10.setDueDate(pastDue);
        Assignment a11 = new Assignment(); a11.setId(11L); a11.setTitle("A11"); a11.setCourse(c); a11.setMark(new BigDecimal("10")); a11.setDueDate(pastDue);

        when(assignmentRepo.findByCourseId(courseId)).thenReturn(List.of(a10, a11));

        Submission s11 = new Submission();
        s11.setAssignment(a11);
        s11.setStudent(stu);
        s11.setSubmittedAt(pastDue.plusHours(5)); // 晚交 -> Late

        when(submissionRepo.findByStudentIdAndAssignmentIdIn(eq(101L), anyCollection()))
                .thenReturn(List.of(s11));

        // ---- 执行 ----
        AssignmentListGroupedDto dto = service.getAssignmentsByCourseGrouped(courseId);

        // 两个都在 past
        assertEquals(0, dto.getUpcoming().size());
        assertEquals(2, dto.getPast().size());

        // 收集状态
        Map<Long, String> statusById = new java.util.HashMap<>();
        dto.getPast().forEach(x -> statusById.put(x.getId(), x.getSubmissionStatus()));
        assertEquals("Missing", statusById.get(10L));
        assertEquals("Late", statusById.get(11L));
    }
}
