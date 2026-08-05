package edu.demo.edubackend.api;

import edu.demo.edubackend.dto.CourseDetailDto;
import edu.demo.edubackend.service.SCourseDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student/courses")
@RequiredArgsConstructor
public class SCourseDetailController {

    private final SCourseDetailService courseDetailService;

    @GetMapping("/detail/{courseId}")
    public ResponseEntity<CourseDetailDto> getCourseDetail(@PathVariable Long courseId) {
        CourseDetailDto dto = courseDetailService.getCourseDetail(courseId);
        return ResponseEntity.ok(dto);
    }
}
