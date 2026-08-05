// edu/demo/edubackend/service/StudentCourseMarksService.java
package edu.demo.edubackend.service;

import edu.demo.edubackend.dto.*;
import edu.demo.edubackend.entity.Assignment;
import edu.demo.edubackend.entity.Submission;
import edu.demo.edubackend.repo.AssignmentRepo;
import edu.demo.edubackend.repo.SubmissionRepo;
import edu.demo.edubackend.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentCourseMarksService {

    private final AssignmentRepo assignmentRepo;
    private final SubmissionRepo submissionRepo;
    private final UserRepo userRepo;

    public CourseMarksDto getCourseMarks(Long courseId) {
        // 1) 当前学生
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        var student = userRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Student not found for email: " + email));

        // 2) 课程作业
        List<Assignment> assignments = assignmentRepo.findByCourseIdWithCourse(courseId);
        String courseTitle = assignments.isEmpty() ? null : assignments.get(0).getCourse().getTitle();

        // 3) 学生在这些作业上的提交
        List<Long> assignmentIds = assignments.stream().map(Assignment::getId).toList();
        Map<Long, Submission> subByAssignmentId = submissionRepo
                .findByStudentIdAndAssignmentIdIn(student.getId(), assignmentIds)
                .stream()
                .collect(Collectors.toMap(s -> s.getAssignment().getId(), s -> s));

        // 4) 计算课程总分（sum of mark）
        BigDecimal total = assignments.stream()
                .map(a -> a.getMark() == null ? BigDecimal.ZERO : a.getMark())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        double totalPoints = total.doubleValue();
        LocalDateTime now = LocalDateTime.now();

        // 5) 组装每个作业的 DTO（含权重）
        List<AssignmentMarkDto> items = assignments.stream()
                .map(a -> {
                    Submission sub = subByAssignmentId.get(a.getId());

                    String dueStr = a.getDueDate() != null ? a.getDueDate().toString() : null;
                    String submittedStr = (sub != null && sub.getSubmittedAt() != null)
                            ? sub.getSubmittedAt().toString() : null;

                    String status;
                    if (sub == null) {
                        status = (a.getDueDate() != null && now.isAfter(a.getDueDate())) ? "Missing" : "Pending";
                    } else {
                        if (a.getDueDate() != null && sub.getSubmittedAt() != null && sub.getSubmittedAt().isAfter(a.getDueDate())) {
                            status = "Late";
                        } else {
                            status = "Submitted";
                        }
                    }

                    Double pointsPossible = a.getMark() != null ? a.getMark().doubleValue() : null;
                    Double studentScore = (sub != null && sub.getGrade() != null) ? sub.getGrade().doubleValue() : null;

                    double weightPercent = 0.0;
                    if (a.getMark() != null && totalPoints > 0.0) {
                        weightPercent = (a.getMark().doubleValue() / totalPoints) * 100.0;
                    }

                    return new AssignmentMarkDto(
                            a.getId(),
                            a.getTitle(),
                            dueStr,
                            submittedStr,
                            status,
                            pointsPossible,
                            studentScore,
                            weightPercent
                    );
                })
                // 可选：按截止时间排序
                .sorted(Comparator.comparing(AssignmentMarkDto::getDueDate,
                        Comparator.nullsLast(String::compareTo)))
                .collect(Collectors.toList());

        return new CourseMarksDto(courseId, courseTitle, totalPoints, items);
    }
}
