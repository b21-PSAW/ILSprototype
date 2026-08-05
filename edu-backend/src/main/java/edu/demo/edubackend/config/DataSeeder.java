package edu.demo.edubackend.config;

import edu.demo.edubackend.entity.Announcement;
import edu.demo.edubackend.entity.Course;
import edu.demo.edubackend.entity.User;
import edu.demo.edubackend.repo.AnnouncementRepo;
import edu.demo.edubackend.repo.CourseRepository;
import edu.demo.edubackend.repo.UserRepo;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class DataSeeder {

    private final CourseRepository courseRepository;
    private final UserRepo userRepository;
    private final AnnouncementRepo announcementRepo;

    public DataSeeder(CourseRepository courseRepository, UserRepo userRepository, AnnouncementRepo announcementRepo) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.announcementRepo = announcementRepo;
    }

    @PostConstruct
    public void seedCourses() {
        if (courseRepository.count() == 0) {
            Optional<User> optionalInstructor = userRepository.findById(2L);
            if (optionalInstructor.isEmpty()) {
                System.err.println("No instructor found with ID=2, skipping seeding.");
                return;
            }
            User instructor = optionalInstructor.get();

            List<Course> courses = List.of(
                    buildCourse("Data Structures & Algorithms",
                            "COMP9123 or equivalent course about algorithms and data organization.",
                            instructor),
                    buildCourse("Model Based Software Engineering",
                            "ELEC5620 - focuses on system modelling and UML-based design.",
                            instructor),
                    buildCourse("Python",
                            "COMP9001 Introduction to Python programming, scripting and data manipulation.",
                            instructor),
                    buildCourse("Database Management Systems",
                            "COMP9120 - relational databases, SQL, and data modelling.",
                            instructor)
            );

            courseRepository.saveAll(courses);
            System.out.println("✅ Seeded default courses into database (linked to instructor ID=2).");
        } else {
            System.out.println("ℹ️ Courses already exist, skipping course seeding.");
        }
        
        // Seed announcements independently (regardless of whether courses were just created)
        seedAnnouncementsIfNeeded();
    }

    private void seedAnnouncementsIfNeeded() {
        if (announcementRepo.count() > 0) {
            System.out.println("ℹ️ Announcements already exist, skipping announcement seeding.");
            return;
        }
        
        List<Course> allCourses = courseRepository.findAll();
        if (allCourses.isEmpty()) {
            System.out.println("⚠️ No courses found, cannot seed announcements.");
            return;
        }
        
        seedAnnouncements(allCourses);
    }

    private void seedAnnouncements(List<Course> courses) {
        if (announcementRepo.count() > 0) {
            System.out.println("ℹ️ Announcements already exist, skipping seeding.");
            return;
        }

        for (Course course : courses) {
            // Create 2 announcements per course
            Announcement welcome = new Announcement();
            welcome.setTitle("Welcome to " + course.getTitle());
            welcome.setContent("Welcome to this course! We're excited to have you join us. Please review the syllabus and course materials. If you have any questions, feel free to reach out during office hours.");
            welcome.setCourse(course);
            
            Announcement reminder = new Announcement();
            reminder.setTitle("Assignment Due Date Reminder");
            reminder.setContent("This is a reminder that the first assignment is due next week. Please make sure to submit your work on time. Late submissions will receive a grade penalty unless you have an approved extension.");
            reminder.setCourse(course);
            
            announcementRepo.saveAll(List.of(welcome, reminder));
        }
        
        System.out.println("✅ Seeded announcements for all courses.");
    }

    private Course buildCourse(String title, String description, User instructor) {
        Course c = new Course();
        c.setTitle(title);
        c.setDescription(description);
        c.setInstructor(instructor);
        return c;
    }
}

