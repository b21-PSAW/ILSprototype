package edu.demo.edubackend.api;

import edu.demo.edubackend.entity.Assignment;
import edu.demo.edubackend.entity.Course;
import edu.demo.edubackend.entity.Subfile;
import edu.demo.edubackend.entity.Submission;
import edu.demo.edubackend.entity.User;
import edu.demo.edubackend.repo.SubfileRepo;
import edu.demo.edubackend.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileDownloadController {

    private final SubfileRepo subfileRepo;
    private final UserRepo userRepo;

    @Value("${storage.upload-dir:uploads}")
    private String uploadBaseDir;

    @GetMapping("/download/{fileId}")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long fileId) throws IOException {
        // 1. 获取当前用户
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = auth.getName();
        User currentUser = userRepo.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found: " + userEmail));

        // 2. 查询文件
        Subfile subfile = subfileRepo.findById(fileId)
                .orElseThrow(() -> new RuntimeException("File not found: " + fileId));

        // 3. 权限校验
        Submission submission = subfile.getSubmission();
        Assignment assignment = submission.getAssignment();
        Course course = assignment.getCourse();

        // 允许访问的用户：课程教师或提交的学生本人
        boolean isInstructor = course.getInstructor().getId().equals(currentUser.getId());
        boolean isStudent = submission.getStudent().getId().equals(currentUser.getId());

        if (!isInstructor && !isStudent) {
            throw new AccessDeniedException("You don't have permission to download this file");
        }

        // 4. 构建文件路径并验证安全性
        Path basePath = Paths.get(uploadBaseDir).toAbsolutePath().normalize();
        Path filePath = basePath.resolve(subfile.getFilePathOnServer()).normalize();

        // 防止路径穿越攻击
        if (!filePath.startsWith(basePath)) {
            throw new SecurityException("Invalid file path");
        }

        // 5. 检查文件是否存在
        if (!Files.exists(filePath)) {
            throw new RuntimeException("File not found on server: " + subfile.getFilePathOnServer());
        }

        // 6. 返回文件
        Resource resource = new FileSystemResource(filePath);
        
        // 设置 Content-Type
        String contentType = subfile.getFileType();
        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        // 设置 Content-Disposition 以支持下载
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, 
                        "attachment; filename=\"" + subfile.getFileNameOriginal() + "\"")
                .body(resource);
    }
}

