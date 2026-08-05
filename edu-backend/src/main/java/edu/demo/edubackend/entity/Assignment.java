package edu.demo.edubackend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "assignments")
@Getter
@Setter
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String rubric;

    @Column(precision = 10, scale = 2)
    private BigDecimal mark;

    // Maps to the 'due_time' column in your SQL schema
    @Column(name = "due_time", nullable = false)
    private LocalDateTime dueDate;

    // A good practice to also track creation time
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Establishes the foreign key relationship to the 'courses' table
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
