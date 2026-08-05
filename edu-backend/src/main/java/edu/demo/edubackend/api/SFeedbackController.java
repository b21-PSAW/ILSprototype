// edu/demo/edubackend/api/SFeedbackController.java
package edu.demo.edubackend.api;

import edu.demo.edubackend.dto.CourseDTO;
import edu.demo.edubackend.dto.FeedbackCreateRequest;
import edu.demo.edubackend.dto.FeedbackDto;
import edu.demo.edubackend.service.SFeedbackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student/feedbacks")
@RequiredArgsConstructor
public class SFeedbackController {

    private final SFeedbackService service;

    /**
     * 学生提交反馈：从 JWT 取 studentId，前端只传 courseId / title / content
     */
    @PostMapping
    public ResponseEntity<FeedbackDto> create(@Valid @RequestBody FeedbackCreateRequest req) {
        return ResponseEntity.ok(service.create(req));
    }

    /**
     * 获取当前学生的所有反馈列表
     */
    @GetMapping
    public ResponseEntity<List<FeedbackDto>> getMyFeedbacks() {
        return ResponseEntity.ok(service.getMyFeedbacks());
    }

    /** ✅ 新增：返回系统中所有课程（id + title）用于前端下拉选择 */
    @GetMapping("/courses")
    public ResponseEntity<List<CourseDTO>> listAllCourses() {
        return ResponseEntity.ok(service.listAllCourses());
    }

}
