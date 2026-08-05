//package edu.demo.edubackend.service;
//
//import edu.demo.edubackend.entity.Assignment;
//import edu.demo.edubackend.entity.Subfile;
//import edu.demo.edubackend.entity.Submission;
//import edu.demo.edubackend.entity.User;
//import edu.demo.edubackend.dto.SubmissionUploadRequest;
//import edu.demo.edubackend.dto.SubmissionUploadResponse;
//import edu.demo.edubackend.repo.AssignmentRepo;
//import edu.demo.edubackend.repo.SubfileRepo;
//import edu.demo.edubackend.repo.SubmissionRepo;
//import edu.demo.edubackend.repo.UserRepo;
//import jakarta.transaction.Transactional;
//import lombok.RequiredArgsConstructor;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//import org.springframework.util.StringUtils;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.IOException;
//import java.nio.charset.StandardCharsets;
//import java.nio.file.*;
//import java.time.LocalDateTime;
//import java.util.Locale;
//import java.util.Optional;
//import java.util.UUID;
//
//@Service
//@RequiredArgsConstructor
//public class SAssignmentService {
//
//    private final AssignmentRepo assignmentRepo;
//    private final SubmissionRepo submissionRepo;
//    private final SubfileRepo subfileRepo;
//    private final UserRepo userRepo;
//
//    @Value("${storage.upload-dir:uploads}")
//    private String uploadBaseDir;
//
//    @Transactional
//    public SubmissionUploadResponse upload(SubmissionUploadRequest req) throws IOException {
//        // 1) 基本校验
//        if (req.getAssignmentId() == null || req.getStudentId() == null) {
//            throw new IllegalArgumentException("assignmentId and studentId are required.");
//        }
//        MultipartFile file = req.getFile();
//        validatePdf(file);
//
//        // 2) 加载实体
//        Assignment assignment = assignmentRepo.findById(req.getAssignmentId())
//                .orElseThrow(() -> new IllegalArgumentException("Assignment not found: " + req.getAssignmentId()));
//        User student = userRepo.findById(req.getStudentId())
//                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + req.getStudentId()));
//
//        // 3) 找到或创建 Submission（允许重复上传：同一 submission 下新增 subfile）
//        Submission submission = submissionRepo
//                .findByAssignmentIdAndStudentId(assignment.getId(), student.getId())
//                .orElseGet(() -> {
//                    Submission s = new Submission();
//                    s.setAssignment(assignment);
//                    s.setStudent(student);
//                    s.setSubmittedAt(LocalDateTime.now());
//                    return submissionRepo.save(s);
//                });
//
//        // 4) 保存文件到磁盘
//        String originalName = StringUtils.cleanPath(Optional.ofNullable(file.getOriginalFilename()).orElse("upload.pdf"));
//        String safeName = ensurePdfSuffix(originalName);
//        String relativeDir = "submissions/" + assignment.getId() + "/" + student.getId();
//        Path base = Paths.get(uploadBaseDir).toAbsolutePath().normalize();
//        Path targetDir = base.resolve(relativeDir).normalize();
//        Files.createDirectories(targetDir);
//
//        // 避免重名：timestamp + uuid 片段
//        String stamped = System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8) + "_" + safeName;
//        Path targetFile = targetDir.resolve(stamped).normalize();
//
//        // 路径穿越防护
//        Path resolved = targetFile.toAbsolutePath().normalize();
//        if (!resolved.startsWith(base)) throw new SecurityException("Invalid file path.");
//
//        Files.copy(file.getInputStream(), resolved, StandardCopyOption.REPLACE_EXISTING);
//
//        // 5) 写入 Subfile
//        LocalDateTime now = LocalDateTime.now();
//        Subfile subfile = new Subfile();
//        subfile.setSubmission(submission);
//        subfile.setFileNameOriginal(originalName);
//        // 将绝对路径转为相对于 uploadBaseDir 的相对路径（统一为 / 分隔）
//        String relativePath = base.relativize(resolved).toString().replace('\\', '/');
//        subfile.setFilePathOnServer(relativePath);
//        subfile.setUploadTime(now);
//        subfile = subfileRepo.save(subfile);
//
//        // 6) 更新 Submission 最近提交时间
//        submission.setSubmittedAt(now);
//        submissionRepo.save(submission);
//
//        return new SubmissionUploadResponse(
//                submission.getId(),
//                subfile.getId(),
//                subfile.getFileNameOriginal(),
//                subfile.getFilePathOnServer(),
//                subfile.getUploadTime(),
//                submission.getSubmittedAt()
//        );
//    }
//
//    private void validatePdf(MultipartFile file) {
//        if (file == null || file.isEmpty()) {
//            throw new IllegalArgumentException("File is required.");
//        }
//        String contentType = Optional.ofNullable(file.getContentType()).orElse("").toLowerCase(Locale.ROOT);
//        String name = Optional.ofNullable(file.getOriginalFilename()).orElse("").toLowerCase(Locale.ROOT);
//
//        boolean byMime = contentType.equals("application/pdf");
//        boolean byExt = name.endsWith(".pdf");
//
//        if (!(byMime || byExt)) {
//            throw new IllegalArgumentException("Only PDF files are accepted.");
//        }
//    }
//
//    private String ensurePdfSuffix(String filename) {
//        String lower = filename.toLowerCase(Locale.ROOT);
//        if (!lower.endsWith(".pdf")) return filename + ".pdf";
//        return filename;
//    }
//}


