package edu.demo.edubackend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "submissions", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"assignment_id", "student_id"})
})
@Getter
@Setter
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignment_id", nullable = false)
    private Assignment assignment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(precision = 10, scale = 2)
    private BigDecimal grade;

    @Column(name = "comment", columnDefinition = "TEXT")
    private String feedback;

    @Column(name = "submit_time"/*, updatable = false*/)
    private LocalDateTime submittedAt;


    @PrePersist
    protected void onCreate() {
        submittedAt = LocalDateTime.now();
    }
}
