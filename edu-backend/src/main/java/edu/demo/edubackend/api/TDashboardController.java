package edu.demo.edubackend.api;

import edu.demo.edubackend.dto.TeacherDashboardSummaryDto;
import edu.demo.edubackend.service.TDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard") // 所有此 Controller 的 API 都以 /api/dashboard 开头
@RequiredArgsConstructor
public class TDashboardController {

    private final TDashboardService tDashboardService;

    @GetMapping("/teacher-summary") // 定义 API 的具体路径为 /api/dashboard/teacher-summary
    public ResponseEntity<TeacherDashboardSummaryDto> getTeacherDashboardSummary() {
        // 1. 从 Spring Security 的上下文中获取当前登录用户的信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentTeacherEmail = authentication.getName();

        // 2. 调用 DashboardService 来获取业务数据
        TeacherDashboardSummaryDto summary = tDashboardService.getTeacherDashboardSummary(currentTeacherEmail);

        // 3. 将数据作为成功的响应返回给前端
        return ResponseEntity.ok(summary);
    }
}