package edu.demo.edubackend.repo;

import edu.demo.edubackend.entity.Assignment;
import edu.demo.edubackend.entity.Course;
import edu.demo.edubackend.entity.Submission;
import edu.demo.edubackend.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class SubmissionRepoTest {

    @Autowired TestEntityManager em;
    @Autowired SubmissionRepo submissionRepo;

    @Test
    @DisplayName("findByAssignmentIdAndStudentId / findByAssignmentId / findByStudentIdAndAssignmentIdIn")
    void repoQueries_workAsExpected() {
        // ---------- 准备数据 ----------
        // 老师
        User teacher = new User();
        teacher.setEmail("t@demo.edu");
        teacher.setPasswordHash("x");
        teacher.setRole("ROLE_TEACHER");
        teacher.setName("Teacher T");
        em.persist(teacher);

        // 两个学生
        User s1 = new User();
        s1.setEmail("s1@demo.edu");
        s1.setPasswordHash("x");
        s1.setRole("ROLE_STUDENT");
        s1.setName("S1");
        em.persist(s1);

        User s2 = new User();
        s2.setEmail("s2@demo.edu");
        s2.setPasswordHash("x");
        s2.setRole("ROLE_STUDENT");
        s2.setName("S2");
        em.persist(s2);

        // 课程
        Course c = new Course();
        c.setTitle("ELEC5620");
        c.setDescription("desc");
        c.setInstructor(teacher);
        c.setCreatedAt(LocalDateTime.now().minusDays(10));
        em.persist(c);

        // 两个作业
        Assignment a1 = new Assignment();
        a1.setTitle("A1");
        a1.setDescription("d1");
        a1.setRubric("r1");
        a1.setMark(new BigDecimal("100"));
        a1.setDueDate(LocalDateTime.now().plusDays(1));
        a1.setCreatedAt(LocalDateTime.now().minusDays(9));
        a1.setCourse(c);
        em.persist(a1);

        Assignment a2 = new Assignment();
        a2.setTitle("A2");
        a2.setDescription("d2");
        a2.setRubric("r2");
        a2.setMark(new BigDecimal("50"));
        a2.setDueDate(LocalDateTime.now().minusDays(1));
        a2.setCreatedAt(LocalDateTime.now().minusDays(8));
        a2.setCourse(c);
        em.persist(a2);

        // 提交记录：s1 提交了 a1 与 a2，s2 仅提交 a2
        Submission sub11 = new Submission();
        sub11.setAssignment(a1);
        sub11.setStudent(s1);
        sub11.setGrade(new BigDecimal("88"));
        sub11.setSubmittedAt(LocalDateTime.now().minusHours(2));
        em.persist(sub11);

        Submission sub12 = new Submission();
        sub12.setAssignment(a2);
        sub12.setStudent(s1);
        sub12.setGrade(new BigDecimal("45"));
        sub12.setSubmittedAt(LocalDateTime.now().minusDays(2));
        em.persist(sub12);

        Submission sub22 = new Submission();
        sub22.setAssignment(a2);
        sub22.setStudent(s2);
        sub22.setGrade(new BigDecimal("30"));
        sub22.setSubmittedAt(LocalDateTime.now().minusHours(5));
        em.persist(sub22);

        em.flush();
        em.clear();

        // ---------- 断言：findByAssignmentIdAndStudentId ----------
        var opt = submissionRepo.findByAssignmentIdAndStudentId(a1.getId(), s1.getId());
        assertTrue(opt.isPresent(), "应当能查到 s1 对 a1 的提交");
        assertEquals(s1.getId(), opt.get().getStudent().getId());
        assertEquals(a1.getId(), opt.get().getAssignment().getId());

        var optNotFound = submissionRepo.findByAssignmentIdAndStudentId(a1.getId(), s2.getId());
        assertTrue(optNotFound.isEmpty(), "s2 没有对 a1 的提交，应为空");

        // ---------- 断言：findByAssignmentId ----------
        var a2Subs = submissionRepo.findByAssignmentId(a2.getId());
        assertEquals(2, a2Subs.size(), "a2 应该有两个提交（s1 与 s2）");
        var studentIdsOnA2 = a2Subs.stream().map(s -> s.getStudent().getId()).collect(Collectors.toSet());
        assertEquals(Set.of(s1.getId(), s2.getId()), studentIdsOnA2);

        // ---------- 断言：findByStudentIdAndAssignmentIdIn ----------
        var list = submissionRepo.findByStudentIdAndAssignmentIdIn(s1.getId(), List.of(a1.getId(), a2.getId()));
        assertEquals(2, list.size(), "s1 对 a1 与 a2 各有一条提交");
        var assignmentIds = list.stream().map(s -> s.getAssignment().getId()).collect(Collectors.toSet());
        assertEquals(Set.of(a1.getId(), a2.getId()), assignmentIds);
    }
}
