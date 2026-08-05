// src/main/java/edu/demo/edubackend/api/SAnnounceController.java
package edu.demo.edubackend.api;

import edu.demo.edubackend.dto.SAnnounceDto;
import edu.demo.edubackend.service.SAnnouncementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student/announcements")
@RequiredArgsConstructor
public class SAnnounceController {

    private final SAnnouncementService service;

    @GetMapping("/by-course/{courseId}")
    public ResponseEntity<List<SAnnounceDto>> listByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(service.getByCourse(courseId));
    }

    @GetMapping("/all")
    public ResponseEntity<List<SAnnounceDto>> listAll() {
        return ResponseEntity.ok(service.getAll());
    }
}
