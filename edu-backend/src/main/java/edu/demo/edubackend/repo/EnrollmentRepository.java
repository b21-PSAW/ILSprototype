package edu.demo.edubackend.repo;

import edu.demo.edubackend.entity.Course;
import edu.demo.edubackend.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    long countDistinctUserByCourseIn(List<Course> courses);
}
