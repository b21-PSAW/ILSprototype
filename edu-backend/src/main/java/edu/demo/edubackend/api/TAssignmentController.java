package edu.demo.edubackend.api;

import edu.demo.edubackend.dto.CourseForTeacherDto;
import edu.demo.edubackend.dto.PublishAssignmentRequest;
import edu.demo.edubackend.dto.PublishAssignmentResponse;
import edu.demo.edubackend.entity.Assignment;
import edu.demo.edubackend.service.TAssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
public class TAssignmentController {
    private final TAssignmentService assignmentService;

    @GetMapping("/courses")
    public ResponseEntity<List<CourseForTeacherDto>> getTeacherCourses() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String teacherEmail = auth.getName();
        return ResponseEntity.ok(assignmentService.getTeacherCourses(teacherEmail));
    }

    @PostMapping("/publish")
    public ResponseEntity<?> publishAssignment(@RequestBody PublishAssignmentRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String teacherEmail = auth.getName();

        try {
            Assignment assignment = assignmentService.publishAssignment(teacherEmail, request);
            return ResponseEntity.ok(new PublishAssignmentResponse(
                    assignment.getId(),
                    assignment.getTitle(),
                    "Assignment published successfully"
            ));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        }
    }
}

