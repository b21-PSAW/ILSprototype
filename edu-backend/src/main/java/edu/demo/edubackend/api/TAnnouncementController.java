package edu.demo.edubackend.api;

import edu.demo.edubackend.dto.CourseForTeacherDto;
import edu.demo.edubackend.dto.TAnnouncementCreateRequest;
import edu.demo.edubackend.dto.TAnnouncementDto;
import edu.demo.edubackend.dto.TAnnouncementUpdateRequest;
import edu.demo.edubackend.service.TAnnouncementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teacher/announcements")
@RequiredArgsConstructor
public class TAnnouncementController {

    private final TAnnouncementService announcementService;



    /**
     * 创建公告
     */
    @PostMapping
    public ResponseEntity<?> createAnnouncement(
            @RequestBody @Valid TAnnouncementCreateRequest request,
            Authentication authentication) {
        try {
            String email = authentication.getName(); // 从 JWT 获取教师 email
            TAnnouncementDto dto = announcementService.create(email, request);
            return ResponseEntity.ok(dto);
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 更新公告
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateAnnouncement(
            @PathVariable Long id,
            @RequestBody @Valid TAnnouncementUpdateRequest request,
            Authentication authentication) {
        try {
            String email = authentication.getName();
            TAnnouncementDto dto = announcementService.update(email, id, request);
            return ResponseEntity.ok(dto);
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 删除公告
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAnnouncement(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            String email = authentication.getName();
            announcementService.delete(email, id);
            return ResponseEntity.ok(Map.of("message", "Announcement deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 查询教师某个课程的所有公告
     */
    @GetMapping("/by-course/{courseId}")
    public ResponseEntity<?> listAnnouncementsByCourse(
            @PathVariable Long courseId,
            Authentication authentication) {
        try {
            String email = authentication.getName();
            List<TAnnouncementDto> announcements = announcementService.listByCourse(email, courseId);
            return ResponseEntity.ok(announcements);
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        }
    }

    /** ✅ 新增：发布页需要的课程下拉列表（当前教师的所有课程） */
    @GetMapping("/my-courses")
    public ResponseEntity<?> listMyCourses(Authentication authentication) {
        try {
            String email = authentication.getName(); // 从 JWT 拿教师 email
            List<CourseForTeacherDto> list = announcementService.listTeacherCourses(email);
            return ResponseEntity.ok(list);
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        }
    }

}

