package edu.demo.edubackend.repo;

import edu.demo.edubackend.entity.Submission; // 按你的实体真实包路径调整
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SubmissionRepo extends JpaRepository<Submission, Long> {
    Optional<Submission> findByAssignmentIdAndStudentId(Long assignmentId, Long studentId);
    List<Submission> findByAssignmentId(Long assignmentId);

    // 一次性查出“该学生 + 这些作业”的提交记录
    List<Submission> findByStudentIdAndAssignmentIdIn(Long studentId, Collection<Long> assignmentIds);
}
