package edu.demo.edubackend.service;

import edu.demo.edubackend.dto.SubmissionUploadRequest;
import edu.demo.edubackend.dto.SubmissionUploadResponse;
import edu.demo.edubackend.entity.Assignment;
import edu.demo.edubackend.entity.Subfile;
import edu.demo.edubackend.entity.Submission;
import edu.demo.edubackend.entity.User;
import edu.demo.edubackend.repo.AssignmentRepo;
import edu.demo.edubackend.repo.SubfileRepo;
import edu.demo.edubackend.repo.SubmissionRepo;
import edu.demo.edubackend.repo.UserRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@org.junit.jupiter.api.extension.ExtendWith(MockitoExtension.class)
class SAssignmentServiceTest {

    @Mock AssignmentRepo assignmentRepo;
    @Mock SubmissionRepo submissionRepo;
    @Mock SubfileRepo subfileRepo;
    @Mock UserRepo userRepo;

    @InjectMocks SAssignmentService service;

    @TempDir Path tmp;

    @BeforeEach
    void setUp() {
        // 将 service 的物理存储目录指向临时目录
        ReflectionTestUtils.setField(service, "uploadBaseDir", tmp.toString());
    }

    private MultipartFile mockPdf(String name, byte[] content) throws IOException {
        MultipartFile mf = mock(MultipartFile.class);
        when(mf.getOriginalFilename()).thenReturn(name);
        when(mf.getContentType()).thenReturn("application/pdf");
        when(mf.getInputStream()).thenReturn(new ByteArrayInputStream(content));
        when(mf.isEmpty()).thenReturn(content.length == 0);
        when(mf.getSize()).thenReturn((long) content.length);
        return mf;
    }

    private SubmissionUploadRequest makeReq(Long aId, Long sId, MultipartFile file) {
        SubmissionUploadRequest req = new SubmissionUploadRequest();
        req.setAssignmentId(aId);
        req.setStudentId(sId);
        req.setFile(file);
        return req;
    }

    @Test
    void upload_happyPath_createsSubmissionAndFile() throws Exception {
        // --- given
        long assignmentId = 20L;
        long studentId = 100L;

        Assignment assignment = new Assignment();
        assignment.setId(assignmentId);

        User student = new User();
        student.setId(studentId);

        when(assignmentRepo.findById(assignmentId)).thenReturn(Optional.of(assignment));
        when(userRepo.findById(studentId)).thenReturn(Optional.of(student));

        // 第一次上传：库里没有 submission / subfile
        when(submissionRepo.findByAssignmentIdAndStudentId(assignmentId, studentId))
                .thenReturn(Optional.empty());

        // 保存 submission 时回填 id
        when(submissionRepo.save(any(Submission.class))).thenAnswer(inv -> {
            Submission s = inv.getArgument(0);
            if (s.getId() == null) s.setId(30L);
            return s;
        });

        when(subfileRepo.findBySubmissionId(30L)).thenReturn(Optional.empty());
        // 保存 subfile 时回填 id
        when(subfileRepo.save(any(Subfile.class))).thenAnswer(inv -> {
            Subfile f = inv.getArgument(0);
            if (f.getId() == null) f.setId(40L);
            return f;
        });

        byte[] bytes = "PDF".getBytes();
        MultipartFile file = mockPdf("work.pdf", bytes);
        SubmissionUploadRequest req = makeReq(assignmentId, studentId, file);

        // --- when
        SubmissionUploadResponse resp = service.upload(req);

        // --- then
        assertEquals(30L, resp.getSubmissionId());
        assertEquals(40L, resp.getSubfileId());
        assertEquals("work.pdf", resp.getFileNameOriginal());
        assertEquals("application/pdf", resp.getFileType());
        assertEquals(bytes.length, resp.getFileSize());

        // 校验提交时间被刷新
        ArgumentCaptor<Submission> subCap = ArgumentCaptor.forClass(Submission.class);
        verify(submissionRepo, atLeastOnce()).save(subCap.capture());
        assertNotNull(subCap.getValue().getSubmittedAt());

        // 校验文件确实落在临时目录下（不校验具体文件名，只校验路径前缀和存在性）
        String rel = resp.getFilePathOnServer();
        assertNotNull(rel);
        Path p = tmp.resolve(rel);
        assertTrue(Files.exists(p), "Uploaded file should exist: " + p);

        // 校验 subfile 写入的关键字段（originalName/size/type）
        ArgumentCaptor<Subfile> fileCap = ArgumentCaptor.forClass(Subfile.class);
        verify(subfileRepo).save(fileCap.capture());
        Subfile saved = fileCap.getValue();
        assertEquals("work.pdf", saved.getFileNameOriginal());
        assertEquals("application/pdf", saved.getFileType());
        assertEquals(bytes.length, saved.getFileSize());
        assertNotNull(saved.getFilePathOnServer());
        assertTrue(saved.getFilePathOnServer().contains("submissions/" + assignmentId + "/" + studentId));
    }

    @Test
    @DisplayName("upload: 非 PDF 文件被拒绝")
    void upload_rejectsNonPdf() {
        // 仅打桩 validatePdf 会用到的三个方法
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getContentType()).thenReturn("image/png");
        when(file.getOriginalFilename()).thenReturn("pic.png");

        var req = makeReq(20L, 100L, file);

        assertThrows(IllegalArgumentException.class, () -> service.upload(req));

        // 非 PDF 时直接在校验阶段失败，不应触达仓库
        verifyNoInteractions(assignmentRepo, userRepo, submissionRepo, subfileRepo);
    }

    @Test
    @DisplayName("upload: 参数缺失时直接抛出 IllegalArgumentException（不做任何仓库交互）")
    void upload_fails_whenAssignmentOrStudentMissing() {
        // case 1: assignmentId 为 null
        var file = mock(MultipartFile.class); // 不会被触达，无需打桩
        var req1 = new SubmissionUploadRequest();
        req1.setAssignmentId(null);
        req1.setStudentId(100L);
        req1.setFile(file);
        assertThrows(IllegalArgumentException.class, () -> service.upload(req1));

        // case 2: studentId 为 null
        var req2 = new SubmissionUploadRequest();
        req2.setAssignmentId(20L);
        req2.setStudentId(null);
        req2.setFile(file);
        assertThrows(IllegalArgumentException.class, () -> service.upload(req2));

        // case 3: file 为 null
        var req3 = new SubmissionUploadRequest();
        req3.setAssignmentId(20L);
        req3.setStudentId(100L);
        req3.setFile(null);
        assertThrows(IllegalArgumentException.class, () -> service.upload(req3));

        // 这些场景都在入口即失败，不应有仓库交互
        verifyNoInteractions(assignmentRepo, userRepo, submissionRepo, subfileRepo);
    }
}

