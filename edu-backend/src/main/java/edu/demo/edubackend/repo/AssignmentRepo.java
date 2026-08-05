package edu.demo.edubackend.repo;

import edu.demo.edubackend.entity.Assignment; // 按你的实体真实包路径调整
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AssignmentRepo extends JpaRepository<Assignment, Long> {
    List<Assignment> findByCourseId(Long courseId);
    Optional<Assignment> findById(Long id);

    // 查找学生未提交、且截止日期在未来的所有作业
    @Query("""
        SELECT a
        FROM Assignment a
        JOIN FETCH a.course c
        WHERE a.dueDate > :now
        AND a.id NOT IN (
            SELECT s.assignment.id
            FROM Submission s
            WHERE s.student.id = :studentId
        )
        """)
    List<Assignment> findPendingAssignments(@Param("studentId") Long studentId,
                                            @Param("now") LocalDateTime now);

    // 拉取课程下全部作业，并抓到 course，避免懒加载
    @Query("SELECT a FROM Assignment a JOIN FETCH a.course c WHERE c.id = :courseId")
    List<Assignment> findByCourseIdWithCourse(@Param("courseId") Long courseId);

    List<Assignment> findByCourseIdOrderByCreatedAtDesc(Long courseId);

    // 教师负责的课程下、已过期的作业
    @Query("""
           SELECT a
           FROM Assignment a
           WHERE a.course.instructor.id = :teacherId
             AND a.dueDate < :now
           ORDER BY a.dueDate DESC
           """)
    List<Assignment> findPastDueByInstructorId(@Param("teacherId") Long teacherId,
                                               @Param("now") LocalDateTime now);
}
