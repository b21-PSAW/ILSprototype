//package edu.demo.edubackend.service;
//
//import edu.demo.edubackend.dto.AssignmentListDto;
//import edu.demo.edubackend.entity.Assignment;
//import edu.demo.edubackend.repo.AssignmentRepo;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//public class SAssignmentQueryService {
//
//    private final AssignmentRepo assignmentRepo;
//
//    public List<AssignmentListDto> getAssignmentsByCourse(Long courseId) {
//        List<Assignment> list = assignmentRepo.findByCourseId(courseId);
//        return list.stream()
//                .map(a -> new AssignmentListDto(
//                        a.getId(),
//                        a.getTitle(),
//                        a.getMark() != null ? a.getMark().doubleValue() : null,
//                        a.getDueDate() != null ? a.getDueDate().toString() : null
//                ))
//                .collect(Collectors.toList());
//    }
//}


package edu.demo.edubackend.service;

import edu.demo.edubackend.dto.AssignmentListDto;
import edu.demo.edubackend.dto.AssignmentListGroupedDto;
import edu.demo.edubackend.entity.Assignment;
import edu.demo.edubackend.entity.Submission;
import edu.demo.edubackend.entity.User;
import edu.demo.edubackend.repo.AssignmentRepo;
import edu.demo.edubackend.repo.SubmissionRepo;
import edu.demo.edubackend.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SAssignmentQueryService {

    private final AssignmentRepo assignmentRepo;
    private final SubmissionRepo submissionRepo;
    private final UserRepo userRepo;

    public AssignmentListGroupedDto getAssignmentsByCourseGrouped(Long courseId) {
        // 1) 当前学生
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        var student = userRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Student not found for email: " + email));

        // 2) 拉取课程下所有作业
        List<Assignment> all = assignmentRepo.findByCourseId(courseId);

        // 课程名（可选）
        String courseTitle = all.isEmpty() ? null : all.get(0).getCourse().getTitle();

        // 3) 批量查该学生在这批作业上的提交
        List<Long> ids = all.stream().map(Assignment::getId).toList();
        Map<Long, Submission> subByAid = submissionRepo
                .findByStudentIdAndAssignmentIdIn(student.getId(), ids)
                .stream()
                .collect(Collectors.toMap(s -> s.getAssignment().getId(), s -> s));

        // 4) 计算状态并分组
        LocalDateTime now = LocalDateTime.now();
        List<AssignmentListDto> upcoming = new ArrayList<>();
        List<AssignmentListDto> past = new ArrayList<>();

        for (Assignment a : all) {
            Submission sub = subByAid.get(a.getId());

            String dueStr = a.getDueDate() != null ? a.getDueDate().toString() : null;
            Double mark = a.getMark() != null ? a.getMark().doubleValue() : null;

            String status;
            if (sub == null) {
                // 没有提交记录：未过期=Pending；已过期=Missing
                status = (a.getDueDate() != null && now.isAfter(a.getDueDate())) ? "Missing" : "Pending";
            } else {
                if (a.getDueDate() != null && sub.getSubmittedAt() != null && sub.getSubmittedAt().isAfter(a.getDueDate())) {
                    status = "Late";
                } else {
                    status = "Submitted";
                }
            }

            AssignmentListDto dto = new AssignmentListDto(
                    a.getId(),
                    a.getTitle(),
                    mark,
                    dueStr,
                    status
            );

            // 分组：upcoming(未过截止) vs past(已过截止)
            boolean isPast = (a.getDueDate() != null && now.isAfter(a.getDueDate()));
            if (isPast) {
                past.add(dto);
            } else {
                upcoming.add(dto);
            }
        }

        // 可选：各自按截止时间排序
        Comparator<AssignmentListDto> byDue = Comparator.comparing(
                AssignmentListDto::getDueDate,
                Comparator.nullsLast(String::compareTo)
        );
        upcoming.sort(byDue);
        past.sort(byDue);

        return new AssignmentListGroupedDto(courseId, courseTitle, upcoming, past);
    }


    public List<AssignmentListDto> getAssignmentsByCourse(Long courseId) {
//        List<Assignment> list = assignmentRepo.findByCourseId(courseId);
//        return list.stream()
//                .map(a -> new AssignmentListDto(
//                        a.getId(),
//                        a.getTitle(),
//                        a.getMark() != null ? a.getMark().doubleValue() : null,
//                        a.getDueDate() != null ? a.getDueDate().toString() : null
//                ))
//                .collect(Collectors.toList());

        // 1. 从 JWT 获取当前学生信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String studentEmail = authentication.getName();
        User student = userRepo.findByEmail(studentEmail)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + studentEmail));

        // 2. 查询该课程所有作业
        List<Assignment> assignments = assignmentRepo.findByCourseId(courseId);

        // 3. 对每个作业生成 DTO
        return assignments.stream()
                .map(a -> {
                    // 查找学生是否已提交
                    Optional<Submission> submissionOpt =
                            submissionRepo.findByAssignmentIdAndStudentId(a.getId(), student.getId());

                    String status;
                    LocalDateTime now = LocalDateTime.now();

                    if (submissionOpt.isPresent()) {
                        Submission s = submissionOpt.get();
                        // 已提交
                        if (s.getSubmittedAt() != null && s.getSubmittedAt().isAfter(a.getDueDate())) {
                            status = "Late";
                        } else {
                            status = "Submitted";
                        }
                    } else {
                        // 未提交
                        if (a.getDueDate() != null && now.isAfter(a.getDueDate())) {
                            status = "Missing";
                        } else {
                            status = "Pending";
                        }
                    }

                    return new AssignmentListDto(
                            a.getId(),
                            a.getTitle(),
                            a.getMark() != null ? a.getMark().doubleValue() : null,
                            a.getDueDate() != null ? a.getDueDate().toString() : null,
                            status
                    );
                })
                .collect(Collectors.toList());
    }

}
