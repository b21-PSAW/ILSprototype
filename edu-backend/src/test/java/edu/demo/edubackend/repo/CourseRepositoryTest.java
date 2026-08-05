package edu.demo.edubackend.repo;

import edu.demo.edubackend.entity.Assignment;
import edu.demo.edubackend.entity.Course;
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
class CourseRepositoryTest {

    @Autowired TestEntityManager em;
    @Autowired CourseRepository courseRepo;

    // ====== 测试数据 ======
    private User teacher(String email, String name) {
        User u = new User();
        u.setEmail(email);
        u.setName(name);
        u.setPasswordHash("x");
        u.setRole("ROLE_TEACHER");
        em.persist(u);
        return u;
    }

    private Course course(User teacher, String title, LocalDateTime createdAt) {
        Course c = new Course();
        c.setTitle(title);
        c.setDescription(title + " desc");
        c.setInstructor(teacher);
        em.persist(c);
        // ⚠ 若实体 @PrePersist 无空判，先 persist 再 set，最后 flush，避免被覆盖
        c.setCreatedAt(createdAt);
        em.flush();
        return c;
    }

    private Assignment assignment(Course c, String title, LocalDateTime due, int mark) {
        Assignment a = new Assignment();
        a.setCourse(c);
        a.setTitle(title);
        a.setDescription(title + " desc");
        a.setDueDate(due);
        a.setMark(java.math.BigDecimal.valueOf(mark));
        em.persist(a);
        return a;
    }

    private static final LocalDateTime T0 = LocalDateTime.of(2024,1,1,10,0);
    private static final LocalDateTime T1 = T0.plusDays(1);
    private static final LocalDateTime T2 = T0.plusDays(2);
    private static final LocalDateTime PAST  = T0.minusDays(1);
    private static final LocalDateTime FUTURE= T0.plusDays(10);

    /** 统一造数：两个老师、三门课（teacher1: C1老 / C2新；teacher2: C3）、若干作业 */
    private Fixture buildFixture() {
        User t1 = teacher("t1@demo.edu", "T1");
        User t2 = teacher("t2@demo.edu", "T2");

        Course c1 = course(t1, "C1-old", T1); // 较早
        Course c2 = course(t1, "C2-new", T2); // 较新
        Course c3 = course(t2, "C3",     T1);

        // 作业：t1 名下有过去与未来；t2 名下也有一个过去
        Assignment a1 = assignment(c1, "A1-past",   PAST,   100);
        Assignment a2 = assignment(c1, "A2-future", FUTURE, 100);
        Assignment a3 = assignment(c2, "A3-past",   PAST.plusHours(2), 100);
        Assignment a4 = assignment(c3, "A4-past",   PAST.plusHours(1), 100);

        em.flush();
        em.clear();
        return new Fixture(t1,t2,c1,c2,c3,a1,a2,a3,a4);
    }

    private record Fixture(
            User t1, User t2,
            Course c1, Course c2, Course c3,
            Assignment a1, Assignment a2, Assignment a3, Assignment a4) {}

    // ====== 用例 ======

    @Test
    @DisplayName("findByInstructor：按教师查询课程")
    void findByInstructor_ok() {
        var fx = buildFixture();
        List<Course> list = courseRepo.findByInstructor(em.find(User.class, fx.t1().getId()));
        assertEquals(2, list.size());
        assertTrue(list.stream().anyMatch(c -> c.getTitle().equals("C1-old")));
        assertTrue(list.stream().anyMatch(c -> c.getTitle().equals("C2-new")));
    }

    @Test
    @DisplayName("countByInstructor：统计教师课程数")
    void countByInstructor_ok() {
        var fx = buildFixture();
        long c1 = courseRepo.countByInstructor(em.find(User.class, fx.t1().getId()));
        long c2 = courseRepo.countByInstructor(em.find(User.class, fx.t2().getId()));
        assertEquals(2, c1);
        assertEquals(1, c2);
    }

    @Test
    @DisplayName("findAllWithInstructor：抓课程并加载教师")
    void findAllWithInstructor_ok() {
        buildFixture();
        List<Course> list = courseRepo.findAllWithInstructor();
        assertTrue(list.size() >= 3);
        // 检查 instructor 非空（已 fetch）
        assertTrue(list.stream().allMatch(c -> c.getInstructor() != null));
    }

    @Test
    @DisplayName("findByIdWithInstructor：按ID抓课程并加载教师")
    void findByIdWithInstructor_ok() {
        var fx = buildFixture();
        var opt = courseRepo.findByIdWithInstructor(fx.c1().getId());
        assertTrue(opt.isPresent());
        assertEquals("t1@demo.edu", opt.get().getInstructor().getEmail());
    }

    @Test
    @DisplayName("findByInstructorEmail：按教师邮箱 + 按创建时间倒序")
    void findByInstructorEmail_order_desc() {
        var fx = buildFixture();
        List<Course> list = courseRepo.findByInstructorEmail("t1@demo.edu");
        assertEquals(2, list.size());
        // 由于 c2 的 createdAt 比 c1 新，应先返回 C2-new 再 C1-old
        assertEquals("C2-new", list.get(0).getTitle());
        assertEquals("C1-old", list.get(1).getTitle());
    }

    @Test
    @DisplayName("findByInstructorId：按教师ID查询")
    void findByInstructorId_ok() {
        var fx = buildFixture();
        List<Course> list = courseRepo.findByInstructorId(fx.t2().getId());
        assertEquals(1, list.size());
        assertEquals("C3", list.get(0).getTitle());
    }

    @Test
    @DisplayName("findPastDueAssignmentPairsByTeacher：返回该教师所有已过期作业 (id,title) 且按截止时间降序")
    void findPastDueAssignmentPairsByTeacher_ok() {
        var fx = buildFixture();
        List<Object[]> rows = courseRepo.findPastDueAssignmentPairsByTeacher(
                fx.t1().getId(), T0 /* 统一使用固定 now，保证可重复 */);

        // 只有 t1 的 A1-past、A3-past；A2-future 不应出现；t2 的 A4 也不应出现
        assertEquals(2, rows.size());

        // 按 dueDate DESC：A3-past(更晚) 应排在 A1-past 之前
        Long id0 = (Long) rows.get(0)[0];
        String title0 = (String) rows.get(0)[1];
        Long id1 = (Long) rows.get(1)[0];
        String title1 = (String) rows.get(1)[1];

        assertEquals(fx.a3().getId(), id0);
        assertEquals("A3-past", title0);
        assertEquals(fx.a1().getId(), id1);
        assertEquals("A1-past", title1);
    }
}
