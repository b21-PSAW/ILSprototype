package edu.demo.edubackend.service;

import edu.demo.edubackend.dto.AssignmentOptionDto;
import edu.demo.edubackend.dto.NameScoreDto;
import edu.demo.edubackend.dto.ScoreRowDto;
import edu.demo.edubackend.dto.TMarkStatsDto;
import edu.demo.edubackend.entity.Assignment;
import edu.demo.edubackend.entity.Submission;
import edu.demo.edubackend.entity.User;
import edu.demo.edubackend.repo.AssignmentRepo;
import edu.demo.edubackend.repo.SubmissionRepo;
import edu.demo.edubackend.repo.UserRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TAssignmentMarkService.
 * 纯 Mockito，不依赖数据库，跑得快、好维护。
 */
@ExtendWith(MockitoExtension.class)
class TAssignmentMarkServiceTest {

    @Mock AssignmentRepo assignmentRepo;
    @Mock SubmissionRepo submissionRepo;
    @Mock UserRepo userRepo;

    @InjectMocks TAssignmentMarkService service;

    private Assignment assignment100;  // mark=100
    private LocalDateTime duePast;

    @BeforeEach
    void init() {
        duePast = LocalDateTime.of(2024, 1, 1, 10, 0, 0);

        assignment100 = new Assignment();
        assignment100.setId(21L);
        assignment100.setTitle("HW1");
        assignment100.setMark(BigDecimal.valueOf(100));
        assignment100.setDueDate(duePast);
    }

    // ============ 1) listPastDueAssignmentsForTeacher ============

    @Test
    void listPastDueAssignmentsForTeacher_shouldMapToOptionDtos() {
        Assignment a1 = new Assignment(); a1.setId(11L); a1.setTitle("Old HW"); a1.setDueDate(duePast.minusDays(1));
        Assignment a2 = new Assignment(); a2.setId(12L); a2.setTitle("Quiz 1"); a2.setDueDate(duePast.minusHours(2));
        when(assignmentRepo.findPastDueByInstructorId(eq(9L), any()))
                .thenReturn(List.of(a1, a2));

        var result = service.listPastDueAssignmentsForTeacher(9L);

        assertThat(result).containsExactly(
                new AssignmentOptionDto(11L, "Old HW"),
                new AssignmentOptionDto(12L, "Quiz 1")
        );
    }

    // ============ 2) computeStats (average / median / passRate) ============

    @Test
    void computeStats_basic_averageMedianPassRate() {
        when(assignmentRepo.findById(21L)).thenReturn(Optional.of(assignment100));

        // submissions: 80, 40, 100, null(不参与平均/中位数)
        var s1 = subWithGrade(80.0);
        var s2 = subWithGrade(40.0);
        var s3 = subWithGrade(100.0);
        var sNull = subWithGrade(null);

        when(submissionRepo.findByAssignmentId(21L)).thenReturn(List.of(s1, s2, s3, sNull));

        // 系统规则：所有学生默认修所有课 → 分母＝全体学生数
        when(userRepo.countByRole("ROLE_STUDENT")).thenReturn(4L); // 假设系统里共有4个学生

        TMarkStatsDto stats = service.computeStats(21L);

        // average = (80+40+100)/3 = 73.33，保留两位（服务里做了 round2）
        assertThat(stats.average()).isEqualTo(73.33);
        // median = 中位数 -> 排序 [40,80,100] => 80
        assertThat(stats.median()).isEqualTo(80.0);
        // pass line = 0.5 * 100 = 50 → 及格：80、100；分母=4 → 2/4*100 = 50.0
        assertThat(stats.passRate()).isEqualTo(50.0);
    }

    @Test
    void computeStats_noGraded_returnsZeros() {
        when(assignmentRepo.findById(21L)).thenReturn(Optional.of(assignment100));
        // 所有提交 grade 都是 null → 平均/中位数=0
        when(submissionRepo.findByAssignmentId(21L)).thenReturn(List.of(
                subWithGrade(null), subWithGrade(null)
        ));
        when(userRepo.countByRole("ROLE_STUDENT")).thenReturn(3L); // 分母>0，但分子=0

        TMarkStatsDto stats = service.computeStats(21L);
        assertThat(stats.average()).isEqualTo(0.0);
        assertThat(stats.median()).isEqualTo(0.0);
        assertThat(stats.passRate()).isEqualTo(0.0);
    }

    // ============ 3) scores（降序 + 状态 Submitted/Late/Missing） ============

