//package edu.demo.edubackend.api;
//
//import edu.demo.edubackend.dto.SubmissionUploadRequest;
//import edu.demo.edubackend.dto.SubmissionUploadResponse;
//import edu.demo.edubackend.service.SAssignmentService;
//import jakarta.validation.Valid;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.MediaType;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.multipart.MultipartException;
//
//@RestController
//@RequestMapping("/api/submissions")
//@RequiredArgsConstructor
//public class SAsssignmentController {
//
//    private final SAssignmentService submissionService;
//
//    /**
//     * 不使用 JWT 的版本：
//     * 前端以 multipart/form-data 上传以下字段：
//     *  - assignmentId: number
//     *  - studentId: number
//     *  - file: PDF 文件
//     */
//    @PostMapping(
//            path = "/upload",
//            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
//            produces = MediaType.APPLICATION_JSON_VALUE
//    )
//    public SubmissionUploadResponse upload(@Valid @ModelAttribute SubmissionUploadRequest request) throws Exception {
//        return submissionService.upload(request);
//    }
//
//    // 简单异常映射
//    @ResponseStatus(HttpStatus.BAD_REQUEST)
//    @ExceptionHandler({ IllegalArgumentException.class, MultipartException.class })
//    public String handleBadRequest(Exception ex) {
//        return ex.getMessage();
//    }
//
//    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
//    @ExceptionHandler(Exception.class)
//    public String handleServerError(Exception ex) {
//        return "Upload failed: " + ex.getMessage();
//    }
//}

package edu.demo.edubackend.api;

import edu.demo.edubackend.dto.SubmissionUploadRequest;
import edu.demo.edubackend.dto.SubmissionUploadResponse;
import edu.demo.edubackend.service.SAssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/student/submissions")
@RequiredArgsConstructor
public class SAsssignmentController {

    private final SAssignmentService submissionService;

    /**
     * 使用 JWT 获取学生身份：
     * 前端仅需上传：
     *  - assignmentId: number
     *  - file: PDF 文件
     * 不再传 studentId。
     */
//    @PostMapping(
//            path = "/upload",
//            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
//            produces = MediaType.APPLICATION_JSON_VALUE
//    )
//    public SubmissionUploadResponse upload(
//            @Valid @ModelAttribute SubmissionUploadRequest request,
//            @RequestAttribute("userId") Long userId  // 来自 JwtAuthFilter
//    ) throws Exception {
//
//        // 用 JWT 的 userId 覆盖或设置学生 ID
//        request.setStudentId(userId);
//
//        // 调用原有业务逻辑
//        return submissionService.upload(request);
//    }
//
//    @ResponseStatus(HttpStatus.BAD_REQUEST)
//    @ExceptionHandler({ IllegalArgumentException.class, MultipartException.class })
//    public String handleBadRequest(Exception ex) {
//        return ex.getMessage();
//    }
//
//    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
//    @ExceptionHandler(Exception.class)
//    public String handleServerError(Exception ex) {
//        return "Upload failed: " + ex.getMessage();
//    }

    @PostMapping(
            path = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public SubmissionUploadResponse upload(
            @RequestParam("assignmentId") Long assignmentId,
            @RequestPart("file") MultipartFile file,
            @RequestAttribute(value = "userId", required = false) Long userId   // 来自 JwtAuthFilter
    ) throws Exception {

        // 检查 JWT 认证
        if (userId == null) {
            throw new IllegalArgumentException("User not authenticated. Please log in again.");
        }

        // 简单手动校验（只校验前端应提供的两个字段）
        if (assignmentId == null) throw new IllegalArgumentException("assignmentId is required");
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("file is required");

        // 组装成你原来的 DTO（按你们的字段/构造器/Setter 来）
        SubmissionUploadRequest req = new SubmissionUploadRequest();
        req.setAssignmentId(assignmentId);
        req.setStudentId(userId);      // 关键：用 JWT 的 userId
        req.setFile(file);

        return submissionService.upload(req);
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler({ IllegalArgumentException.class, MultipartException.class })
    public String handleBadRequest(Exception ex) {
        return ex.getMessage();
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public String handleServerError(Exception ex) {
        ex.printStackTrace();
        return "Upload failed: " + ex.getMessage();
    }
}
