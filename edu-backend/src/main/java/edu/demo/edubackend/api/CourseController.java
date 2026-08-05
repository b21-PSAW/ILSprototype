package edu.demo.edubackend.api;

import edu.demo.edubackend.dto.CourseDTO;
import edu.demo.edubackend.repo.CourseRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseRepository courseRepository;

    public CourseController(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @GetMapping
    public List<CourseDTO> getAllCourses() {
        return courseRepository.findAll()
                .stream()
                .map(c -> new CourseDTO(c.getId(), c.getTitle()))
                .collect(Collectors.toList());
    }
}