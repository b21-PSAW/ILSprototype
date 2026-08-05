// edu/demo/edubackend/api/StudentCourseMarksController.java
package edu.demo.edubackend.api;

import edu.demo.edubackend.dto.CourseMarksDto;
import edu.demo.edubackend.service.StudentCourseMarksService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student/courses")
@RequiredArgsConstructor
public class StudentCourseMarksController {

    private final StudentCourseMarksService marksService;

    @GetMapping("/{courseId}/marks")
    public ResponseEntity<CourseMarksDto> getCourseMarks(@PathVariable Long courseId) {
        return ResponseEntity.ok(marksService.getCourseMarks(courseId));
    }
}
