package edu.demo.edubackend.service;

import edu.demo.edubackend.dto.CourseDetailDto;
import edu.demo.edubackend.entity.Course;
import edu.demo.edubackend.entity.User;
import edu.demo.edubackend.repo.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SCourseDetailService {

    private final CourseRepository courseRepository;

    public CourseDetailDto getCourseDetail(Long courseId) {
        Course course = courseRepository.findByIdWithInstructor(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found: " + courseId));

        User instructor = course.getInstructor();

        return new CourseDetailDto(
                course.getId(),
                course.getTitle(),
                course.getDescription(),
                instructor != null && instructor.getName() != null ? instructor.getName() : "N/A",
                course.getCreatedAt() != null ? course.getCreatedAt().toString() : null
        );
    }
}