//package edu.demo.edubackend.service;
//
//import edu.demo.edubackend.dto.SubmissionUploadRequest;
//import edu.demo.edubackend.dto.SubmissionUploadResponse;
//import edu.demo.edubackend.entity.Assignment;
//import edu.demo.edubackend.entity.Subfile;
//import edu.demo.edubackend.entity.Submission;
//import edu.demo.edubackend.entity.User;
//import edu.demo.edubackend.repo.AssignmentRepo;
//import edu.demo.edubackend.repo.SubfileRepo;
//import edu.demo.edubackend.repo.SubmissionRepo;
//import edu.demo.edubackend.repo.UserRepo;
//import jakarta.transaction.Transactional;
//import lombok.RequiredArgsConstructor;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//import org.springframework.util.StringUtils;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.IOException;
//import java.nio.file.*;
//import java.time.LocalDateTime;
//import java.util.Locale;
//import java.util.Optional;
//import java.util.UUID;
//
//@Service
//@RequiredArgsConstructor
//public class SAssignmentService {
//
//    private final AssignmentRepo assignmentRepo;
//    private final SubmissionRepo submissionRepo;
//    private final SubfileRepo subfileRepo;
//    private final UserRepo userRepo;
//
//    /** 文件保存根目录，可在 application.yml 里用 storage.upload-dir 覆盖 */
//    @Value("${storage.upload-dir:uploads}")
//    private String uploadBaseDir;
//
//    @Transactional
//    public SubmissionUploadResponse upload(SubmissionUploadRequest req) throws IOException {
//        if (req.getAssignmentId() == null || req.getStudentId() == null || req.getFile() == null) {
//            throw new IllegalArgumentException("assignmentId, studentId and file are required.");
//        }
//
//        MultipartFile file = req.getFile();
//        validatePdf(file);
//
//        Assignment assignment = assignmentRepo.findById(req.getAssignmentId())
//                .orElseThrow(() -> new IllegalArgumentException("Assignment not found: " + req.getAssignmentId()));
//        User student = userRepo.findById(req.getStudentId())
//                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + req.getStudentId()));
//
//        // 找到或创建 Submission（允许重复上传：复用同一 submission，新增 subfile）
//        Submission submission = submissionRepo
//                .findByAssignmentIdAndStudentId(assignment.getId(), student.getId())
//                .orElseGet(() -> {
//                    Submission s = new Submission();
//                    s.setAssignment(assignment);
//                    s.setStudent(student);
//                    // 注意：Submission 有 @PrePersist 设置 submittedAt，且 updatable=false，这里不手动改
//                    return submissionRepo.save(s);
//                });
//
//        // 物理存储
//        String originalName = StringUtils.cleanPath(Optional.ofNullable(file.getOriginalFilename()).orElse("upload.pdf"));
//        String safeName = ensurePdfSuffix(originalName);
//
//        Path base = Paths.get(uploadBaseDir).toAbsolutePath().normalize();
//        String relativeDir = "submissions/" + assignment.getId() + "/" + student.getId();
//        Path targetDir = base.resolve(relativeDir).normalize();
//        Files.createDirectories(targetDir);
//
//        String stamped = System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8) + "_" + safeName;
//        Path targetFile = targetDir.resolve(stamped).normalize();
//
//        Path resolved = targetFile.toAbsolutePath().normalize();
//        if (!resolved.startsWith(base)) throw new SecurityException("Invalid file path.");
//
//        Files.copy(file.getInputStream(), resolved, StandardCopyOption.REPLACE_EXISTING);
//
//        // 写入 Subfile（严格对齐你的实体字段）
//        Subfile subfile = new Subfile();
//        subfile.setSubmission(submission);
//        subfile.setFileNameOriginal(originalName);
//
//        // 存储相对路径
//        String relativePath = base.relativize(resolved).toString().replace('\\','/');
//        subfile.setFilePathOnServer(relativePath);
////        subfile.setFilePathOnServer(resolved.toString()); // 你实体注释是“服务器保存路径”，这里存绝对路径
//
//        subfile.setFileSize(file.getSize());
//        // MIME 类型：优先取上传的 contentType，兜底 application/pdf
//        String contentType = Optional.ofNullable(file.getContentType()).orElse("application/pdf");
//        subfile.setFileType(contentType);
//        subfile = subfileRepo.save(subfile);
//
//        return new SubmissionUploadResponse(
//                submission.getId(),
//                subfile.getId(),
//                subfile.getFileNameOriginal(),
//                subfile.getFilePathOnServer(),
//                subfile.getFileSize(),
//                subfile.getFileType()
//        );
//    }
//
//    private void validatePdf(MultipartFile file) {
//        if (file == null || file.isEmpty()) {
//            throw new IllegalArgumentException("File is required.");
//        }
//        String contentType = Optional.ofNullable(file.getContentType()).orElse("").toLowerCase(Locale.ROOT);
//        String name = Optional.ofNullable(file.getOriginalFilename()).orElse("").toLowerCase(Locale.ROOT);
//
//        boolean byMime = contentType.equals("application/pdf");
//        boolean byExt = name.endsWith(".pdf");
//
//        if (!(byMime || byExt)) {
//            throw new IllegalArgumentException("Only PDF files are accepted.");
//        }
//    }
//
//    private String ensurePdfSuffix(String filename) {
//        String lower = filename.toLowerCase(Locale.ROOT);
//        return lower.endsWith(".pdf") ? filename : filename + ".pdf";
//    }
//}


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
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;            // [CHANGED] 新增
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SAssignmentService {

    private final AssignmentRepo assignmentRepo;
    private final SubmissionRepo submissionRepo;
    private final SubfileRepo subfileRepo;
    private final UserRepo userRepo;

    @Value("${storage.upload-dir:uploads}")
    private String uploadBaseDir;

    @Transactional
    public SubmissionUploadResponse upload(SubmissionUploadRequest req) throws IOException {
        if (req.getAssignmentId() == null || req.getStudentId() == null || req.getFile() == null) {
            throw new IllegalArgumentException("assignmentId, studentId and file are required.");
        }

        MultipartFile file = req.getFile();
        validatePdf(file);

        Assignment assignment = assignmentRepo.findById(req.getAssignmentId())
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found: " + req.getAssignmentId()));
        User student = userRepo.findById(req.getStudentId())
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + req.getStudentId()));

        // 同一学生 + 同一作业共用一条 Submission
        Submission submission = submissionRepo
                .findByAssignmentIdAndStudentId(assignment.getId(), student.getId())
                .orElseGet(() -> {
                    Submission s = new Submission();
                    s.setAssignment(assignment);
                    s.setStudent(student);
                    return submissionRepo.save(s);
                });

        // 物理存储
        String originalName = StringUtils.cleanPath(Optional.ofNullable(file.getOriginalFilename()).orElse("upload.pdf"));
        String safeName = ensurePdfSuffix(originalName);

        Path base = Paths.get(uploadBaseDir).toAbsolutePath().normalize();
        String relativeDir = "submissions/" + assignment.getId() + "/" + student.getId();
        Path targetDir = base.resolve(relativeDir).normalize();
        Files.createDirectories(targetDir);

        String stamped = System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8) + "_" + safeName;
        Path targetFile = targetDir.resolve(stamped).normalize();

        Path resolved = targetFile.toAbsolutePath().normalize();
        if (!resolved.startsWith(base)) throw new SecurityException("Invalid file path.");

        Files.copy(file.getInputStream(), resolved, StandardCopyOption.REPLACE_EXISTING);

        // 覆盖式写入 Subfile（同一 submission 仅保留一条记录）
        Subfile subfile = subfileRepo.findBySubmissionId(submission.getId())
                .orElseGet(() -> {
                    Subfile s = new Subfile();
                    s.setSubmission(submission);
                    return s;
                });

        subfile.setFileNameOriginal(originalName);
        String relativePath = base.relativize(resolved).toString().replace('\\','/');
        subfile.setFilePathOnServer(relativePath);
        subfile.setFileSize(file.getSize());
        String contentType = Optional.ofNullable(file.getContentType()).orElse("application/pdf");
        subfile.setFileType(contentType);
        subfile = subfileRepo.save(subfile);

        // [CHANGED] 每次上传都刷新 submission 的提交时间为“当前”
        LocalDateTime now = LocalDateTime.now();
        submission.setSubmittedAt(now);             // <- 需要实体字段允许更新（不要 updatable=false）
        submissionRepo.save(submission);

        return new SubmissionUploadResponse(
                submission.getId(),
                subfile.getId(),
                subfile.getFileNameOriginal(),
                subfile.getFilePathOnServer(),
                subfile.getFileSize(),
                subfile.getFileType()
        );
    }

    private void validatePdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required.");
        }
        String contentType = Optional.ofNullable(file.getContentType()).orElse("").toLowerCase(Locale.ROOT);
        String name = Optional.ofNullable(file.getOriginalFilename()).orElse("").toLowerCase(Locale.ROOT);

        boolean byMime = contentType.equals("application/pdf");
        boolean byExt = name.endsWith(".pdf");
        if (!(byMime || byExt)) {
            throw new IllegalArgumentException("Only PDF files are accepted.");
        }
    }

    private String ensurePdfSuffix(String filename) {
        String lower = filename.toLowerCase(Locale.ROOT);
        return lower.endsWith(".pdf") ? filename : filename + ".pdf";
    }
}
