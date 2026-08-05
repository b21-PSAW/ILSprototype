package edu.demo.edubackend.repo;

import edu.demo.edubackend.entity.Course;
import edu.demo.edubackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByInstructor(User instructor);
    long countByInstructor(User instructor);

    @Query("SELECT c FROM Course c LEFT JOIN FETCH c.instructor")
    List<Course> findAllWithInstructor();

    // 通过 course_id 抓取课程详情并加载 instructor
    @Query("SELECT c FROM Course c JOIN FETCH c.instructor WHERE c.id = :id")
    Optional<Course> findByIdWithInstructor(Long id);

    @Query("""
           SELECT c
           FROM Course c
           JOIN FETCH c.instructor i
           WHERE i.email = :email
           ORDER BY c.createdAt DESC
           """)
    List<Course> findByInstructorEmail(@Param("email") String email);

    // 某教师负责的课程（基于 instructor_id）
    List<Course> findByInstructorId(Long instructorId);

    // 可选：用于 assignments 下拉时，只取已过期的 assignment（按教师ID）
    @Query("""
           SELECT a.id, a.title
           FROM Assignment a
           WHERE a.course.instructor.id = :teacherId
             AND a.dueDate < :now
           ORDER BY a.dueDate DESC
           """)
    List<Object[]> findPastDueAssignmentPairsByTeacher(
            @Param("teacherId") Long teacherId,
            @Param("now") java.time.LocalDateTime now
    );
}