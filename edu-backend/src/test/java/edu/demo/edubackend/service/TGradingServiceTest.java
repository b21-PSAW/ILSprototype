package edu.demo.edubackend.service;

import edu.demo.edubackend.dto.*;
import edu.demo.edubackend.entity.*;
import edu.demo.edubackend.repo.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TGradingServiceTest {

    @Mock SubmissionRepo submissionRepo;
    @Mock AssignmentRepo assignmentRepo;
    @Mock SubfileRepo subfileRepo;
    @Mock UserRepo userRepo;
    @Mock CourseRepository courseRepo;

    @InjectMocks TGradingService service;

    private User teacher;
    private User anotherTeacher;
    private User student;
    private Course course;
    private Assignment assignment;
    private Submission submission;
    private Subfile subfile;

    @BeforeEach
    void setUp() {
        teacher = new User(1L, "teacher@demo.edu", "x", "ROLE_TEACHER", "T-Name");
        anotherTeacher = new User(9L, "other@demo.edu", "x", "ROLE_TEACHER", "Other");

        student = new User(100L, "stu@demo.edu", "x", "ROLE_STUDENT", "Stu-Name");

        course = new Course();
        course.setId(10L);
        course.setTitle("Course A");
        course.setInstructor(teacher);

        assignment = new Assignment();
        assignment.setId(20L);
        assignment.setTitle("HW1");
        assignment.setCourse(course);
        assignment.setMark(new BigDecimal("100"));
        assignment.setDueDate(LocalDateTime.now().minusDays(1));
        assignment.setCreatedAt(LocalDateTime.now().minusDays(7));

        submission = new Submission();
        submission.setId(30L);
        submission.setAssignment(assignment);
        submission.setStudent(student);
        submission.setGrade(new BigDecimal("88"));
        submission.setFeedback("good");
        submission.setSubmittedAt(LocalDateTime.now().minusHours(2));

        subfile = new Subfile();
        subfile.setId(40L);
        subfile.setSubmission(submission);
        subfile.setFileNameOriginal("work.pdf");
        subfile.setFileSize(12345L);
        subfile.setFileType("application/pdf");
    }

    // ---------------- getSubmissionsForAssignment ----------------

    @Test
    @DisplayName("getSubmissionsForAssignment：正常返回（含是否有文件标记）")
    void getSubmissionsForAssignment_ok() {
        when(userRepo.findByEmail("teacher@demo.edu")).thenReturn(Optional.of(teacher));
        when(assignmentRepo.findById(20L)).thenReturn(Optional.of(assignment));
        when(submissionRepo.findByAssignmentId(20L)).thenReturn(List.of(submission));
        when(subfileRepo.findBySubmissionId(30L)).thenReturn(Optional.of(subfile));

        List<SubmissionSummaryDto> list =
                service.getSubmissionsForAssignment("teacher@demo.edu", 20L);

        assertEquals(1, list.size());
        SubmissionSummaryDto dto = list.get(0);
        assertEquals(30L, dto.submissionId());
        assertEquals(100L, dto.studentId());
        assertEquals("Stu-Name", dto.studentName());
        assertEquals("stu@demo.edu", dto.studentEmail());
        assertEquals(new BigDecimal("88"), dto.grade());
        assertTrue(dto.hasFile());

        verify(submissionRepo).findByAssignmentId(20L);
        verify(subfileRepo).findBySubmissionId(30L);
    }

    @Test
    @DisplayName("getSubmissionsForAssignment：非该课程老师 => AccessDenied")
    void getSubmissionsForAssignment_denied() {
        course.setInstructor(anotherTeacher);
        when(userRepo.findByEmail("teacher@demo.edu")).thenReturn(Optional.of(teacher));
        when(assignmentRepo.findById(20L)).thenReturn(Optional.of(assignment));

        assertThrows(AccessDeniedException.class,
                () -> service.getSubmissionsForAssignment("teacher@demo.edu", 20L));
    }

    // ---------------- getSubmissionDetail ----------------

    @Test
    @DisplayName("getSubmissionDetail：正常返回详情（字段名 fileInfo/feedback/submittedAt 对齐）")
    void getSubmissionDetail_ok() {
        when(userRepo.findByEmail("teacher@demo.edu")).thenReturn(Optional.of(teacher));
        when(submissionRepo.findById(30L)).thenReturn(Optional.of(submission));
        when(subfileRepo.findBySubmissionId(30L)).thenReturn(Optional.of(subfile));

        SubmissionDetailDto dto =
                service.getSubmissionDetail("teacher@demo.edu", 30L);

        assertEquals(30L, dto.submissionId());
        assertEquals(20L, dto.assignmentId());
        assertEquals("HW1", dto.assignmentTitle());
        assertEquals(100L, dto.studentId());
        assertEquals("Stu-Name", dto.studentName());
        assertEquals("stu@demo.edu", dto.studentEmail());
        assertEquals(new BigDecimal("88"), dto.grade());
        assertEquals("good", dto.feedback());
        assertNotNull(dto.submittedAt());

        assertNotNull(dto.fileInfo());
        FileInfoDto f = dto.fileInfo();
        assertEquals(40L, f.fileId());
        assertEquals("work.pdf", f.originalName());
        assertEquals("application/pdf", f.fileType());
        assertEquals(12345L, f.fileSize());

        verify(submissionRepo).findById(30L);
        verify(subfileRepo).findBySubmissionId(30L);
    }

    @Test
    @DisplayName("getSubmissionDetail：非该课程老师 => AccessDenied")
    void getSubmissionDetail_denied() {
        course.setInstructor(anotherTeacher);
        when(userRepo.findByEmail("teacher@demo.edu")).thenReturn(Optional.of(teacher));
        when(submissionRepo.findById(30L)).thenReturn(Optional.of(submission));

        assertThrows(AccessDeniedException.class,
                () -> service.getSubmissionDetail("teacher@demo.edu", 30L));
    }

    // ---------------- gradeSubmission ----------------

    @Test
    @DisplayName("gradeSubmission：正常打分并保存")
    void gradeSubmission_ok() {
        when(userRepo.findByEmail("teacher@demo.edu")).thenReturn(Optional.of(teacher));
        when(submissionRepo.findById(30L)).thenReturn(Optional.of(submission));

        GradeSubmissionRequest req =
                new GradeSubmissionRequest(new BigDecimal("95"), "well done");

        service.gradeSubmission("teacher@demo.edu", 30L, req);

        assertEquals(new BigDecimal("95"), submission.getGrade());
        assertEquals("well done", submission.getFeedback());
        verify(submissionRepo).save(submission);
    }

    @Test
    @DisplayName("gradeSubmission：负分 => IllegalArgumentException")
    void gradeSubmission_negative() {
        when(userRepo.findByEmail("teacher@demo.edu")).thenReturn(Optional.of(teacher));
        when(submissionRepo.findById(30L)).thenReturn(Optional.of(submission));

        GradeSubmissionRequest req =
                new GradeSubmissionRequest(new BigDecimal("-1"), "x");

        assertThrows(IllegalArgumentException.class,
                () -> service.gradeSubmission("teacher@demo.edu", 30L, req));
        verify(submissionRepo, never()).save(any());
    }

    @Test
    @DisplayName("gradeSubmission：超过满分 => IllegalArgumentException")
    void gradeSubmission_exceedMark() {
        when(userRepo.findByEmail("teacher@demo.edu")).thenReturn(Optional.of(teacher));
        when(submissionRepo.findById(30L)).thenReturn(Optional.of(submission));

        GradeSubmissionRequest req =
                new GradeSubmissionRequest(new BigDecimal("100.01"), "x");

        assertThrows(IllegalArgumentException.class,
                () -> service.gradeSubmission("teacher@demo.edu", 30L, req));
        verify(submissionRepo, never()).save(any());
    }

    @Test
    @DisplayName("gradeSubmission：非该课程老师 => AccessDenied")
    void gradeSubmission_denied() {
        course.setInstructor(anotherTeacher);
        when(userRepo.findByEmail("teacher@demo.edu")).thenReturn(Optional.of(teacher));
        when(submissionRepo.findById(30L)).thenReturn(Optional.of(submission));

        GradeSubmissionRequest req =
                new GradeSubmissionRequest(new BigDecimal("60"), "ok");

        assertThrows(AccessDeniedException.class,
                () -> service.gradeSubmission("teacher@demo.edu", 30L, req));
        verify(submissionRepo, never()).save(any());
    }

    // ---------------- 简单查询：listTeacherCourses / listAssignmentsForCourse ----------------

    @Test
    @DisplayName("listTeacherCourses：按邮箱查询课程 id+title")
    void listTeacherCourses_ok() {
        when(courseRepo.findByInstructorEmail("teacher@demo.edu"))
                .thenReturn(List.of(course));

        var list = service.listTeacherCourses("teacher@demo.edu");
        assertEquals(1, list.size());
        assertEquals(10L, list.get(0).id());
        assertEquals("Course A", list.get(0).title());
    }

    @Test
    @DisplayName("listAssignmentsForCourse：按 courseId 查询 assignment id+title")
    void listAssignmentsForCourse_ok() {
        Assignment a1 = new Assignment();
        a1.setId(201L); a1.setTitle("HW-A"); a1.setCreatedAt(LocalDateTime.now());

        Assignment a2 = new Assignment();
        a2.setId(202L); a2.setTitle("HW-B"); a2.setCreatedAt(LocalDateTime.now().minusDays(1));

        when(assignmentRepo.findByCourseIdOrderByCreatedAtDesc(10L))
                .thenReturn(List.of(a1, a2));

        var list = service.listAssignmentsForCourse(10L);
        assertEquals(2, list.size());
        assertEquals(201L, list.get(0).id());
        assertEquals("HW-A", list.get(0).title());
        assertEquals(202L, list.get(1).id());
    }
}
