// src/main/java/edu/demo/edubackend/service/SAnnouncementService.java
package edu.demo.edubackend.service;

import edu.demo.edubackend.dto.SAnnounceDto;
import edu.demo.edubackend.entity.Announcement;
import edu.demo.edubackend.repo.AnnouncementRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SAnnouncementService {

    private final AnnouncementRepo announcementRepo;

    public List<SAnnounceDto> getByCourse(Long courseId) {
        List<Announcement> list = announcementRepo.findByCourseWithInstructor(courseId);
        return list.stream().map(this::toDto).toList();
    }

    public List<SAnnounceDto> getAll() {
        List<Announcement> list = announcementRepo.findAllWithInstructor();
        return list.stream().map(this::toDto).toList();
    }

    private SAnnounceDto toDto(Announcement a) {
        return new SAnnounceDto(
                a.getId(),
                a.getTitle(),
                a.getContent(),
                a.getCourse() != null ? a.getCourse().getTitle() : null,
                (a.getCourse() != null && a.getCourse().getInstructor() != null)
                        ? a.getCourse().getInstructor().getName() : null,
                a.getCreatedAt() != null ? a.getCreatedAt().toString() : null
        );
    }
}
