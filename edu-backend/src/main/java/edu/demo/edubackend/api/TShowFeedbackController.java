// src/main/java/edu/demo/edubackend/api/TShowFeedbackController.java
package edu.demo.edubackend.api;

import edu.demo.edubackend.dto.FeedbackDto;
import edu.demo.edubackend.service.TShowFeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teacher/feedbacks")
@RequiredArgsConstructor
public class TShowFeedbackController {

    private final TShowFeedbackService service;

    /** 教师名下所有课程的全部反馈（时间倒序） */
    @GetMapping("/all")
    public ResponseEntity<List<FeedbackDto>> listAll() {
        return ResponseEntity.ok(service.listAllForCurrentTeacher());
    }

    /** 按课程筛选（需是该教师的课程，否则返回空列表） */
    @GetMapping("/by-course/{courseId}")
    public ResponseEntity<List<FeedbackDto>> listByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(service.listByCourseForCurrentTeacher(courseId));
    }
}
