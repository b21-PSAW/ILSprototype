package edu.demo.edubackend.service;

import edu.demo.edubackend.dto.StudentDashboardSummaryDto;
//import edu.demo.edubackend.dto.TeacherDashboardSummaryDto;
import edu.demo.edubackend.entity.Course;
import edu.demo.edubackend.entity.User;
import edu.demo.edubackend.repo.CourseRepository;
import edu.demo.edubackend.repo.EnrollmentRepository;
import edu.demo.edubackend.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SDashboardService {

    private final CourseRepository courseRepository;

    /**
     * 获取系统中所有课程的基本信息（目前仅返回 id 与 title）
     */
    @Transactional(readOnly = true)
    public List<StudentDashboardSummaryDto> getStudentDashboardSummary() {
        List<Course> courses = courseRepository.findAllWithInstructor();
        return courses.stream()
                .map(course -> {
                    // 3. 安全地获取关联的 Instructor 对象
                    User instructor = course.getInstructor();

                    // 4. 安全地获取教师姓名
                    String instructorName = (instructor != null && instructor.getName() != null)
                            ? instructor.getName() // 如果教师存在且姓名不为空，则使用姓名
                            : "Instructor N/A";   // 否则显示 "N/A"

                    // 5. 使用 record 的构造函数创建 DTO
                    return new StudentDashboardSummaryDto(
                            course.getId(),
                            course.getTitle(),
                            instructorName
                    );
                })
                .collect(Collectors.toList()); // 收集结果为 List
    }
}
