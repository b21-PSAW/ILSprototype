package edu.demo.edubackend.api;

import edu.demo.edubackend.dto.AssignmentListDto;
import edu.demo.edubackend.dto.StudentDashboardSummaryDto;
import edu.demo.edubackend.dto.TeacherDashboardSummaryDto;
import edu.demo.edubackend.service.SAssignmentService;
import edu.demo.edubackend.service.SDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping({"/api/student", "/api/dashboard"}) // Serve both historic /api/student and new /api/dashboard base paths
@RequiredArgsConstructor
public class SDashboardController {

    private final SDashboardService sDashboardService;
    private final SAssignmentService sAssignmentService;


    @GetMapping("/student-summary")
    public ResponseEntity<List<StudentDashboardSummaryDto>> getStudentDashboardSummary() {
        // 从 Spring Security 的上下文中获取当前登录用户的信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentTeacherEmail = authentication.getName();

        String currentStudentEmail = authentication != null ? authentication.getName() : null;
        // 目前暂不根据 studentEmail 过滤课程

        List<StudentDashboardSummaryDto> courseList = sDashboardService.getStudentDashboardSummary();
        return ResponseEntity.ok(courseList);
    }

//    @GetMapping("/Course-assigment")
//    public ResponseEntity<List<AssignmentListDto>> getAssignmentList() {
//        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//        String currentStudentEmail = auth != null ? auth.getName() : null;
//        // 目前暂不根据 studentEmail 过滤课程
//
//        List<AssignmentListDto> courseList = sAssignmentService.getAssignmentList();
//        return ResponseEntity.ok(courseList);
//    }
}

