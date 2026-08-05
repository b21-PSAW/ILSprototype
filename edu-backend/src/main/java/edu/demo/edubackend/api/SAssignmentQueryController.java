//package edu.demo.edubackend.api;
//
//import edu.demo.edubackend.dto.AssignmentListDto;
//import edu.demo.edubackend.service.SAssignmentQueryService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/student/assignments")
//@RequiredArgsConstructor
//public class SAssignmentQueryController {
//
//    private final SAssignmentQueryService queryService;
//
//    @GetMapping("/by-course/{courseId}")
//    public ResponseEntity<List<AssignmentListDto>> getAssignmentsByCourse(@PathVariable Long courseId) {
//        List<AssignmentListDto> result = queryService.getAssignmentsByCourse(courseId);
//        return ResponseEntity.ok(result);
//    }
//}


package edu.demo.edubackend.api;

import edu.demo.edubackend.dto.AssignmentListDto;
import edu.demo.edubackend.dto.AssignmentListGroupedDto;
import edu.demo.edubackend.service.SAssignmentQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student/assignments")
@RequiredArgsConstructor
public class SAssignmentQueryController {

    private final SAssignmentQueryService queryService;

    // 新：返回分组后的结果（upcoming/past），并包含 submissionStatus
    @GetMapping("/by-course-group/{courseId}")
    public ResponseEntity<AssignmentListGroupedDto> getAssignmentsByCourseGroup(@PathVariable Long courseId) {
        var result = queryService.getAssignmentsByCourseGrouped(courseId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/by-course/{courseId}")
    public ResponseEntity<List<AssignmentListDto>> getAssignmentsByCourse(@PathVariable Long courseId) {
        List<AssignmentListDto> result = queryService.getAssignmentsByCourse(courseId);
        return ResponseEntity.ok(result);
    }

}
