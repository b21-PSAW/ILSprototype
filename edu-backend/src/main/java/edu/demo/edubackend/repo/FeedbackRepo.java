package edu.demo.edubackend.repo;

import edu.demo.edubackend.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackRepo extends JpaRepository<Feedback, Long> {
    // 预留：按课程/学生查询（后续可能用得到）
    List<Feedback> findByCourseIdOrderByCreatedAtDesc(Long courseId);
    List<Feedback> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    // ✅ 教师查看：名下所有课程的全部反馈（按时间倒序）
    @Query("""
           SELECT f
           FROM Feedback f
           JOIN f.course c
           WHERE c.instructor.id = :teacherId
           ORDER BY f.createdAt DESC
           """)
    List<Feedback> findAllByTeacher(@Param("teacherId") Long teacherId);

    // ✅ 教师查看：限定某门课，且该课确为该教师所授（防止越权）
    @Query("""
           SELECT f
           FROM Feedback f
           JOIN f.course c
           WHERE c.id = :courseId
             AND c.instructor.id = :teacherId
           ORDER BY f.createdAt DESC
           """)
    List<Feedback> findByCourseAndTeacher(@Param("courseId") Long courseId,
                                          @Param("teacherId") Long teacherId);
}
