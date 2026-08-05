package edu.demo.edubackend.service;

import edu.demo.edubackend.dto.CourseForTeacherDto;
import edu.demo.edubackend.dto.TAnnouncementCreateRequest;
import edu.demo.edubackend.dto.TAnnouncementDto;
import edu.demo.edubackend.dto.TAnnouncementUpdateRequest;
import edu.demo.edubackend.entity.Announcement;
import edu.demo.edubackend.entity.Course;
import edu.demo.edubackend.entity.User;
import edu.demo.edubackend.repo.AnnouncementRepo;
import edu.demo.edubackend.repo.CourseRepository;
import edu.demo.edubackend.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TAnnouncementService {

    private final AnnouncementRepo announcementRepo;
    private final CourseRepository courseRepository;
    private final UserRepo userRepo;

    /** 教师发布公告页面：列出当前教师名下所有课程（id + title） */
    public List<CourseForTeacherDto> listTeacherCourses(String teacherEmail) {
        List<Course> courses = courseRepository.findByInstructorEmail(teacherEmail);
        return courses.stream()
                .map(c -> new CourseForTeacherDto(c.getId(), c.getTitle()))
                .toList();
    }

    /**
     * 创建公告
     */
    @Transactional
    public TAnnouncementDto create(String email, TAnnouncementCreateRequest request) {
        // 验证课程归属
        Course course = verifyTeacherOwnership(email, request.getCourseId());
        
        // 创建公告
        Announcement announcement = new Announcement();
        announcement.setTitle(request.getTitle());
        announcement.setContent(request.getContent());
        announcement.setCourse(course);
        
        Announcement saved = announcementRepo.save(announcement);
        return toDto(saved);
    }

    /**
     * 更新公告
     */
    @Transactional
    public TAnnouncementDto update(String email, Long announcementId, TAnnouncementUpdateRequest request) {
        // 查找公告
        Announcement announcement = announcementRepo.findById(announcementId)
                .orElseThrow(() -> new RuntimeException("Announcement not found"));
        
        // 验证教师是否拥有该公告所属课程的权限
        verifyTeacherOwnership(email, announcement.getCourse().getId());
        
        // 更新字段（只更新非空字段）
        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            announcement.setTitle(request.getTitle());
        }
        if (request.getContent() != null && !request.getContent().isBlank()) {
            announcement.setContent(request.getContent());
        }
        
        Announcement updated = announcementRepo.save(announcement);
        return toDto(updated);
    }

    /**
     * 删除公告（硬删除）
     */
    @Transactional
    public void delete(String email, Long announcementId) {
        // 查找公告
        Announcement announcement = announcementRepo.findById(announcementId)
                .orElseThrow(() -> new RuntimeException("Announcement not found"));
        
        // 验证教师是否拥有该公告所属课程的权限
        verifyTeacherOwnership(email, announcement.getCourse().getId());
        
        // 硬删除
        announcementRepo.deleteById(announcementId);
    }

    /**
     * 查询教师某个课程的所有公告
     */
    @Transactional(readOnly = true)
    public List<TAnnouncementDto> listByCourse(String email, Long courseId) {
        // 验证课程归属
        verifyTeacherOwnership(email, courseId);
        
        // 查询公告列表
        List<Announcement> announcements = announcementRepo.findByCourseWithInstructor(courseId);
        return announcements.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * 验证当前教师是否负责该课程
     * @return 如果验证通过，返回课程对象
     * @throws RuntimeException 如果课程不存在或教师无权限
     */
    private Course verifyTeacherOwnership(String email, Long courseId) {
        // 查找课程
        Course course = courseRepository.findByIdWithInstructor(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        
        // 查找当前教师
        User teacher = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        
        // 验证课程的 instructor 是否是当前教师
        if (course.getInstructor() == null || !course.getInstructor().getId().equals(teacher.getId())) {
            throw new RuntimeException("You do not have permission to manage announcements for this course");
        }
        
        return course;
    }

    /**
     * 将实体转换为 DTO
     */
    private TAnnouncementDto toDto(Announcement announcement) {
        TAnnouncementDto dto = new TAnnouncementDto();
        dto.setId(announcement.getId());
        dto.setTitle(announcement.getTitle());
        dto.setContent(announcement.getContent());
        dto.setCourseId(announcement.getCourse() != null ? announcement.getCourse().getId() : null);
        dto.setCourseName(announcement.getCourse() != null ? announcement.getCourse().getTitle() : null);
        dto.setCreatedAt(announcement.getCreatedAt() != null ? announcement.getCreatedAt().toString() : null);
        return dto;
    }
}

