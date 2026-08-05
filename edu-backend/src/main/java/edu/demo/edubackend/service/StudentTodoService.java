package edu.demo.edubackend.service;

import edu.demo.edubackend.dto.StudentTodoDto;
import edu.demo.edubackend.entity.Assignment;
import edu.demo.edubackend.repo.AssignmentRepo;
import edu.demo.edubackend.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentTodoService {

    private final AssignmentRepo assignmentRepo;
    private final UserRepo userRepo;

    public List<StudentTodoDto> getTodoListForCurrentStudent() {
        // 从JWT上下文获取当前用户邮箱
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        var student = userRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Student not found for email: " + email));

        // 查询条件：截止时间 > 当前时间 && 当前学生未提交
        List<Assignment> pendingAssignments =
                assignmentRepo.findPendingAssignments(student.getId(), LocalDateTime.now());

        // 转换成 DTO
        return pendingAssignments.stream()
                .map(a -> new StudentTodoDto(
                        a.getId(),
                        a.getTitle(),
                        a.getCourse() != null ? a.getCourse().getTitle() : "Unknown Course",
                        a.getDueDate() != null ? a.getDueDate().toString() : null
                ))
                .collect(Collectors.toList());
    }
}
