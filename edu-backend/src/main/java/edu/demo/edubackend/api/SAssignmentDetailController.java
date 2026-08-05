package edu.demo.edubackend.api;

import edu.demo.edubackend.dto.AssignmentDetailDto;
import edu.demo.edubackend.service.SAssignmentDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student/assignments")
@RequiredArgsConstructor
public class SAssignmentDetailController {

    private final SAssignmentDetailService detailService;

    @GetMapping("/detail/{assignmentId}")
    public ResponseEntity<AssignmentDetailDto> getAssignmentDetail(@PathVariable Long assignmentId) {
        AssignmentDetailDto dto = detailService.getAssignmentDetail(assignmentId);
        return ResponseEntity.ok(dto);
    }
}
