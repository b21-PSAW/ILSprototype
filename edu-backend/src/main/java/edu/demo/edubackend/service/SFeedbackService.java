package edu.demo.edubackend.service;

import edu.demo.edubackend.dto.CourseDTO;
import edu.demo.edubackend.dto.FeedbackCreateRequest;
import edu.demo.edubackend.dto.FeedbackDto;
import edu.demo.edubackend.entity.Course;
import edu.demo.edubackend.entity.Feedback;
import edu.demo.edubackend.entity.User;
import edu.demo.edubackend.repo.CourseRepository;
import edu.demo.edubackend.repo.FeedbackRepo;
import edu.demo.edubackend.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SFeedbackService {

    private final FeedbackRepo feedbackRepo;
    private final UserRepo userRepo;
    private final CourseRepository courseRepository;

    public FeedbackDto create(FeedbackCreateRequest req) {
        // 1) 当前学生（从JWT）
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        User student = userRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + email));

        // 2) 课程
        Course course = courseRepository.findById(req.getCourseId())
                .orElseThrow(() -> new IllegalArgumentException("Course not found: " + req.getCourseId()));

        // 3) 保存
        Feedback f = new Feedback();
        f.setTitle(req.getTitle());
        f.setContent(req.getContent());
        f.setStudent(student);
        f.setCourse(course);
        Feedback saved = feedbackRepo.save(f); // createdAt 由 @PrePersist 自动填充

        // 4) 返回 DTO
        return new FeedbackDto(
                saved.getId(),
                course.getId(),
                student.getId(),
                saved.getTitle(),
                saved.getContent(),
                saved.getCreatedAt() != null ? saved.getCreatedAt().toString() : null
        );
    }

    public List<FeedbackDto> getMyFeedbacks() {
        // 1) 获取当前学生
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        User student = userRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + email));

        // 2) 查询该学生的所有反馈
        List<Feedback> feedbacks = feedbackRepo.findByStudentIdOrderByCreatedAtDesc(student.getId());

        // 3) 转换为 DTO
        return feedbacks.stream()
                .map(f -> new FeedbackDto(
                        f.getId(),
                        f.getCourse() != null ? f.getCourse().getId() : null,
                        f.getStudent() != null ? f.getStudent().getId() : null,
                        f.getTitle(),
                        f.getContent(),
                        f.getCreatedAt() != null ? f.getCreatedAt().toString() : null
                ))
                .collect(Collectors.toList());
    }

    /** ✅ 新增：返回系统中所有课程（只含 id 和 title） */
    public List<CourseDTO> listAllCourses() {
        // 如需不排序可用：courseRepository.findAll()
        var courses = courseRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        return courses.stream()
                .map(c -> new CourseDTO(c.getId(), c.getTitle()))
                .toList();
    }
}
