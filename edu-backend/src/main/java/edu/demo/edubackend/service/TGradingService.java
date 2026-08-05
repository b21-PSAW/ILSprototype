package edu.demo.edubackend.service;

import edu.demo.edubackend.dto.*;
import edu.demo.edubackend.entity.Assignment;
import edu.demo.edubackend.entity.Course;
import edu.demo.edubackend.entity.Subfile;
import edu.demo.edubackend.entity.Submission;
import edu.demo.edubackend.entity.User;
import edu.demo.edubackend.repo.AssignmentRepo;
import edu.demo.edubackend.repo.CourseRepository;
import edu.demo.edubackend.repo.SubfileRepo;
import edu.demo.edubackend.repo.SubmissionRepo;
import edu.demo.edubackend.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TGradingService {

    private final SubmissionRepo submissionRepo;
    private final AssignmentRepo assignmentRepo;
    private final SubfileRepo subfileRepo;
    private final UserRepo userRepo;
    private  final CourseRepository courseRepo;

    @Transactional(readOnly = true)
    public List<SubmissionSummaryDto> getSubmissionsForAssignment(String teacherEmail, Long assignmentId) {
        // 1. 获取教师
        User teacher = userRepo.findByEmail(teacherEmail)
                .orElseThrow(() -> new RuntimeException("Teacher not found: " + teacherEmail));

        // 2. 获取作业并验证权限
        Assignment assignment = assignmentRepo.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found: " + assignmentId));

        Course course = assignment.getCourse();
        if (!course.getInstructor().getId().equals(teacher.getId())) {
            throw new AccessDeniedException("Only the course instructor can view submissions");
        }

        // 3. 查询所有提交
        List<Submission> submissions = submissionRepo.findByAssignmentId(assignmentId);

        // 4. 组装 DTO
        return submissions.stream()
                .map(submission -> {
                    User student = submission.getStudent();
                    Optional<Subfile> subfileOpt = subfileRepo.findBySubmissionId(submission.getId());
                    
                    return new SubmissionSummaryDto(
                            submission.getId(),
                            student.getId(),
                            student.getName(),
                            student.getEmail(),
                            submission.getSubmittedAt(),
                            submission.getGrade(),
                            subfileOpt.isPresent()
                    );
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public SubmissionDetailDto getSubmissionDetail(String teacherEmail, Long submissionId) {
        // 1. 获取教师
        User teacher = userRepo.findByEmail(teacherEmail)
                .orElseThrow(() -> new RuntimeException("Teacher not found: " + teacherEmail));

        // 2. 获取提交
        Submission submission = submissionRepo.findById(submissionId)
                .orElseThrow(() -> new RuntimeException("Submission not found: " + submissionId));

        // 3. 权限校验
        Assignment assignment = submission.getAssignment();
        Course course = assignment.getCourse();
        if (!course.getInstructor().getId().equals(teacher.getId())) {
            throw new AccessDeniedException("Only the course instructor can view this submission");
        }

        // 4. 获取文件信息
        Optional<Subfile> subfileOpt = subfileRepo.findBySubmissionId(submissionId);
        FileInfoDto fileInfo = subfileOpt.map(subfile -> new FileInfoDto(
                subfile.getId(),
                subfile.getFileNameOriginal(),
                "/api/files/download/" + subfile.getId(),
                subfile.getFileSize(),
                subfile.getFileType()
        )).orElse(null);

        // 5. 组装 DTO
        User student = submission.getStudent();
        return new SubmissionDetailDto(
                submission.getId(),
                assignment.getId(),
                assignment.getTitle(),
                student.getId(),
                student.getName(),
                student.getEmail(),
                submission.getGrade(),
                submission.getFeedback(),
                submission.getSubmittedAt(),
                fileInfo
        );
    }

    @Transactional
    public void gradeSubmission(String teacherEmail, Long submissionId, GradeSubmissionRequest request) {
        // 1. 获取教师
        User teacher = userRepo.findByEmail(teacherEmail)
                .orElseThrow(() -> new RuntimeException("Teacher not found: " + teacherEmail));

        // 2. 获取提交
        Submission submission = submissionRepo.findById(submissionId)
                .orElseThrow(() -> new RuntimeException("Submission not found: " + submissionId));

        // 3. 权限校验
        Assignment assignment = submission.getAssignment();
        Course course = assignment.getCourse();
        if (!course.getInstructor().getId().equals(teacher.getId())) {
            throw new AccessDeniedException("Only the course instructor can grade this submission");
        }

        // 4. 验证分数合法性
        BigDecimal grade = request.grade();
        if (grade.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Grade cannot be negative");
        }
        if (assignment.getMark() != null && grade.compareTo(assignment.getMark()) > 0) {
            throw new IllegalArgumentException("Grade cannot exceed assignment total mark: " + assignment.getMark());
        }

        // 5. 更新分数和反馈
        submission.setGrade(grade);
        submission.setFeedback(request.feedback());
        submissionRepo.save(submission);
    }

    /** 教师端：返回当前教师名下的课程（用于 Grading 页下拉框） */
    public List<CourseForTeacherDto> listTeacherCourses(String teacherEmail) {
        List<Course> courses = courseRepo.findByInstructorEmail(teacherEmail);
        return courses.stream()
                .map(c -> new CourseForTeacherDto(c.getId(), c.getTitle()))
                .toList();
    }

    /** 根据课程ID返回该课程作业列表（id + title）——纯粹查询，无额外校验 */
    public List<AssignmentOptionDto> listAssignmentsForCourse(Long courseId) {
        List<Assignment> list = assignmentRepo.findByCourseIdOrderByCreatedAtDesc(courseId);
        return list.stream()
                .map(a -> new AssignmentOptionDto(a.getId(), a.getTitle()))
                .toList();
    }

}