    @Test
    void scores_shouldReturnSortedWithStatuses() {
        // 准备作业
        when(assignmentRepo.findById(21L)).thenReturn(Optional.of(assignment100));

        // 所有学生（分母/三态判定使用）
        var stuA = student(101L, "Alice");
        var stuB = student(102L, "Bob");
        var stuC = student(103L, "Carol");
        when(userRepo.findAllByRole("ROLE_STUDENT")).thenReturn(List.of(stuA, stuB, stuC));

        // 提交：A=90(准时)，B=60(迟交)，C=缺交
        var subA = sub(stuA, assignment100, 90.0, duePast.minusHours(1)); // Submitted
        var subB = sub(stuB, assignment100, 60.0, duePast.plusHours(2));  // Late
        when(submissionRepo.findByAssignmentId(21L)).thenReturn(List.of(subA, subB));

        List<ScoreRowDto> rows = service.scores(21L);

        // 应为降序：A(90, Submitted), B(60, Late), C(0, Missing)
        assertThat(rows).hasSize(3);
        assertThat(rows.get(0)).extracting(ScoreRowDto::studentName, ScoreRowDto::score, ScoreRowDto::status)
                .containsExactly("Alice", 90.0, "Submitted");
        assertThat(rows.get(1)).extracting(ScoreRowDto::studentName, ScoreRowDto::score, ScoreRowDto::status)
                .containsExactly("Bob", 60.0, "Late");
        assertThat(rows.get(2)).extracting(ScoreRowDto::studentName, ScoreRowDto::score, ScoreRowDto::status)
                .containsExactly("Carol", 0.0, "Missing");
    }

    // ============ 4) top5 / bottom5（基于 scores() 的结果） ============

    @Test
    void top5_shouldPickHighestFive() {
        when(assignmentRepo.findById(21L)).thenReturn(Optional.of(assignment100));
        // 6个学生给不同分数，验证只取前5且顺序正确
        var stus = List.of(
                student(1L, "S1"), student(2L, "S2"), student(3L, "S3"),
                student(4L, "S4"), student(5L, "S5"), student(6L, "S6")
        );
        when(userRepo.findAllByRole("ROLE_STUDENT")).thenReturn(stus);

        // 分数：S1=10, S2=30, S3=50, S4=70, S5=90, S6=80
        when(submissionRepo.findByAssignmentId(21L)).thenReturn(List.of(
                sub(stus.get(0), assignment100, 10.0, duePast),
                sub(stus.get(1), assignment100, 30.0, duePast),
                sub(stus.get(2), assignment100, 50.0, duePast),
                sub(stus.get(3), assignment100, 70.0, duePast),
                sub(stus.get(4), assignment100, 90.0, duePast),
                sub(stus.get(5), assignment100, 80.0, duePast)
        ));

        List<NameScoreDto> top = service.top5(21L);
        assertThat(top).extracting(NameScoreDto::name)
                .containsExactly("S5", "S6", "S4", "S3", "S2"); // 90,80,70,50,30
    }

    @Test
    void bottom5_shouldPickLowestFive() {
        when(assignmentRepo.findById(21L)).thenReturn(Optional.of(assignment100));
        var stus = List.of(
                student(1L, "S1"), student(2L, "S2"), student(3L, "S3"),
                student(4L, "S4"), student(5L, "S5"), student(6L, "S6")
        );
        when(userRepo.findAllByRole("ROLE_STUDENT")).thenReturn(stus);

        when(submissionRepo.findByAssignmentId(21L)).thenReturn(List.of(
                sub(stus.get(0), assignment100, 10.0, duePast),
                sub(stus.get(1), assignment100, 30.0, duePast),
                sub(stus.get(2), assignment100, 50.0, duePast),
                sub(stus.get(3), assignment100, 70.0, duePast),
                sub(stus.get(4), assignment100, 90.0, duePast),
                sub(stus.get(5), assignment100, 80.0, duePast)
        ));

        List<NameScoreDto> bottom = service.bottom5(21L);
        assertThat(bottom).extracting(NameScoreDto::name)
                .containsExactly("S1", "S2", "S3", "S4", "S6"); // 10,30,50,70,80
    }

    // ----------------- helpers -----------------

    private static User student(Long id, String name) {
        // User 有全参构造：Long id, String email, String passwordHash, String role, String name
        return new User(id, name.toLowerCase()+"@demo.edu", "x", "ROLE_STUDENT", name);
    }

    private static Submission subWithGrade(Double grade) {
        Submission s = new Submission();
        if (grade != null) s.setGrade(BigDecimal.valueOf(grade));
        s.setStudent(student(999L, "Tmp"));
        return s;
    }

    private static Submission sub(User u, Assignment a, Double grade, LocalDateTime submittedAt) {
        Submission s = new Submission();
        s.setStudent(u);
        s.setAssignment(a);
        if (grade != null) s.setGrade(BigDecimal.valueOf(grade));
        s.setSubmittedAt(submittedAt);
        return s;
    }
}
