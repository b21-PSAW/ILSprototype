package edu.demo.edubackend.repo;

import edu.demo.edubackend.entity.QuizRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

@Repository
public interface QuizRecordRepo extends JpaRepository<QuizRecord, Long> {
    List<QuizRecord> findByStudentId(Long studentId);
    List<QuizRecord> findByStudentIdAndCourseId(Long studentId, Long courseId);
    @Query("SELECT q FROM QuizRecord q WHERE q.student.id = :studentId ORDER BY q.completedAt DESC")
    List<QuizRecord> findTop12ByStudentIdOrderByCompletedAtDesc(Long studentId);
}

