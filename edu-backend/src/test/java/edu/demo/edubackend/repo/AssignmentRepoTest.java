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

import static org.junit.jupiter.api.Assertions.*;

/**
 * AssignmentRepo 集成测试（H2 内存库）
 */
@DataJpaTest
class AssignmentRepoTest {

    @Autowired TestEntityManager em;
    @Autowired AssignmentRepo assignmentRepo;
    @Autowired CourseRepository courseRepo;   // 仅用于取回/辅助
    @Autowired SubmissionRepo submissionRepo; // 仅用于造数据

    // 固定时间线，避免不稳定
    private static final LocalDateTime T0 = LocalDateTime.of(2024,1,1,10,0);
    private static final LocalDateTime PAST   = T0.minusDays(1);
    private static final LocalDateTime FUTURE = T0.plusDays(3);

    // ====== 工具：造实体 ======

    private User teacher(String email) {
        User u = new User();
        u.setEmail(email);
        u.setName("T");
        u.setPasswordHash("x");
        u.setRole("ROLE_TEACHER");
        em.persist(u);
        return u;
    }

    private User student(String email) {
        User u = new User();
        u.setEmail(email);
        u.setName("S");
        u.setPasswordHash("x");
        u.setRole("ROLE_STUDENT");
        em.persist(u);
        return u;
    }

    private Course course(User instructor, String title, LocalDateTime createdAt) {
        Course c = new Course();
        c.setTitle(title);
        c.setDescription(title + " desc");
        c.setInstructor(instructor);
        em.persist(c);
        // 若实体 @PrePersist 会写 createdAt，这里在 persist 之后覆盖并 flush，保证可控排序
        c.setCreatedAt(createdAt);
        em.flush();
        return c;
    }

    private Assignment assignment(Course c, String title, LocalDateTime due, int mark, LocalDateTime createdAt) {
        Assignment a = new Assignment();
        a.setCourse(c);
        a.setTitle(title);
        a.setDescription(title + " desc");
        a.setDueDate(due);
        a.setMark(BigDecimal.valueOf(mark));
        em.persist(a);
        // Assignment 也可能 @PrePersist 写 createdAt，这里统一覆盖
        a.setCreatedAt(createdAt);
        em.flush();
        return a;
    }

    private Submission submission(Assignment a, User s, LocalDateTime submittedAt, Integer grade) {
        Submission sub = new Submission();
        sub.setAssignment(a);
        sub.setStudent(s);
        sub.setSubmittedAt(submittedAt);
        if (grade != null) sub.setGrade(BigDecimal.valueOf(grade));
        em.persist(sub);
        return sub;
    }

    // ====== 用例 ======

    @Test
    @DisplayName("findByCourseId：按课程列出所有作业")
    void findByCourseId_ok() {
        var t  = teacher("t@demo.edu");
        var c1 = course(t, "C1", T0);
        var c2 = course(t, "C2", T0.plusHours(1));

        var a11 = assignment(c1, "A11", FUTURE, 100, T0.plusMinutes(1));
        var a12 = assignment(c1, "A12", FUTURE, 100, T0.plusMinutes(2));
        var a21 = assignment(c2, "A21", FUTURE, 100, T0.plusMinutes(3));

        List<Assignment> list = assignmentRepo.findByCourseId(c1.getId());
        assertEquals(2, list.size());
        assertTrue(list.stream().anyMatch(a -> a.getId().equals(a11.getId())));
        assertTrue(list.stream().anyMatch(a -> a.getId().equals(a12.getId())));
        assertTrue(list.stream().noneMatch(a -> a.getId().equals(a21.getId())));
    }

    @Test
    @DisplayName("findById：按ID查找")
    void findById_ok() {
        var t  = teacher("t@demo.edu");
        var c1 = course(t, "C1", T0);
        var a  = assignment(c1, "A1", FUTURE, 100, T0.plusMinutes(1));

        var found = assignmentRepo.findById(a.getId());
        assertTrue(found.isPresent());
        assertEquals("A1", found.get().getTitle());
    }

