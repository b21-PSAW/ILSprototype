package edu.demo.edubackend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id @GeneratedValue private Long id;
    @Column(unique = true) private String email;
    private String passwordHash;
    private String role; // ROLE_STUDENT | ROLE_TEACHER
    private String name;
}