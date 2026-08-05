package edu.demo.edubackend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "subfile")
@Getter
@Setter
public class Subfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "file_id")
    private Long id;

    // 外键：关联到某一次提交
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submission_id", nullable = false)
    private Submission submission;

    @Column(name = "file_name_original", nullable = false)
    private String fileNameOriginal; // 原始文件名（如 "我的报告.pdf"）

    @Column(name = "file_path_on_server", nullable = false, unique = true)
    private String filePathOnServer; // 文件在服务器的保存路径（如 "/uploads/abc123.pdf"）

    @Column(name = "file_size", nullable = false)
    private Long fileSize; // 文件大小（字节）

    @Column(name = "file_type", nullable = false)
    private String fileType; // MIME 类型（如 "application/pdf"）

}