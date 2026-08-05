package edu.demo.edubackend.service;

import edu.demo.edubackend.dto.TeacherDashboardSummaryDto;
import edu.demo.edubackend.entity.Course;
import edu.demo.edubackend.entity.User;
import edu.demo.edubackend.repo.CourseRepository;
import edu.demo.edubackend.repo.EnrollmentRepository;
import edu.demo.edubackend.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TDashboardService {

    private final UserRepo userRepo;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Transactional(readOnly = true)
    public TeacherDashboardSummaryDto getTeacherDashboardSummary(String teacherEmail) {
        // 1. 根据邮箱找到教师用户实体
        User teacher = userRepo.findByEmail(teacherEmail)
                .orElseThrow(() -> new RuntimeException("Teacher not found with email: " + teacherEmail));

        // 2. 使用 CourseRepository 统计该教师的课程总数
        long courseCount = courseRepository.countByInstructor(teacher);

        // 3. 找到该教师的所有课程
        List<Course> teacherCourses = courseRepository.findByInstructor(teacher);

        long studentCount = 0;
        if (!teacherCourses.isEmpty()) {
            // 4. 如果教师有课程，则使用 EnrollmentRepository 统计不重复的学生总数
            studentCount = enrollmentRepository.countDistinctUserByCourseIn(teacherCourses);
        }

        // 5. 待评分作业数 (目前暂时返回一个假数据，后续可以实现)
        long toGradeCount = 12; // TODO: Implement real logic for grading count

        // 6. 将所有数据封装到 DTO 中并返回
        return new TeacherDashboardSummaryDto(courseCount, studentCount, toGradeCount);
    }
}
