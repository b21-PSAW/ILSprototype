package edu.demo.edubackend.repo;

import edu.demo.edubackend.entity.Course;
import edu.demo.edubackend.entity.Feedback;
import edu.demo.edubackend.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class FeedbackRepoTest {

    @Autowired TestEntityManager em;
    @Autowired FeedbackRepo feedbackRepo;

    private User teacher(String email, String name) {
        User t = new User();
        t.setEmail(email);
        t.setPasswordHash("x");
        t.setRole("ROLE_TEACHER");
        t.setName(name);
        return em.persist(t);
    }

    private User student(String email, String name) {
        User s = new User();
        s.setEmail(email);
        s.setPasswordHash("x");
        s.setRole("ROLE_STUDENT");
        s.setName(name);
        return em.persist(s);
    }

    private Course course(String title, User instructor, LocalDateTime createdAt) {
        Course c = new Course();
        c.setTitle(title);
        c.setDescription("desc");
        c.setInstructor(instructor);
        c.setCreatedAt(createdAt);
        return em.persist(c);
    }

//    private Feedback fb(Course c, User stu, String title, String content, LocalDateTime ts) {
//        Feedback f = new Feedback();
//        f.setCourse(c);
//        f.setStudent(stu);
//        f.setTitle(title);
//        f.setContent(content);
//        f.setCreatedAt(ts);   // 覆盖 @PrePersist 以便稳定测试排序
//        return em.persist(f);
//    }

    private Feedback fb(Course c, User stu, String title, String content, LocalDateTime ts) {
        Feedback f = new Feedback();
        f.setCourse(c);
        f.setStudent(stu);
        f.setTitle(title);
        f.setContent(content);

        em.persist(f);                 // ① 先持久化（此时 @PrePersist 可能把 createdAt 设为 now）
        f.setCreatedAt(ts);            // ② 立即用测试给定的时间覆盖
        em.flush();                    // ③ 刷新到数据库，确保 ORDER BY 使用覆盖后的值

        return f;
    }

    @Test
    @DisplayName("findByCourseIdOrderByCreatedAtDesc：按课程 & 时间倒序")
    void byCourse_desc() {
        var t1 = teacher("t1@demo.edu", "T1");
        var s1 = student("s1@demo.edu", "S1");
        var s2 = student("s2@demo.edu", "S2");

        var c1 = course("C1", t1, LocalDateTime.now().minusDays(10));
        var c2 = course("C2", t1, LocalDateTime.now().minusDays(9));

        // C1：两条（时间不同，验证倒序）
        var f1_old  = fb(c1, s1, "old",  "o", LocalDateTime.now().minusDays(5));
        var f1_new  = fb(c1, s2, "new",  "n", LocalDateTime.now().minusDays(1));
        // C2：一条
        fb(c2, s1, "c2-only", "x", LocalDateTime.now().minusDays(3));

        em.flush(); em.clear();

        List<Feedback> list = feedbackRepo.findByCourseIdOrderByCreatedAtDesc(c1.getId());
        assertEquals(2, list.size());
        assertEquals("new", list.get(0).getTitle()); // 新的在前
        assertEquals("old", list.get(1).getTitle());
        assertTrue(list.stream().allMatch(f -> f.getCourse().getId().equals(c1.getId())));
    }

    @Test
    @DisplayName("findByStudentIdOrderByCreatedAtDesc：按学生 & 时间倒序")
    void byStudent_desc() {
        var t1 = teacher("t1@demo.edu", "T1");
        var s1 = student("s1@demo.edu", "S1");
        var s2 = student("s2@demo.edu", "S2");
        var c1 = course("C1", t1, LocalDateTime.now().minusDays(10));

        fb(c1, s1, "old", "o", LocalDateTime.now().minusDays(7));
        fb(c1, s1, "new", "n", LocalDateTime.now().minusDays(1));
        fb(c1, s2, "other", "x", LocalDateTime.now().minusDays(3)); // 不应出现在结果

        em.flush(); em.clear();

        List<Feedback> list = feedbackRepo.findByStudentIdOrderByCreatedAtDesc(s1.getId());
        assertEquals(2, list.size());
        assertEquals("new", list.get(0).getTitle());
        assertEquals("old", list.get(1).getTitle());
        assertTrue(list.stream().allMatch(f -> f.getStudent().getId().equals(s1.getId())));
    }

    @Test
    @DisplayName("findAllByTeacher：教师名下所有课程的反馈（倒序）")
    void allByTeacher_desc() {
        var t1 = teacher("t1@demo.edu", "T1");
        var t2 = teacher("t2@demo.edu", "T2");
        var s1 = student("s1@demo.edu", "S1");

        var c1 = course("C1", t1, LocalDateTime.now().minusDays(10));
        var c2 = course("C2", t1, LocalDateTime.now().minusDays(9));
        var c3 = course("C3", t2, LocalDateTime.now().minusDays(8)); // 另一个老师

        fb(c1, s1, "c1-old", "o", LocalDateTime.now().minusDays(7));
        fb(c2, s1, "c2-new", "n", LocalDateTime.now().minusDays(1));
        fb(c3, s1, "t2-only", "x", LocalDateTime.now().minusDays(2)); // 不应被查到

        em.flush(); em.clear();

        List<Feedback> list = feedbackRepo.findAllByTeacher(t1.getId());
        assertEquals(2, list.size());
        assertEquals("c2-new", list.get(0).getTitle()); // 新的在前
        assertEquals("c1-old", list.get(1).getTitle());
        assertTrue(list.stream().allMatch(f -> f.getCourse().getInstructor().getId().equals(t1.getId())));
    }

    @Test
    @DisplayName("findByCourseAndTeacher：限定课程且验证归属教师（越权返回空）")
    void byCourseAndTeacher_guard() {
        var t1 = teacher("t1@demo.edu", "T1");
        var t2 = teacher("t2@demo.edu", "T2");
        var s1 = student("s1@demo.edu", "S1");

        var c1 = course("C1", t1, LocalDateTime.now().minusDays(5));
        var c2 = course("C2", t2, LocalDateTime.now().minusDays(5));

        fb(c1, s1, "c1-f1", "x", LocalDateTime.now().minusDays(2));
        fb(c1, s1, "c1-f2", "y", LocalDateTime.now().minusDays(1));
        fb(c2, s1, "c2-f",  "z", LocalDateTime.now().minusDays(3));

        em.flush(); em.clear();

        // 正确教师 + 课程
        List<Feedback> ok = feedbackRepo.findByCourseAndTeacher(c1.getId(), t1.getId());
        assertEquals(2, ok.size());
        assertEquals("c1-f2", ok.get(0).getTitle()); // 倒序
        assertEquals("c1-f1", ok.get(1).getTitle());

        // 错误教师（越权） -> 空
        List<Feedback> deny = feedbackRepo.findByCourseAndTeacher(c1.getId(), t2.getId());
        assertTrue(deny.isEmpty());
    }
}
