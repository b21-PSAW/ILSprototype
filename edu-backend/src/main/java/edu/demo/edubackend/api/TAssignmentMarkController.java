// src/main/java/edu/demo/edubackend/api/TAssignmentMarkController.java
package edu.demo.edubackend.api;

import edu.demo.edubackend.dto.*;
import edu.demo.edubackend.service.TAssignmentMarkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teacher/class-grades")
@RequiredArgsConstructor
public class TAssignmentMarkController {

    private final TAssignmentMarkService service;

    /** 1) 教师负责课程中、所有已过期的作业（下拉框：id + title） */
    @GetMapping("/past-assignments")
    public ResponseEntity<List<AssignmentOptionDto>> listPastDueAssignments(
            @RequestAttribute("userId") Long teacherId
    ) {
        return ResponseEntity.ok(service.listPastDueAssignmentsForTeacher(teacherId));
    }

    /** 2) Average / Median / PassRate */
    @GetMapping("/assignments/{assignmentId}/stats")
    public ResponseEntity<TMarkStatsDto> stats(@PathVariable Long assignmentId) {
        return ResponseEntity.ok(service.computeStats(assignmentId));
    }

    /** 3) Top5 / Bottom5 */
    @GetMapping("/assignments/{assignmentId}/top5")
    public ResponseEntity<List<NameScoreDto>> top5(@PathVariable Long assignmentId) {
        return ResponseEntity.ok(service.top5(assignmentId));
    }

    @GetMapping("/assignments/{assignmentId}/bottom5")
    public ResponseEntity<List<NameScoreDto>> bottom5(@PathVariable Long assignmentId) {
        return ResponseEntity.ok(service.bottom5(assignmentId));
    }

    /** 4) Scores（降序，含 Submitted/Late/Missing） */
    @GetMapping("/assignments/{assignmentId}/scores")
    public ResponseEntity<List<ScoreRowDto>> scores(@PathVariable Long assignmentId) {
        return ResponseEntity.ok(service.scores(assignmentId));
    }
}