    @Test
    @DisplayName("findByCourseIdWithCourse：抓取作业并 JOIN FETCH 课程避免懒加载")
    void findByCourseIdWithCourse_ok() {
        var t  = teacher("t@demo.edu");
        var c1 = course(t, "C1", T0);
        var a1 = assignment(c1, "A1", FUTURE, 100, T0.plusMinutes(1));
        var a2 = assignment(c1, "A2", FUTURE, 100, T0.plusMinutes(2));

        List<Assignment> list = assignmentRepo.findByCourseIdWithCourse(c1.getId());
        assertEquals(2, list.size());
        // 简单校验已抓到 course
        assertTrue(list.stream().allMatch(a -> a.getCourse() != null && a.getCourse().getTitle().equals("C1")));
    }

//    @Test
//    @DisplayName("findByCourseIdOrderByCreatedAtDesc：按创建时间倒序")
//    void findByCourseIdOrderByCreatedAtDesc_ok() {
//        var t  = teacher("t@demo.edu");
//        var c1 = course(t, "C1", T0);
//        var aOld = assignment(c1, "A-old", FUTURE, 100, T0.plusMinutes(1));
//        var aNew = assignment(c1, "A-new", FUTURE, 100, T0.plusMinutes(5)); // 更晚
//
//        List<Assignment> list = assignmentRepo.findByCourseIdOrderByCreatedAtDesc(c1.getId());
//        assertEquals(2, list.size());
//        assertEquals("A-new", list.get(0).getTitle());
//        assertEquals("A-old", list.get(1).getTitle());
//    }

    @Test
    @DisplayName("findByCourseIdOrderByCreatedAtDesc：按创建时间倒序")
    void findByCourseIdOrderByCreatedAtDesc_ok() throws Exception {
        var t  = teacher("t@demo.edu");
        var c1 = course(t, "C1", T0);

        var aOld = assignment(c1, "A-old", FUTURE, 100, T0.plusMinutes(1));
        // 关键：跨过1秒，避免 created_at 截断到同一秒造成并列
        Thread.sleep(1100);

        var aNew = assignment(c1, "A-new", FUTURE, 100, T0.plusMinutes(5));

        List<Assignment> list = assignmentRepo.findByCourseIdOrderByCreatedAtDesc(c1.getId());
        assertEquals(2, list.size());
        assertEquals("A-new", list.get(0).getTitle());
        assertEquals("A-old", list.get(1).getTitle());
    }

    @Test
    @DisplayName("findPastDueByInstructorId：返回教师名下已过期的作业，按 dueDate DESC")
    void findPastDueByInstructorId_ok() {
        var t1 = teacher("t1@demo.edu");
        var t2 = teacher("t2@demo.edu");
        var c1 = course(t1, "C1", T0);
        var c2 = course(t2, "C2", T0);

        var a1 = assignment(c1, "A1-past",   PAST,   100, T0.plusMinutes(1));
        var a2 = assignment(c1, "A2-future", FUTURE, 100, T0.plusMinutes(2));
        var a3 = assignment(c1, "A3-past",   PAST.plusHours(1), 100, T0.plusMinutes(3)); // 更晚的 past
        var a4 = assignment(c2, "A4-past-other-teacher", PAST, 100, T0.plusMinutes(4));

        List<Assignment> list = assignmentRepo.findPastDueByInstructorId(t1.getId(), T0);
        assertEquals(2, list.size());
        // dueDate DESC，A3 应在 A1 前
        assertEquals("A3-past", list.get(0).getTitle());
        assertEquals("A1-past", list.get(1).getTitle());
        // 不包含另一位老师的 past
        assertTrue(list.stream().noneMatch(a -> a.getId().equals(a4.getId())));
        // 不包含 future
        assertTrue(list.stream().noneMatch(a -> a.getId().equals(a2.getId())));
    }

    @Test
    @DisplayName("findPendingAssignments：返回'未提交且未到期'的作业")
    void findPendingAssignments_ok() {
        var t  = teacher("t@demo.edu");
        var s  = student("stu@demo.edu");
        var c1 = course(t, "C1", T0);

        var aPast   = assignment(c1, "A-past",   PAST,   100, T0.plusMinutes(1)); // 已过期，不应出现
        var aFuture = assignment(c1, "A-future", FUTURE, 100, T0.plusMinutes(2)); // 未提交，未到期 => 应出现
        var aFutureSubmitted = assignment(c1, "A-future-submitted", FUTURE, 100, T0.plusMinutes(3));

        // 造“已提交”数据（不关心早晚，只要存在记录即可排除）
        submission(aFutureSubmitted, s, T0.plusMinutes(10), 90);

        List<Assignment> list = assignmentRepo.findPendingAssignments(s.getId(), T0);
        assertEquals(1, list.size());
        assertEquals("A-future", list.get(0).getTitle());
    }
}
