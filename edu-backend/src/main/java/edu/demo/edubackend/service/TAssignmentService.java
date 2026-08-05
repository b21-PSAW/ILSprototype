package edu.demo.edubackend.service;

import edu.demo.edubackend.dto.CourseForTeacherDto;
import edu.demo.edubackend.dto.PublishAssignmentRequest;
import edu.demo.edubackend.entity.Assignment;
import edu.demo.edubackend.entity.Course;
import edu.demo.edubackend.entity.User;
import edu.demo.edubackend.repo.AssignmentRepo;
import edu.demo.edubackend.repo.CourseRepository;
import edu.demo.edubackend.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TAssignmentService {
    private final AssignmentRepo assignmentRepo;
    private final CourseRepository courseRepository;
    private final UserRepo userRepo;

    @Transactional(readOnly = true)
    public List<CourseForTeacherDto> getTeacherCourses(String teacherEmail) {
        User teacher = userRepo.findByEmail(teacherEmail)
                .orElseThrow(() -> new RuntimeException("Teacher not found: " + teacherEmail));
        
        return courseRepository.findByInstructor(teacher)
                .stream()
                .map(c -> new CourseForTeacherDto(c.getId(), c.getTitle()))
                .toList();
    }

    @Transactional
    public Assignment publishAssignment(String teacherEmail, PublishAssignmentRequest request) {
        // 1. 获取教师
        User teacher = userRepo.findByEmail(teacherEmail)
                .orElseThrow(() -> new RuntimeException("Teacher not found: " + teacherEmail));

        // 2. 获取课程并验证权限
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new RuntimeException("Course not found: " + request.courseId()));

        if (!course.getInstructor().getId().equals(teacher.getId())) {
            throw new IllegalStateException("Only the course instructor can publish assignments");
        }

        // 3. 创建作业
        Assignment assignment = new Assignment();
        assignment.setTitle(request.title());
        assignment.setDescription(request.description());
        assignment.setRubric(request.rubric() != null ? request.rubric() : "");
        assignment.setDueDate(request.dueDate());
        assignment.setCourse(course);
        
        // mark 字段可选
        if (request.mark() != null) {
            assignment.setMark(request.mark());
        }

        return assignmentRepo.save(assignment);
    }
}

