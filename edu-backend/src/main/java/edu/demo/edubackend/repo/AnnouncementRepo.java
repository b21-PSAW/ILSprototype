package edu.demo.edubackend.repo;

import edu.demo.edubackend.entity.Announcement;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnnouncementRepo extends JpaRepository<Announcement, Long> {

    @Query("""
           SELECT a
           FROM Announcement a
           JOIN FETCH a.course c
           JOIN FETCH c.instructor i
           WHERE c.id = :courseId
           ORDER BY a.createdAt DESC
           """)
    List<Announcement> findByCourseWithInstructor(@Param("courseId") Long courseId);

    @Query("""
           SELECT a
           FROM Announcement a
           JOIN FETCH a.course c
           JOIN FETCH c.instructor i
           ORDER BY a.createdAt DESC
           """)
    List<Announcement> findAllWithInstructor();
}
