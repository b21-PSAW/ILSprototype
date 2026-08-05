package edu.demo.edubackend.api;

import edu.demo.edubackend.dto.*;
import edu.demo.edubackend.service.TGradingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teacher/grading")
@RequiredArgsConstructor
public class TGradingController {

    private final TGradingService gradingService;

    @GetMapping("/assignments/{assignmentId}/submissions")
    public ResponseEntity<List<SubmissionSummaryDto>> getSubmissions(
            @PathVariable Long assignmentId
    ) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String teacherEmail = auth.getName();
        
        try {
            List<SubmissionSummaryDto> submissions = gradingService.getSubmissionsForAssignment(teacherEmail, assignmentId);
            return ResponseEntity.ok(submissions);
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(403).body(null);
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(null);
        }
    }

    @GetMapping("/submissions/{submissionId}")
    public ResponseEntity<?> getSubmissionDetail(
            @PathVariable Long submissionId
    ) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String teacherEmail = auth.getName();
        
        try {
            SubmissionDetailDto detail = gradingService.getSubmissionDetail(teacherEmail, submissionId);
            return ResponseEntity.ok(detail);
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/submissions/{submissionId}/grade")
    public ResponseEntity<?> gradeSubmission(
            @PathVariable Long submissionId,
            @Valid @RequestBody GradeSubmissionRequest request
    ) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String teacherEmail = auth.getName();
        
        try {
            gradingService.gradeSubmission(teacherEmail, submissionId, request);
            return ResponseEntity.ok(Map.of("message", "Graded successfully"));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        }
    }

    /** ✅ 新增：当前教师名下所有课程（id + title） */
    @GetMapping("/my-courses")
    public ResponseEntity<List<CourseForTeacherDto>> listMyCourses(Authentication authentication) {
        String teacherEmail = authentication.getName();
        List<CourseForTeacherDto> list = gradingService.listTeacherCourses(teacherEmail);
        return ResponseEntity.ok(list);
    }

    /** 新增：根据课程ID返回作业列表（id + title） */
    @GetMapping("/courses/{courseId}/assignments")
    public ResponseEntity<List<AssignmentOptionDto>> listAssignmentsForCourse(
            @PathVariable Long courseId
    ) {
        return ResponseEntity.ok(gradingService.listAssignmentsForCourse(courseId));
    }
}

