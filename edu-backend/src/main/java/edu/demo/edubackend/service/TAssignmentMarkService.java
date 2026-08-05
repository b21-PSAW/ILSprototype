// src/main/java/edu/demo/edubackend/service/TAssignmentMarkService.java
package edu.demo.edubackend.service;

import edu.demo.edubackend.dto.*;
import edu.demo.edubackend.entity.Assignment;
import edu.demo.edubackend.entity.Submission;
import edu.demo.edubackend.entity.User;
import edu.demo.edubackend.repo.AssignmentRepo;
import edu.demo.edubackend.repo.SubmissionRepo;
import edu.demo.edubackend.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TAssignmentMarkService {

    private final AssignmentRepo assignmentRepo;
    private final SubmissionRepo submissionRepo;
    private final UserRepo userRepo;

    /** 1) 教师负责课程中、所有已过期的作业（下拉框） */
    public List<AssignmentOptionDto> listPastDueAssignmentsForTeacher(Long teacherId) {
        var now = LocalDateTime.now();
        return assignmentRepo.findPastDueByInstructorId(teacherId, now)
                .stream()
                .map(a -> new AssignmentOptionDto(a.getId(), a.getTitle()))
                .toList();
    }

    /** 2) Average / Median / PassRate */
    public TMarkStatsDto computeStats(Long assignmentId) {
        Assignment a = assignmentRepo.findById(assignmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found: " + assignmentId));

        // 仅 grade != null 的提交用于平均值/中位数
        List<Submission> graded = submissionRepo.findByAssignmentId(assignmentId)
                .stream().filter(s -> s.getGrade() != null).toList();

        double average = 0.0, median = 0.0;
        if (!graded.isEmpty()) {
            List<Double> grades = graded.stream()
                    .map(s -> s.getGrade().doubleValue())
                    .sorted()
                    .toList();
            average = grades.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            int n = grades.size();
            median = (n % 2 == 1) ? grades.get(n / 2)
                    : (grades.get(n / 2 - 1) + grades.get(n / 2)) / 2.0;
        }

        // PassRate：分母=所有学生数量（系统规则：所有学生修所有课）
        BigDecimal mark = a.getMark() != null ? a.getMark() : BigDecimal.ZERO;
        double passLine = mark.doubleValue() * 0.5;

        long passed = submissionRepo.findByAssignmentId(assignmentId).stream()
                .filter(s -> s.getGrade() != null && s.getGrade().doubleValue() >= passLine)
                .count();

        long totalStudents = userRepo.countByRole("ROLE_STUDENT");
        double passRate = (totalStudents == 0) ? 0.0 : (passed * 100.0 / totalStudents);

        return new TMarkStatsDto(round2(average), round2(median), round1(passRate));
    }

    /** 3) Top5 / Bottom5 */
    public List<NameScoreDto> top5(Long assignmentId) {
        return scores(assignmentId).stream()
                .sorted(Comparator.comparingDouble(ScoreRowDto::score).reversed())
                .limit(5)
                .map(r -> new NameScoreDto(r.studentName(), r.score()))
                .toList();
    }

    public List<NameScoreDto> bottom5(Long assignmentId) {
        return scores(assignmentId).stream()
                .sorted(Comparator.comparingDouble(ScoreRowDto::score))
                .limit(5)
                .map(r -> new NameScoreDto(r.studentName(), r.score()))
                .toList();
    }

    /** 4) Scores：按分数降序；Missing 返回 0 分 */
    public List<ScoreRowDto> scores(Long assignmentId) {
        Assignment a = assignmentRepo.findById(assignmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found: " + assignmentId));
        var due = a.getDueDate();

        List<User> students = userRepo.findAllByRole("ROLE_STUDENT");
        Map<Long, Submission> subByStu = submissionRepo.findByAssignmentId(assignmentId).stream()
                .collect(Collectors.toMap(s -> s.getStudent().getId(), s -> s));

        List<ScoreRowDto> rows = new ArrayList<>(students.size());
        for (User stu : students) {
            Submission s = subByStu.get(stu.getId());
            double score;
            String status;
            if (s == null) {
                score = 0.0;
                status = "Missing";
            } else {
                score = (s.getGrade() != null) ? s.getGrade().doubleValue() : 0.0;
                if (s.getSubmittedAt() == null) {
                    status = "Missing";
                } else {
                    status = !s.getSubmittedAt().isAfter(due) ? "Submitted" : "Late";
                }
            }
            rows.add(new ScoreRowDto(stu.getId(), stu.getName(), round2(score), status));
        }

        rows.sort(Comparator.comparingDouble(ScoreRowDto::score).reversed());
        return rows;
    }

    private double round2(double v) { return Math.round(v * 100.0) / 100.0; }
    private double round1(double v) { return Math.round(v * 10.0) / 10.0; }
}
